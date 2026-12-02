//! Cross-tool Thai DOCX interoperability tests: Microsoft Word 2021, Google Docs exports, and
//! KhianKrub blank documents.

use std::collections::BTreeMap;
use std::io::{Read, Write};

use wordcraft_doc::Document;

const W: &str = "http://schemas.openxmlformats.org/wordprocessingml/2006/main";
const REL: &str = "http://schemas.openxmlformats.org/officeDocument/2006/relationships";

fn zip(entries: &[(&str, &[u8])]) -> Vec<u8> {
    let mut zw = zip::ZipWriter::new(std::io::Cursor::new(Vec::new()));
    for (name, bytes) in entries {
        zw.start_file(*name, zip::write::SimpleFileOptions::default()).unwrap();
        zw.write_all(bytes).unwrap();
    }
    zw.finish().unwrap().into_inner()
}

fn unzip(bytes: &[u8]) -> BTreeMap<String, String> {
    let mut z = zip::ZipArchive::new(std::io::Cursor::new(bytes)).unwrap();
    let mut out = BTreeMap::new();
    for i in 0..z.len() {
        let mut f = z.by_index(i).unwrap();
        let mut s = String::new();
        if f.read_to_string(&mut s).is_ok() {
            out.insert(f.name().unwrap().to_string(), s);
        }
    }
    out
}

