//! The font table written with fonts embedded on save (File › Options › Save › Embed fonts in
//! the file, `w:embedTrueTypeFonts`).
//!
//! The caller (the engine, which knows which faces the text is drawn in) hands over the font
//! files; this writes `word/fontTable.xml` with an entry per family, each embedded face as
//! `w:embedRegular`/`Bold`/`Italic`/`BoldItalic` pointing at an obfuscated `word/fonts/fontN.odttf`
//! with its `w:fontKey` (ECMA-376 Part 1, §17.8.1 and §17.8.3.3). The file's own font table entries
//! are kept (panose, charset, signature…), without the fonts they embedded before: what is
//! embedded is decided again at every save, as Word does.

use std::collections::HashSet;

use wordcraft_doc::Document;

use super::PartRels;
use crate::package::FONT_TABLE_PART;
use crate::xml::{self, El, Node, W};

/// The relationship type of an embedded font.
const FONT_REL: &str = "http://schemas.openxmlformats.org/officeDocument/2006/relationships/font";
/// Content type of an obfuscated font part.
pub(crate) const OBFUSCATED_FONT: &str = "application/vnd.openxmlformats-officedocument.obfuscatedFont";
/// Most font files embedded in one document (the reader takes as many).
const MAX_FONTS: usize = 64;
/// Most bytes of fonts embedded in one document.
const MAX_FONT_BYTES: usize = 256 * 1024 * 1024;
/// Most entries kept from the file's own font table.
const MAX_ENTRIES: usize = 4096;

/// A font file to embed: one face of a family.
#[derive(Clone, Debug)]
pub struct EmbedFont {
    /// The family name runs use (`w:rFonts`), and the font table entry's `w:name`.
    pub family: String,
    pub bold: bool,
    pub italic: bool,
    /// A plain TrueType file; obfuscated here.
    pub data: Vec<u8>,
    /// Only the glyphs the document uses (`w:subsetted`).
    pub subsetted: bool,
}

impl EmbedFont {
    /// The font table element naming this face's slot, in CT_Font's order.
    fn slot(&self) -> (usize, &'static str) {
        match (self.bold, self.italic) {
            (false, false) => (0, "w:embedRegular"),
            (true, false) => (1, "w:embedBold"),
            (false, true) => (2, "w:embedItalic"),
            (true, true) => (3, "w:embedBoldItalic"),
        }
    }
}

/// What [`font_table`] writes: the table, its relationships, and the font parts (name, bytes).
pub(crate) struct FontTable {
    pub xml: Vec<u8>,
    pub rels: PartRels,
    pub fonts: Vec<(String, Vec<u8>)>,
}

/// The font table for `doc` embedding `fonts`; `taken` says whether a part name is already used.
/// `None` when there is nothing to write: no fonts, and no table in the file.
pub(crate) fn font_table(doc: &Document, fonts: &[EmbedFont], taken: impl Fn(&str) -> bool) -> Option<FontTable> {
    let mut entries: Vec<El> = doc
        .passthrough
        .get(FONT_TABLE_PART)
        .and_then(|b| xml::parse(b).ok())
        .map(|t| t.children("w:font").take(MAX_ENTRIES).map(without_embeds).collect())
        .unwrap_or_default();
    if entries.is_empty() && fonts.is_empty() {
        return None;
    }
    let mut rels = PartRels::default();
    let mut parts = Vec::new();
    let mut slots: HashSet<(String, usize)> = HashSet::new();
    let mut bytes = 0usize;
    let mut next = 1u32;
    for font in fonts {
        let family = font.family.trim();
        let (order, element) = font.slot();
        if family.is_empty() || font.data.is_empty() || !slots.insert((family.to_lowercase(), order)) {
            continue;
        }
        if parts.len() >= MAX_FONTS || bytes.saturating_add(font.data.len()) > MAX_FONT_BYTES {
            log::warn!("docx: font embedding limit reached; {family} is not embedded");
            continue;
        }
        let name = loop {
            let candidate = format!("word/fonts/font{next}.odttf");
            next += 1;
            if !taken(&candidate) {
                break candidate;
            }
        };
        let meta = ttf_font_meta(&font.data);
        let guid = new_guid();
        let mut data = font.data.clone();
        if let Some(key) = crate::fonts::font_key(&guid) {
            for (i, b) in data.iter_mut().take(32).enumerate() {
                *b ^= key.get(i % 16).copied().unwrap_or(0);
            }
        }
        bytes += data.len();
        let target = name.strip_prefix("word/").unwrap_or(&name).to_string();
        let id = rels.add(FONT_REL, &target, false);
        let mut attrs = vec![("r:id".to_string(), id), ("w:fontKey".to_string(), guid)];
        if font.subsetted {
            attrs.push(("w:subsetted".to_string(), "1".to_string()));
        }
        let embed = El { name: element.to_string(), attrs, kids: Vec::new() };
        let at = match entries.iter().position(|e| e.attr("w:name").is_some_and(|n| n.trim().eq_ignore_ascii_case(family))) {
            Some(i) => i,
            None => {
                entries.push(El { name: "w:font".into(), attrs: vec![("w:name".into(), family.to_string())], kids: Vec::new() });
                entries.len() - 1
            }
        };
        if let Some(entry) = entries.get_mut(at) {
            if let Some(meta) = meta {
                populate_missing_meta(entry, &meta);
            }
            insert_embed(entry, embed, order);
        }
        parts.push((name, data));
    }
    let mut w = W::new();
    w.open(
        "w:fonts",
        &[
            ("xmlns:w", "http://schemas.openxmlformats.org/wordprocessingml/2006/main"),
            ("xmlns:r", "http://schemas.openxmlformats.org/officeDocument/2006/relationships"),
        ],
    );
    for e in &entries {
        w.raw(&e.to_xml());
    }
    w.close("w:fonts");
    Some(FontTable { xml: w.into_bytes(), rels, fonts: parts })
}

