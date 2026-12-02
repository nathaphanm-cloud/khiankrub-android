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
    assert_eq!(p2.runs[0].props.font_cs.as_deref(), Some("Cordia New"));
    assert_eq!(p2.runs[0].props.lang_ea.as_deref(), Some("ja-JP"));
    assert_eq!(p2.runs[0].props.lang_bidi.as_deref(), Some("th-TH"));
}