fn rels(list: &[(&str, &str, &str)]) -> String {
    let mut s = String::from(r#"<?xml version="1.0" encoding="UTF-8"?><Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">"#);
    for (id, ty, target) in list {
        s.push_str(&format!(r#"<Relationship Id="{id}" Type="{ty}" Target="{target}"/>"#));
    }
    s.push_str("</Relationships>");
    s
}

#[test]
fn new_khiankrub_thai_blank_writes_word_compatible_thai_metadata() {
    let mut doc = Document::new();
    doc.apply_khiankrub_blank_defaults();
    let bytes = wordcraft_docx::write(&doc).expect("write");
    let parts = unzip(&bytes);

    let styles = parts.get("word/styles.xml").expect("styles.xml");
    assert!(
        styles.contains(r#"<w:lang w:val="en-US" w:eastAsia="en-US" w:bidi="th-TH"/>"#),
        "docDefaults must carry Thai bidi language for Word: {styles}"
    );

    let settings = parts.get("word/settings.xml").expect("settings.xml");
    assert!(
        settings.contains(r#"<w:themeFontLang w:val="en-US" w:bidi="th-TH"/>"#),
        "settings.xml must carry w:themeFontLang w:bidi=th-TH: {settings}"
    );

    let theme = parts.get("word/theme/theme1.xml").expect("theme1.xml");
    assert!(
        theme.contains(r#"<a:font script="Thai" typeface="TH Sarabun New"/>"#),
        "generated theme must declare Thai script font: {theme}"
    );

    // Round-trip keeps lang_ea and lang_bidi intact.
    let reread = wordcraft_docx::read(&bytes).expect("reread");
    assert_eq!(reread.styles.default_chr.lang.as_deref(), Some("en-US"));
    assert_eq!(reread.styles.default_chr.lang_ea.as_deref(), Some("en-US"));
    assert_eq!(reread.styles.default_chr.lang_bidi.as_deref(), Some("th-TH"));
}

#[test]
fn google_docs_thai_export_heals_lang_settings_and_preserves_theme() {
    let root_rels = rels(&[("rId1", &format!("{REL}/officeDocument"), "word/document.xml")]);
    let doc_rels = rels(&[
        ("rId1", &format!("{REL}/styles"), "styles.xml"),
        ("rId2", &format!("{REL}/settings"), "settings.xml"),
        ("rId3", &format!("{REL}/theme"), "theme/theme1.xml"),
    ]);
    let document = format!(
        r#"<?xml version="1.0" encoding="UTF-8" standalone="yes"?><w:document xmlns:w="{W}"><w:body><w:p><w:pPr><w:jc w:val="both"/></w:pPr><w:r><w:rPr><w:rFonts w:ascii="TH Sarabun PSK" w:cs="TH Sarabun PSK" w:eastAsia="TH Sarabun PSK" w:hAnsi="TH Sarabun PSK"/><w:sz w:val="32"/><w:szCs w:val="32"/><w:rtl w:val="0"/></w:rPr><w:t>Reason (2000) อธิบายระบบความปลอดภัยผ่านแนวป้องกันหลายชั้น</w:t></w:r></w:p></w:body></w:document>"#
    );
    let styles = format!(
        r#"<?xml version="1.0" encoding="UTF-8" standalone="yes"?><w:styles xmlns:w="{W}"><w:docDefaults><w:rPrDefault><w:rPr><w:sz w:val="24"/><w:szCs w:val="24"/><w:lang w:val="en"/></w:rPr></w:rPrDefault><w:pPrDefault><w:pPr/></w:pPrDefault></w:docDefaults><w:style w:type="paragraph" w:styleId="Normal" w:default="1"><w:name w:val="normal"/></w:style></w:styles>"#
    );
    let settings = format!(
        r#"<?xml version="1.0" encoding="UTF-8" standalone="yes"?><w:settings xmlns:w="{W}" xmlns:r="{REL}" xmlns:m="http://schemas.openxmlformats.org/officeDocument/2006/math"><w:defaultTabStop w:val="720"/><w:compat><w:compatSetting w:val="15" w:name="compatibilityMode" w:uri="http://schemas.microsoft.com/office/word"/></w:compat><w:clrSchemeMapping w:bg1="light1" w:t1="dark1"/></w:settings>"#
    );
    let theme = r#"<?xml version="1.0" encoding="UTF-8" standalone="yes"?><a:theme xmlns:a="http://schemas.openxmlformats.org/drawingml/2006/main" name="Office"><a:themeElements><a:clrScheme name="Office"><a:dk1><a:srgbClr val="000000"/></a:dk1></a:clrScheme><a:fontScheme name="Office"><a:majorFont><a:latin typeface="Calibri Light"/><a:ea typeface=""/><a:cs typeface=""/><a:font script="Thai" typeface="Angsana New"/></a:majorFont><a:minorFont><a:latin typeface="Calibri"/><a:ea typeface=""/><a:cs typeface=""/><a:font script="Thai" typeface="Cordia New"/></a:minorFont></a:fontScheme></a:themeElements></a:theme>"#;

    let pkg = zip(&[
        ("_rels/.rels", root_rels.as_bytes()),
        ("word/_rels/document.xml.rels", doc_rels.as_bytes()),
        ("word/document.xml", document.as_bytes()),
        ("word/styles.xml", styles.as_bytes()),
        ("word/settings.xml", settings.as_bytes()),
        ("word/theme/theme1.xml", theme.as_bytes()),
    ]);

    let doc = wordcraft_docx::read(&pkg).expect("read");
    let saved = wordcraft_docx::write(&doc).expect("write");
    let parts = unzip(&saved);

    let out_styles = parts.get("word/styles.xml").unwrap();
    assert!(
        out_styles.contains(r#"<w:lang w:val="en-US" w:eastAsia="en-US" w:bidi="th-TH"/>"#),
        "broken <w:lang w:val=\"en\"/> must be healed for Thai doc: {out_styles}"
    );

    let out_settings = parts.get("word/settings.xml").unwrap();
    assert!(
        out_settings.contains(r#"<w:themeFontLang w:val="en-US" w:bidi="th-TH"/>"#),
        "missing w:themeFontLang must be injected into merged settings: {out_settings}"
    );
    let tfl_pos = out_settings.find("<w:themeFontLang").unwrap();
    let clr_pos = out_settings.find("<w:clrSchemeMapping").unwrap();
    assert!(tfl_pos < clr_pos, "w:themeFontLang must precede w:clrSchemeMapping: {out_settings}");

    let out_theme = parts.get("word/theme/theme1.xml").unwrap();
    assert!(
        out_theme.contains(r#"<a:font script="Thai" typeface="Cordia New"/>"#)
            && out_theme.contains(r#"<a:font script="Thai" typeface="Angsana New"/>"#),
        "original Office theme Thai script fonts must survive round-trip: {out_theme}"
    );
}

#[test]
fn cstheme_and_lang_east_asia_survive_word_roundtrip() {
    let root_rels = rels(&[("rId1", &format!("{REL}/officeDocument"), "word/document.xml")]);
    let doc_rels = rels(&[
        ("rId1", &format!("{REL}/styles"), "styles.xml"),
        ("rId2", &format!("{REL}/settings"), "settings.xml"),
        ("rId3", &format!("{REL}/theme"), "theme/theme1.xml"),
    ]);
    let document = format!(
        r#"<?xml version="1.0" encoding="UTF-8" standalone="yes"?><w:document xmlns:w="{W}"><w:body><w:p><w:r><w:rPr><w:rFonts w:asciiTheme="minorHAnsi" w:hAnsiTheme="minorHAnsi" w:cstheme="minorBidi"/><w:lang w:val="en-US" w:eastAsia="ja-JP" w:bidi="th-TH"/></w:rPr><w:t>สวัสดี Word</w:t></w:r></w:p></w:body></w:document>"#
    );
    let styles = format!(
        r#"<?xml version="1.0" encoding="UTF-8" standalone="yes"?><w:styles xmlns:w="{W}"><w:docDefaults><w:rPrDefault><w:rPr><w:lang w:val="en-US" w:eastAsia="en-US" w:bidi="th-TH"/></w:rPr></w:rPrDefault></w:docDefaults></w:styles>"#
    );
    let settings = format!(
        r#"<?xml version="1.0" encoding="UTF-8" standalone="yes"?><w:settings xmlns:w="{W}"><w:themeFontLang w:val="en-US" w:bidi="th-TH"/></w:settings>"#
    );
    let theme = r#"<?xml version="1.0" encoding="UTF-8" standalone="yes"?><a:theme xmlns:a="http://schemas.openxmlformats.org/drawingml/2006/main" name="Office"><a:themeElements><a:fontScheme name="Office"><a:majorFont><a:latin typeface="Calibri Light"/><a:ea typeface=""/><a:cs typeface=""/><a:font script="Thai" typeface="Angsana New"/></a:majorFont><a:minorFont><a:latin typeface="Calibri"/><a:ea typeface=""/><a:cs typeface=""/><a:font script="Thai" typeface="Cordia New"/></a:minorFont></a:fontScheme></a:themeElements></a:theme>"#;

    let pkg = zip(&[
        ("_rels/.rels", root_rels.as_bytes()),
        ("word/_rels/document.xml.rels", doc_rels.as_bytes()),
        ("word/document.xml", document.as_bytes()),
        ("word/styles.xml", styles.as_bytes()),
        ("word/settings.xml", settings.as_bytes()),
        ("word/theme/theme1.xml", theme.as_bytes()),
    ]);

    let doc = wordcraft_docx::read(&pkg).expect("read");
    let p = doc.body.first().unwrap().as_para().unwrap();
    let rpr = &p.runs[0].props;
    assert_eq!(rpr.font.as_deref(), Some("Calibri"));
    assert_eq!(rpr.font_cs.as_deref(), Some("Cordia New"), "w:cstheme=minorBidi resolves via Thai theme script");
    assert_eq!(rpr.lang_ea.as_deref(), Some("ja-JP"));
    assert_eq!(rpr.lang_bidi.as_deref(), Some("th-TH"));

    let saved = wordcraft_docx::write(&doc).expect("write");
    let reread = wordcraft_docx::read(&saved).expect("reread");
    let p2 = reread.body.first().unwrap().as_para().unwrap();
    assert_eq!(p2.plain_text(), "สวัสดี Word");
    assert_eq!(p2.runs[0].props.font_cs.as_deref(), Some("Cordia New"));
    assert_eq!(p2.runs[0].props.lang_ea.as_deref(), Some("ja-JP"));
    assert_eq!(p2.runs[0].props.lang_bidi.as_deref(), Some("th-TH"));
}

#[test]
fn thai_runs_emit_cs_lang_bcs_and_split_mixed_english_for_ms_word_2021() {
    let root_rels = rels(&[("rId1", &format!("{REL}/officeDocument"), "word/document.xml")]);
    let doc_rels = rels(&[
        ("rId1", &format!("{REL}/styles"), "styles.xml"),
        ("rId2", &format!("{REL}/settings"), "settings.xml"),
    ]);
    // Reproduces the exact XML structure saved from Google Docs -> KhianKrub v18:
    // - Bold Thai without <w:bCs/> and with stale w:eastAsia="Sarabun" + <w:rtl w:val="0"/>
    // - Mixed Thai + English inside a single run
    // - Pure Thai under thaiDistribute (previously broke proofing, word-breaking & split combining marks)
    // - Wingdings checkbox symbol that MUST keep w:eastAsia="Wingdings"
    let document = format!(
        r#"<?xml version="1.0" encoding="UTF-8" standalone="yes"?><w:document xmlns:w="{W}"><w:body>
<w:p><w:pPr><w:jc w:val="thaiDistribute"/><w:rPr><w:rFonts w:ascii="TH Sarabun New" w:hAnsi="TH Sarabun New" w:eastAsia="Sarabun" w:cs="TH Sarabun New"/><w:sz w:val="32"/><w:szCs w:val="32"/></w:rPr></w:pPr>
  <w:r><w:rPr><w:rFonts w:ascii="TH Sarabun New" w:hAnsi="TH Sarabun New" w:eastAsia="Sarabun" w:cs="TH Sarabun New"/><w:b/><w:sz w:val="32"/><w:szCs w:val="32"/><w:rtl w:val="0"/></w:rPr><w:t xml:space="preserve">ชื่อโครงการวิจัย</w:t></w:r>
</w:p>
<w:p><w:pPr><w:jc w:val="thaiDistribute"/></w:pPr>
  <w:r><w:rPr><w:rFonts w:ascii="TH Sarabun New" w:hAnsi="TH Sarabun New" w:cs="TH Sarabun New"/><w:sz w:val="32"/><w:szCs w:val="32"/></w:rPr><w:t xml:space="preserve">ของภาวะ Anticoagulation Dilemma ที่แนวทางปฏิบัติไม่อาจตอบได้</w:t></w:r>
</w:p>
<w:p><w:pPr><w:jc w:val="thaiDistribute"/></w:pPr>
  <w:r><w:rPr><w:rFonts w:ascii="TH Sarabun New" w:hAnsi="TH Sarabun New" w:eastAsia="Sarabun" w:cs="TH Sarabun New"/><w:sz w:val="32"/><w:szCs w:val="32"/><w:rtl w:val="0"/></w:rPr><w:tab/><w:t xml:space="preserve">สังกัด</w:t></w:r>
  <w:r><w:rPr><w:rFonts w:ascii="TH Sarabun New" w:hAnsi="TH Sarabun New" w:cs="TH Sarabun New"/><w:sz w:val="32"/><w:szCs w:val="32"/></w:rPr><w:t xml:space="preserve"> โรงพยาบาลธรรมศาสตร์เฉลิมพระเกียรติ สาขาการพยาบาลศัลยกรรมเฉพาะทางและควบคุมโรคติดเชื้อ</w:t></w:r>
</w:p>
<w:p>
  <w:r><w:rPr><w:rFonts w:ascii="TH Sarabun New" w:hAnsi="TH Sarabun New" w:eastAsia="Wingdings" w:cs="TH Sarabun New"/></w:rPr><w:t>❑</w:t></w:r>
</w:p>
</w:body></w:document>"#
    );
    let styles = format!(
        r#"<?xml version="1.0" encoding="UTF-8" standalone="yes"?><w:styles xmlns:w="{W}"><w:docDefaults><w:rPrDefault><w:rPr><w:lang w:val="en-US" w:eastAsia="en-US" w:bidi="th-TH"/></w:rPr></w:rPrDefault></w:docDefaults></w:styles>"#
    );
    let settings = format!(
        r#"<?xml version="1.0" encoding="UTF-8" standalone="yes"?><w:settings xmlns:w="{W}"><w:themeFontLang w:val="en-US" w:bidi="th-TH"/></w:settings>"#
    );
    let pkg = zip(&[
        ("_rels/.rels", root_rels.as_bytes()),
        ("word/_rels/document.xml.rels", doc_rels.as_bytes()),
        ("word/document.xml", document.as_bytes()),
        ("word/styles.xml", styles.as_bytes()),
        ("word/settings.xml", settings.as_bytes()),
    ]);

    let doc = wordcraft_docx::read(&pkg).expect("read");
    let saved = wordcraft_docx::write(&doc).expect("write");
    let parts = unzip(&saved);
    let xml = parts.get("word/document.xml").unwrap();

    // 1. Spurious <w:rtl w:val="0"/> and stale w:eastAsia="Sarabun" are gone; Wingdings stays!
    assert!(!xml.contains(r#"<w:rtl w:val="0"/>"#), "spurious rtl=0 must be stripped on LTR Thai runs: {xml}");
    assert!(!xml.contains(r#"w:eastAsia="Sarabun""#), "stale eastAsia=Sarabun must align to TH Sarabun New: {xml}");
    assert!(xml.contains(r#"w:eastAsia="Wingdings""#), "Wingdings symbol font must be preserved: {xml}");

    // 2. Round-trip inspection of every paragraph & split run.
    let reread = wordcraft_docx::read(&saved).expect("reread");
    let p0 = reread.body[0].as_para().unwrap();
    assert_eq!(p0.plain_text(), "ชื่อโครงการวิจัย");
    assert_eq!(p0.runs[0].props.cs, Some(true), "Thai run must carry <w:cs/> for MS Word [MS-OI29500]");
    assert_eq!(p0.runs[0].props.bold, Some(true));
    assert_eq!(p0.runs[0].props.bold_cs, Some(true), "bold Thai run must carry <w:bCs/> alongside <w:cs/>");
    assert_eq!(p0.runs[0].props.lang.as_deref(), Some("th-TH"));
    assert_eq!(p0.runs[0].props.lang_bidi.as_deref(), Some("th-TH"));
    assert_eq!(p0.mark.cs, Some(true), "Thai-ending paragraph mark must carry <w:cs/>");
    assert_eq!(p0.mark.lang_bidi.as_deref(), Some("th-TH"));

    let p1 = reread.body[1].as_para().unwrap();
    assert_eq!(p1.plain_text(), "ของภาวะ Anticoagulation Dilemma ที่แนวทางปฏิบัติไม่อาจตอบได้");
    assert_eq!(p1.runs.len(), 3, "mixed Thai+English run must split cleanly into Thai / Latin / Thai");
    assert_eq!(p1.runs[0].props.cs, Some(true));
    assert_eq!(p1.runs[0].props.lang_bidi.as_deref(), Some("th-TH"));
    assert_eq!(p1.runs[1].props.cs, None, "English segment must stay non-CS so Word spell-checks it as en-US");
    assert_ne!(p1.runs[1].props.lang.as_deref(), Some("th-TH"));
    assert_eq!(p1.runs[2].props.cs, Some(true));
    assert_eq!(p1.runs[2].props.lang_bidi.as_deref(), Some("th-TH"));

    let p2 = reread.body[2].as_para().unwrap();
    assert_eq!(p2.plain_text(), "\tสังกัด โรงพยาบาลธรรมศาสตร์เฉลิมพระเกียรติ สาขาการพยาบาลศัลยกรรมเฉพาะทางและควบคุมโรคติดเชื้อ");
    for run in &p2.runs {
        assert_eq!(run.props.cs, Some(true), "every Thai run under thaiDistribute must carry <w:cs/>");
        assert_eq!(run.props.lang.as_deref(), Some("th-TH"));
        assert_eq!(run.props.lang_bidi.as_deref(), Some("th-TH"));
    }

    // 3. Typing English after a previously-saved Thai run (which carries cs=true & lang=th-TH)
    // must automatically demote the English segment back to non-CS en-US on next save.
    let mut edited = reread.clone();
    let wordcraft_doc::Block::Para(p_edit) = std::sync::Arc::make_mut(&mut edited.body[0]) else {
        panic!("expected paragraph");
    };
    let end = p_edit.len();
    let thai_props = p_edit.runs[0].props.clone();
    p_edit.insert_text(end, " (Proposal)", &thai_props).unwrap();
    let saved2 = wordcraft_docx::write(&edited).expect("write edited");
    let reread2 = wordcraft_docx::read(&saved2).expect("reread edited");
    let p0_2 = reread2.body[0].as_para().unwrap();
    assert_eq!(p0_2.plain_text(), "ชื่อโครงการวิจัย (Proposal)");
    assert_eq!(p0_2.runs.len(), 2);
    assert_eq!(p0_2.runs[0].props.cs, Some(true));
    assert_eq!(p0_2.runs[1].props.cs, None, "newly typed English after Thai run must not stay CS");
    assert_eq!(p0_2.runs[1].props.lang.as_deref(), Some("en-US"));
}

#[test]
fn embedded_thai_ttf_populates_font_table_panose_charset_family_pitch_sig() {
    let ttf_path = std::path::Path::new(env!("CARGO_MANIFEST_DIR"))
        .join("../../../android/app/src/main/assets/fonts/THSarabunNew-Regular.ttf");
    let Ok(ttf_bytes) = std::fs::read(&ttf_path) else {
        return; // Only runs in full repo layout where Android font assets are present.
    };
    let mut doc = Document::new();
    doc.apply_khiankrub_blank_defaults();
    doc.settings.embed_fonts = true;
    // Simulate a bare Google Docs fontTable.xml with no panose/charset/sig.
    let bare_ft = format!(
        r#"<?xml version="1.0" encoding="UTF-8" standalone="yes"?><w:fonts xmlns:w="{W}"><w:font w:name="TH Sarabun New"/></w:fonts>"#
    );
    doc.passthrough.insert("word/fontTable.xml".into(), std::sync::Arc::new(bare_ft.into_bytes()));
    let embed = wordcraft_docx::EmbedFont {
        family: "TH Sarabun New".into(),
        bold: false,
        italic: false,
        data: ttf_bytes,
        subsetted: false,
    };
    let saved = wordcraft_docx::write_as_embedding(&doc, wordcraft_docx::Flavor::Document, &[embed]).expect("write embedding");
    let parts = unzip(&saved);
    let ft = parts.get("word/fontTable.xml").expect("fontTable.xml");
    assert!(ft.contains(r#"<w:panose1 w:val="020B0500040200020003"/>"#), "missing panose1: {ft}");
    assert!(ft.contains(r#"<w:charset w:val="DE"/>"#), "missing Thai charset DE: {ft}");
    assert!(ft.contains(r#"<w:family w:val="swiss"/>"#), "missing family: {ft}");
    assert!(ft.contains(r#"<w:pitch w:val="variable"/>"#), "missing pitch: {ft}");
    assert!(ft.contains(r#"<w:sig w:usb0="A100006F""#), "missing sig: {ft}");
    // Verify exact CT_Font element order: panose1 < charset < family < pitch < sig < embedRegular.
    let p_pan = ft.find("<w:panose1").unwrap();
    let p_cs = ft.find("<w:charset").unwrap();
    let p_fam = ft.find("<w:family").unwrap();
    let p_pit = ft.find("<w:pitch").unwrap();
    let p_sig = ft.find("<w:sig").unwrap();
    let p_emb = ft.find("<w:embedRegular").unwrap();
    assert!(p_pan < p_cs && p_cs < p_fam && p_fam < p_pit && p_pit < p_sig && p_sig < p_emb, "CT_Font schema order violated: {ft}");
}