/// The embedding elements, in CT_Font's order.
const EMBEDS: [&str; 4] = ["w:embedRegular", "w:embedBold", "w:embedItalic", "w:embedBoldItalic"];

/// Full `CT_Font` child order (ECMA-376 Part 1, §17.8.3.10).
const CT_FONT_ORDER: [&str; 11] = [
    "w:altName",
    "w:panose1",
    "w:charset",
    "w:family",
    "w:notTrueType",
    "w:pitch",
    "w:sig",
    "w:embedRegular",
    "w:embedBold",
    "w:embedItalic",
    "w:embedBoldItalic",
];

struct TtfFontMeta {
    panose1: Option<String>,
    charset: &'static str,
    family: &'static str,
    pitch: Option<&'static str>,
    sig: Option<[u32; 6]>,
}

/// Read `OS/2` and `post` metadata from an un-obfuscated TrueType/OpenType font so `fontTable.xml`
/// carries `<w:panose1>`, `<w:charset>`, `<w:family>`, `<w:pitch>`, and `<w:sig>` even when the
/// incoming file (e.g. Google Docs) stripped them. Microsoft Word relies on these for Thai
/// complex-script font matching and shaping of embedded fonts.
fn ttf_font_meta(data: &[u8]) -> Option<TtfFontMeta> {
    if data.len() < 12 {
        return None;
    }
    let sfnt = u32::from_be_bytes([data[0], data[1], data[2], data[3]]);
    if sfnt != 0x0001_0000 && sfnt != u32::from_be_bytes(*b"OTTO") && sfnt != u32::from_be_bytes(*b"true") {
        return None;
    }
    let num_tables = u16::from_be_bytes([data[4], data[5]]) as usize;
    let mut os2: Option<&[u8]> = None;
    let mut post: Option<&[u8]> = None;
    for t in 0..num_tables.min(256) {
        let off = 12 + t * 16;
        let rec = data.get(off..off + 16)?;
        let tag = &rec[0..4];
        let toff = u32::from_be_bytes([rec[8], rec[9], rec[10], rec[11]]) as usize;
        let tlen = u32::from_be_bytes([rec[12], rec[13], rec[14], rec[15]]) as usize;
        let Some(slice) = toff.checked_add(tlen).and_then(|end| data.get(toff..end)) else { continue };
        if tag == b"OS/2" {
            os2 = Some(slice);
        } else if tag == b"post" {
            post = Some(slice);
        }
    }
    let os2 = os2.filter(|s| s.len() >= 58)?;
    let version = u16::from_be_bytes([os2[0], os2[1]]);
    let family_class = i16::from_be_bytes([os2[30], os2[31]]);
    let panose = &os2[32..42];
    let panose1 = panose.iter().any(|&b| b != 0).then(|| {
        let mut s = String::with_capacity(20);
        for b in panose {
            use std::fmt::Write;
            let _ = write!(s, "{b:02X}");
        }
        s
    });
    let u32_at = |buf: &[u8], i: usize| u32::from_be_bytes([buf[i], buf[i + 1], buf[i + 2], buf[i + 3]]);
    let usb0 = u32_at(os2, 42);
    let usb1 = u32_at(os2, 46);
    let usb2 = u32_at(os2, 50);
    let usb3 = u32_at(os2, 54);
    let (csb0, csb1) = if version >= 1 && os2.len() >= 86 { (u32_at(os2, 78), u32_at(os2, 82)) } else { (0, 0) };
    let charset = if (csb0 & (1 << 16)) != 0 || (usb0 & (1 << 24)) != 0 {
        "DE" // Windows CP874 / Thai
    } else if (csb0 & (1 << 17)) != 0 {
        "80" // Shift-JIS
    } else if (csb0 & (1 << 18)) != 0 {
        "86" // GB2312
    } else if (csb0 & (1 << 19)) != 0 {
        "81" // Hangul
    } else if (csb0 & (1 << 20)) != 0 {
        "88" // Big5
    } else if (csb0 & (1 << 6)) != 0 {
        "B2" // Arabic
    } else if (csb0 & (1 << 5)) != 0 {
        "B1" // Hebrew
    } else if (csb0 & (1 << 2)) != 0 {
        "CC" // Cyrillic
    } else if (csb0 & (1 << 3)) != 0 {
        "A1" // Greek
    } else if (csb0 & (1 << 1)) != 0 {
        "EE" // East Europe
    } else if (csb0 & (1 << 8)) != 0 {
        "A3" // Vietnamese
    } else {
        "00" // ANSI
    };
    let family = match (family_class >> 8) & 0xFF {
        1..=7 => "roman",
        8 => "swiss",
        9 => "modern",
        10 => "script",
        12 => "decorative",
        _ => match (panose[0], panose[1]) {
            (2, 11..=15) => "swiss",
            (2, 2..=10) => "roman",
            (3, _) => "script",
            (4, _) => "decorative",
            _ => "auto",
        },
    };
    let pitch = post.filter(|p| p.len() >= 16).map(|p| if u32_at(p, 12) != 0 { "fixed" } else { "variable" });
    let sig_vals = [usb0, usb1, usb2, usb3, csb0, csb1];
    let sig = sig_vals.iter().any(|&v| v != 0).then_some(sig_vals);
    Some(TtfFontMeta { panose1, charset, family, pitch, sig })
}

fn ct_font_rank(name: &str) -> usize {
    CT_FONT_ORDER.iter().position(|n| *n == name).unwrap_or(CT_FONT_ORDER.len())
}

fn insert_ct_font_child(entry: &mut El, el: El) {
    if entry.kids.iter().any(|n| matches!(n, Node::El(c) if c.name == el.name)) {
        return;
    }
    let r = ct_font_rank(&el.name);
    let pos = entry.kids.iter().position(|n| matches!(n, Node::El(c) if ct_font_rank(&c.name) > r));
    match pos {
        Some(i) => entry.kids.insert(i, Node::El(el)),
        None => entry.kids.push(Node::El(el)),
    }
}

fn populate_missing_meta(entry: &mut El, meta: &TtfFontMeta) {
    if let Some(p) = &meta.panose1 {
        insert_ct_font_child(entry, El { name: "w:panose1".into(), attrs: vec![("w:val".into(), p.clone())], kids: Vec::new() });
    }
    insert_ct_font_child(entry, El { name: "w:charset".into(), attrs: vec![("w:val".into(), meta.charset.into())], kids: Vec::new() });
    insert_ct_font_child(entry, El { name: "w:family".into(), attrs: vec![("w:val".into(), meta.family.into())], kids: Vec::new() });
    if let Some(pitch) = meta.pitch {
        insert_ct_font_child(entry, El { name: "w:pitch".into(), attrs: vec![("w:val".into(), pitch.into())], kids: Vec::new() });
    }
    if let Some([u0, u1, u2, u3, c0, c1]) = meta.sig {
        insert_ct_font_child(
            entry,
            El {
                name: "w:sig".into(),
                attrs: vec![
                    ("w:usb0".into(), format!("{u0:08X}")),
                    ("w:usb1".into(), format!("{u1:08X}")),
                    ("w:usb2".into(), format!("{u2:08X}")),
                    ("w:usb3".into(), format!("{u3:08X}")),
                    ("w:csb0".into(), format!("{c0:08X}")),
                    ("w:csb1".into(), format!("{c1:08X}")),
                ],
                kids: Vec::new(),
            },
        );
    }
}

/// A font table entry without the fonts it embedded, and without anything outside the
/// WordprocessingML namespace (whose declarations this table doesn't repeat).
fn without_embeds(e: &El) -> El {
    let kids = e
        .kids
        .iter()
        .filter(|n| match n {
            Node::El(c) => c.name.starts_with("w:") && !EMBEDS.contains(&c.name.as_str()),
            Node::Text(_) => false,
        })
        .cloned()
        .collect();
    let attrs = e.attrs.iter().filter(|(k, _)| k.starts_with("w:")).cloned().collect();
    El { name: e.name.clone(), attrs, kids }
}

/// Put `embed` among `entry`'s embedding elements in slot order (they come last in CT_Font).
fn insert_embed(entry: &mut El, embed: El, order: usize) {
    let after = |n: &Node| matches!(n, Node::El(c) if EMBEDS.iter().position(|e| *e == c.name).is_some_and(|i| i > order));
    match entry.kids.iter().position(after) {
        Some(i) => entry.kids.insert(i, Node::El(embed)),
        None => entry.kids.push(Node::El(embed)),
    }
}

/// A fresh `{XXXXXXXX-XXXX-XXXX-XXXX-XXXXXXXXXXXX}` key. Without randomness (it never fails on
/// the platforms built for) the all-zero key, which leaves the font unobfuscated.
fn new_guid() -> String {
    let mut b = [0u8; 16];
    if getrandom::fill(&mut b).is_err() {
        b = [0; 16];
    }
    let hex: String = b.iter().map(|x| format!("{x:02X}")).collect();
    let part = |r: std::ops::Range<usize>| hex.get(r).unwrap_or("").to_string();
    format!("{{{}-{}-{}-{}-{}}}", part(0..8), part(8..12), part(12..16), part(16..20), part(20..32))
}

#[cfg(test)]
mod tests {
    use super::*;

    fn face(family: &str, bold: bool, italic: bool) -> EmbedFont {
        EmbedFont { family: family.into(), bold, italic, data: (0u8..64).collect(), subsetted: false }
    }

    #[test]
    fn entries_keep_their_details_and_get_embeds_in_slot_order() {
        let mut doc = Document::default();
        let table = r#"<w:fonts xmlns:w="http://schemas.openxmlformats.org/wordprocessingml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships"><w:font w:name="Sarabun"><w:charset w:val="DE"/><w:embedRegular r:id="rIdOld" w:fontKey="{00000000-0000-0000-0000-000000000000}"/></w:font><w:font w:name="Calibri"><w:charset w:val="00"/></w:font></w:fonts>"#;
        doc.passthrough.insert(FONT_TABLE_PART.into(), std::sync::Arc::new(table.as_bytes().to_vec()));
        let fonts =
            [face("Sarabun", true, false), face("Sarabun", false, false), face("TH Sarabun New", false, false), face("sarabun", false, false)];
        let t = font_table(&doc, &fonts, |_| false).expect("a table");
        let xml = String::from_utf8(t.xml).unwrap();
        assert!(!xml.contains("rIdOld"), "the old embedding is dropped: {xml}");
        assert!(xml.contains(r#"<w:charset w:val="DE"/>"#), "details are kept");
        let regular = xml.find("w:embedRegular").unwrap();
        let bold = xml.find("w:embedBold").unwrap();
        assert!(regular < bold, "slot order: {xml}");
        assert!(xml.contains(r#"<w:font w:name="TH Sarabun New">"#), "a new entry for a family the table lacked");
        assert_eq!(t.fonts.len(), 3, "a repeated family and slot is embedded once");
        assert_eq!(xml.matches("w:fontKey").count(), 3);
    }

    #[test]
    fn fonts_are_obfuscated_with_their_key_and_read_back() {
        let doc = Document::default();
        let t = font_table(&doc, &[face("Sarabun", false, false)], |n| n == "word/fonts/font1.odttf").unwrap();
        let (name, data) = &t.fonts[0];
        assert_eq!(name, "word/fonts/font2.odttf", "a taken name is skipped");
        let xml = String::from_utf8(t.xml).unwrap();
        let guid = xml.split("w:fontKey=\"").nth(1).and_then(|s| s.split('"').next()).unwrap();
        let key = crate::fonts::font_key(guid).unwrap();
        let back: Vec<u8> = data.iter().enumerate().map(|(i, b)| if i < 32 { b ^ key[i % 16] } else { *b }).collect();
        assert_eq!(back, (0u8..64).collect::<Vec<_>>());
        assert_ne!(&data[..32], &back[..32], "the first 32 bytes are obfuscated");
    }

    #[test]
    fn nothing_to_write_without_fonts_or_a_table() {
        assert!(font_table(&Document::default(), &[], |_| false).is_none());
    }
}
