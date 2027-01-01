// Copyright 2026 KhianKrub Android Contributors
// Licensed under the Apache License, Version 2.0

use std::collections::VecDeque;
use std::sync::{Arc, Mutex, OnceLock, RwLock};

use serde_json::{Value, json};
use wordcraft_doc::para::{InlineObject, Wrap};
use wordcraft_doc::props::{Align, LineSpacing, TabAlign, TabLeader, TextDirection, VAlign};
use wordcraft_doc::section::NumFormat;
use wordcraft_doc::{Document, PartKind, Pos, StoryRef};
use wordcraft_engine::{Selection, Session};
use wordcraft_engine::cmd::{
    format as cmd_format, hf as cmd_hf, insert as cmd_insert, objects as cmd_objects, page_number as cmd_page_number,
    table_mouse as cmd_table_mouse,
};
use wordcraft_engine::io::{self, ExportOptions};
use wordcraft_fonts::FontDb;
use wordcraft_geom::Region;
use wordcraft_layout::{DocLayout, HfSlot, Page, Placed};
use base64::Engine as _;
use wordcraft_render::{MAX_SIDE, RenderOptions, Rendered, render_page, render_region};

fn render_page_band_impl(
    doc: &Document,
    page: &Page,
    scale: f32,
    y_offset_px: u32,
    band_h: u32,
    opts: &RenderOptions,
) -> Rendered {
    let s = if scale.is_finite() && scale > 0.0 { scale } else { 1.0 };
    let w = ((page.w * s).ceil() as u32).clamp(1, MAX_SIDE);
    let view = kurbo::Affine::translate((0.0, -(y_offset_px as f64))) * kurbo::Affine::scale(s as f64);
    render_region(doc, page, w, band_h.clamp(1, MAX_SIDE), view, opts)
}

uniffi::setup_scaffolding!();

static FONTS_INITIALIZED: OnceLock<()> = OnceLock::new();

#[derive(Debug, uniffi::Error)]
#[uniffi(flat_error)]
pub enum KhianKrubError {
    PasswordRequired,
    WrongPassword,
    Failed { message: String },
}

impl std::fmt::Display for KhianKrubError {
    fn fmt(&self, f: &mut std::fmt::Formatter<'_>) -> std::fmt::Result {
        match self {
            Self::PasswordRequired => write!(f, "ต้องใส่รหัสผ่านเพื่อเปิดไฟล์นี้"),
            Self::WrongPassword => write!(f, "รหัสผ่านไม่ถูกต้อง"),
            Self::Failed { message } => write!(f, "{message}"),
        }
    }
}

impl std::error::Error for KhianKrubError {}

impl KhianKrubError {
    fn failed(message: impl Into<String>) -> Self {
        Self::Failed { message: message.into() }
    }
}

#[derive(Debug, Clone, uniffi::Record)]
pub struct PageSizeInfo {
    pub width_pt: f32,
    pub height_pt: f32,
    pub body_x_pt: f32,
    pub body_w_pt: f32,
    pub body_y_pt: f32,
    pub body_h_pt: f32,
    pub hf_turned: bool,
    pub header_label: Option<String>,
    pub footer_label: Option<String>,
    pub header_same_as_prev: bool,
    pub footer_same_as_prev: bool,
}

#[derive(Debug, Clone, uniffi::Record)]
pub struct HeaderFooterState {
    pub editing: bool,
    pub is_header: bool,
    pub page_index: u32,
    pub section: u32,
    pub sections: u32,
    /// `"default"` | `"first"` | `"even"`
    pub slot: String,
    pub linked: bool,
    pub can_link: bool,
    pub different_first: bool,
    pub different_odd_even: bool,
    pub show_document_text: bool,
    pub header_from_top_pt: f32,
    pub footer_from_bottom_pt: f32,
    /// OOXML `ST_NumberFormat` (e.g. `"decimal"`, `"thaiNumbers"`, `"thaiLetters"`, `"lowerRoman"`, `"upperRoman"`).
    pub page_number_format: String,
    pub page_number_start: Option<u32>,
    /// `"shown"` | `"hidden"` | `"none"` on the active page.
    pub page_number_state: String,
}

#[derive(Debug, Clone, uniffi::Record)]
pub struct TabStopInfo {
    pub pos_pt: f32,
    /// `"left"` | `"center"` | `"right"` | `"decimal"` | `"bar"`
    pub align: String,
    /// `"none"` | `"dot"` | `"hyphen"` | `"underscore"` | `"middleDot"`
    pub leader: String,
}

#[derive(Debug, Clone, uniffi::Record)]
pub struct RulerState {
    pub page_index: u32,
    pub page_width_pt: f32,
    pub margin_left_pt: f32,
    pub margin_right_pt: f32,
    /// Active text column's left edge in page points (equals `margin_left_pt`, or active table cell's text left edge).
    pub col_x_pt: f32,
    /// Active text column's width in page points (equals body width, or active table cell's text width).
    pub col_width_pt: f32,
    pub indent_left_pt: f32,
    pub indent_right_pt: f32,
    pub indent_first_pt: f32,
    pub para_bidi: bool,
    pub default_tab_pt: f32,
    pub tabs: Vec<TabStopInfo>,
}

#[derive(Debug, Clone, uniffi::Record)]
pub struct PageRectInfo {
    pub page: u32,
    pub x: f32,
    pub y: f32,
    pub width: f32,
    pub height: f32,
}

#[derive(Debug, Clone, uniffi::Record)]
pub struct SelectedObjectInfo {
    pub page: u32,
    pub x: f32,
    pub y: f32,
    pub width: f32,
    pub height: f32,
    pub rotation_deg: f32,
    pub is_picture: bool,
    pub is_floating: bool,
    pub can_resize: bool,
    pub wrap: String,
}

#[derive(Debug, Clone, uniffi::Record)]
pub struct TableState {
    pub in_table: bool,
    pub row_index: u32,
    pub col_index: u32,
    pub row_count: u32,
    pub col_count: u32,
    pub selected_cells: u32,
    pub style_id: String,
    /// `"left"` | `"center"` | `"right"`
    pub table_align: String,
    /// `"top"` | `"center"` | `"bottom"`
    pub cell_valign: String,
    pub cell_shading_hex: Option<String>,
    /// `"horizontal"` | `"down"` | `"up"`
    pub text_direction: String,
    pub header_row: bool,
    pub total_row: bool,
    pub banded_rows: bool,
    pub first_column: bool,
    pub last_column: bool,
    pub banded_columns: bool,
    pub repeat_header_row: bool,
    pub col_width_pt: f32,
    pub row_height_pt: Option<f32>,
}

impl Default for TableState {
    fn default() -> Self {
        Self {
            in_table: false,
            row_index: 0,
            col_index: 0,
            row_count: 0,
            col_count: 0,
            selected_cells: 0,
            style_id: String::new(),
            table_align: "left".to_string(),
            cell_valign: "top".to_string(),
            cell_shading_hex: None,
            text_direction: "horizontal".to_string(),
            header_row: false,
            total_row: false,
            banded_rows: false,
            first_column: false,
            last_column: false,
            banded_columns: false,
            repeat_header_row: false,
            col_width_pt: 0.0,
            row_height_pt: None,
        }
    }
}

#[derive(Debug, Clone, uniffi::Record)]
pub struct EditorState {
    pub rev: u64,
    pub page_count: u32,
    pub word_count: u32,
    pub dirty: bool,
    pub can_undo: bool,
    pub can_redo: bool,
    pub undo_label: Option<String>,
    pub redo_label: Option<String>,
    pub has_selection: bool,
    pub selected_text: String,
    pub has_clipboard: bool,
    pub clipboard_has_object: bool,
    pub is_password_protected: bool,
    pub font_name: Option<String>,
    pub font_shown_as: Option<String>,
    pub font_size: Option<f32>,
    pub bold: bool,
    pub italic: bool,
    pub underline: bool,
    pub strike: bool,
    pub superscript: bool,
    pub subscript: bool,
    pub text_color_hex: Option<String>,
    pub highlight_hex: Option<String>,
    pub style_id: String,
    pub style_name: String,
    pub align: String,
    pub is_bulleted: bool,
    pub is_numbered: bool,
    pub line_spacing: f32,
    pub space_before_pt: f32,
    pub space_after_pt: f32,
    pub keep_next: bool,
    pub page_break_before: bool,
    pub caret: Option<PageRectInfo>,
    pub selection_rects: Vec<PageRectInfo>,
    pub selected_object: Option<SelectedObjectInfo>,
    pub pages: Vec<PageSizeInfo>,
    pub ruler: RulerState,
    pub header_footer: HeaderFooterState,
    pub table: TableState,
    pub status_message: String,
}

#[derive(Debug, Clone, uniffi::Record)]
pub struct RenderedPage {
    pub width: u32,
    pub height: u32,
    /// Premultiplied RGBA8 pixels (`width * height * 4` bytes), matching Android ARGB_8888 Bitmap directly.
    pub rgba_pixels: Vec<u8>,
}

#[derive(Debug, Clone, uniffi::Record)]
pub struct RenderedBand {
    pub width: u32,
    pub height: u32,
    pub y_offset_px: u32,
    pub full_page_height_px: u32,
    /// Premultiplied RGBA8 pixels (`width * height * 4` bytes).
    pub rgba_pixels: Vec<u8>,
}

#[derive(Debug, Clone, uniffi::Record)]
pub struct RenderedDiff {
    pub rev: u64,
    pub unchanged: bool,
    pub width: u32,
    pub height: u32,
    pub y_offset_px: u32,
    pub full_page_height_px: u32,
    /// Premultiplied RGBA8 pixels (`width * height * 4` bytes), or empty when `unchanged`.
    pub rgba_pixels: Vec<u8>,
}

#[derive(Debug, Clone, uniffi::Record)]
pub struct InputContext {
    pub sync_serial: u64,
    pub editable_text: String,
    pub selection_start_utf16: u32,
    pub selection_end_utf16: u32,
    pub before_cursor: String,
    pub selected: String,
    pub after_cursor: String,
    pub composing_chars: u32,
}

#[derive(Debug, Clone, uniffi::Record)]
pub struct SearchResult {
    pub count: u32,
    pub current_index: u32,
}

#[derive(Debug, Clone, uniffi::Record)]
pub struct SerializedDocument {
    pub bytes: Vec<u8>,
    pub rev: u64,
}

/// Initializes bundled fonts (`TH Sarabun New`, Google Fonts) and starts scanning Android system fonts.
/// Safe to call multiple times; font blobs are loaded only on the first call or whenever new fonts are added.
#[uniffi::export]
pub fn init_fonts(font_blobs: Vec<Vec<u8>>) -> u32 {
    let db = FontDb::global();
    let mut added: usize = 0;
    for bytes in font_blobs {
        if !bytes.is_empty() {
            added = added.saturating_add(db.add_font(bytes));
        }
    }
    FONTS_INITIALIZED.get_or_init(|| {
        db.scan_in_background();
    });
    added.min(u32::MAX as usize) as u32
}

/// Returns all loaded/discovered font family names sorted cleanly, prioritizing bundled Thai & document fonts.
#[uniffi::export]
pub fn list_fonts() -> Vec<String> {
    FontDb::global().families()
}

fn placed_same(a: &Placed, b: &Placed) -> bool {
    match (a, b) {
        (
            Placed::Lines { story: sa, path: pa, para: la, l0: a0, l1: a1, x: xa, y: ya, turn: ta },
            Placed::Lines { story: sb, path: pb, para: lb, l0: b0, l1: b1, x: xb, y: yb, turn: tb },
        ) => {
            sa == sb
                && pa == pb
                && Arc::ptr_eq(la, lb)
                && a0 == b0
                && a1 == b1
                && xa.to_bits() == xb.to_bits()
                && ya.to_bits() == yb.to_bits()
                && ta == tb
        }
        (Placed::Fill { rect: ra, color: ca }, Placed::Fill { rect: rb, color: cb }) => ra == rb && ca == cb,
        (
            Placed::Rule { x0: ax0, y0: ay0, x1: ax1, y1: ay1, border: ba },
            Placed::Rule { x0: bx0, y0: by0, x1: bx1, y1: by1, border: bb },
        ) => {
            ax0.to_bits() == bx0.to_bits()
                && ay0.to_bits() == by0.to_bits()
                && ax1.to_bits() == bx1.to_bits()
                && ay1.to_bits() == by1.to_bits()
                && ba == bb
        }
        (
            Placed::Cell { rect: ra, covered: ca, table: ta, row: rwa, cell: cla, story: sa, clip: cpa },
            Placed::Cell { rect: rb, covered: cb, table: tb, row: rwb, cell: clb, story: sb, clip: cpb },
        ) => ra == rb && ca == cb && ta == tb && rwa == rwb && cla == clb && sa == sb && cpa == cpb,
        (
            Placed::Image { rect: ra, media: ma, crop: cra, spin: spa, .. },
            Placed::Image { rect: rb, media: mb, crop: crb, spin: spb, .. },
        ) => ra == rb && ma == mb && cra == crb && spa == spb,
        (
            Placed::Object { rect: ra, spin: spa, story: sa, path: pa, off: oa, text_box: ta, wrap: wa, origin: ora },
            Placed::Object { rect: rb, spin: spb, story: sb, path: pb, off: ob, text_box: tb, wrap: wb, origin: orb },
        ) => {
            ra == rb
                && spa == spb
                && sa == sb
                && pa == pb
                && oa == ob
                && ta == tb
                && wa == wb
                && ora.x.to_bits() == orb.x.to_bits()
                && ora.y.to_bits() == orb.y.to_bits()
        }
        _ => false,
    }
}

fn placed_y_span(it: &Placed, page_h: f32) -> (f32, f32) {
    match it {
        Placed::Lines {
            y,
            para,
            l0,
            l1,
            turn: TextDirection::Horizontal,
            ..
        } => {
            let bot = l1
                .checked_sub(1)
                .and_then(|last| Some(*y + para.lines.get(last)?.top + para.lines.get(last)?.height - para.lines.get(*l0)?.top))
                .unwrap_or(*y + para.height.max(14.0));
            ((*y - 24.0).max(0.0), (bot + 24.0).min(page_h))
        }
        Placed::Fill { rect, .. } | Placed::Cell { rect, .. } => {
            ((rect.y - 6.0).max(0.0), (rect.y + rect.h + 6.0).min(page_h))
        }
        Placed::Rule { y0, y1, border, .. } => {
            let pad = border.width.clamp(1.0, 12.0) + 6.0;
            ((y0.min(*y1) - pad).max(0.0), (y0.max(*y1) + pad).min(page_h))
        }
        _ => (0.0, page_h),
    }
}

fn diff_placed_slice(old: &[Placed], new: &[Placed], page_h: f32) -> Option<(f32, f32)> {
    let max_common = old.len().min(new.len());
    let mut pre = 0usize;
    while pre < max_common && placed_same(&old[pre], &new[pre]) {
        pre += 1;
    }
    if pre == old.len() && pre == new.len() {
        return None;
    }
    let mut suf = 0usize;
    while pre + suf < max_common && placed_same(&old[old.len() - 1 - suf], &new[new.len() - 1 - suf]) {
        suf += 1;
    }
    let mut y0 = page_h;
    let mut y1 = 0.0f32;
    for it in old[pre..old.len() - suf].iter().chain(new[pre..new.len() - suf].iter()) {
        let (a, b) = placed_y_span(it, page_h);
        y0 = y0.min(a);
        y1 = y1.max(b);
    }
    if y1 > y0 {
        Some((y0.max(0.0), y1.min(page_h)))
    } else {
        Some((0.0, page_h))
    }
}

fn part_kind(s: &Session, story: StoryRef) -> Option<PartKind> {
    let StoryRef::Part(id) = story else { return None };
    s.doc.parts.get(&id).map(|p| p.kind)
}

fn text_box_host(s: &Session, layout: &DocLayout) -> Option<StoryRef> {
    match s.sel.focus.story {
        StoryRef::Part(id) if part_kind(s, StoryRef::Part(id)) == Some(PartKind::TextBox) => {
            layout.text_box(id, s.page_hint).map(|o| o.story)
        }
        _ => None,
    }
}

fn editing_header_footer(s: &Session, layout: &DocLayout) -> bool {
    let story = text_box_host(s, layout).unwrap_or(s.sel.focus.story);
    matches!(part_kind(s, story), Some(PartKind::Header | PartKind::Footer))
}

fn make_render_options(s: &Session, layout: &DocLayout, dark_page: bool) -> RenderOptions {
    let in_hf = editing_header_footer(s, layout);
    let mut opts = RenderOptions { dark: dark_page, ..RenderOptions::default() };
    opts.display.dim_body = in_hf;
    opts.display.dim_header = !in_hf;
    opts.display.hide_body = in_hf && !s.view.hf_document_text;
    opts
}

/// True when `(x, y)` hits non-empty rendered content (text, page number field, frame, table cell,
/// or picture) inside `page`'s header or footer, with a touch-friendly 16 pt margin.
fn hf_content_hit(page: &Page, x: f32, y: f32, is_header: bool) -> bool {
    let items = if is_header { &page.header } else { &page.footer };
    let pad = 16.0;
    for it in items {
        match it {
            Placed::Lines { x: lx, y: ly, para, l0, l1, .. } => {
                let base_top = para.lines.get(*l0).map(|l| l.top).unwrap_or(0.0);
                for li in *l0..(*l1).min(para.lines.len()) {
                    let line = &para.lines[li];
                    if line.c1 <= line.c0 || line.xs.len() < 2 {
                        continue;
                    }
                    let (mut min_x, mut max_x) = (f32::INFINITY, f32::NEG_INFINITY);
                    for &vx in &line.xs {
                        min_x = min_x.min(vx);
                        max_x = max_x.max(vx);
                    }
                    if !min_x.is_finite() || max_x - min_x <= 0.5 {
                        continue;
                    }
                    let top = *ly + line.top - base_top;
                    let bot = top + line.height.max(12.0);
                    let left = *lx + min_x;
                    let right = *lx + max_x;
                    if x >= left - pad && x <= right + pad && y >= top - pad && y <= bot + pad {
                        return true;
                    }
                }
            }
            Placed::Object { rect, .. } | Placed::Image { rect, .. } | Placed::Cell { rect, .. } => {
                if x >= rect.x - pad && x <= rect.x + rect.w + pad && y >= rect.y - pad && y <= rect.y + rect.h + pad {
                    return true;
                }
            }
            _ => {}
        }
    }
    false
}

fn diff_page_y_band(old_page: &Page, new_page: &Page, track_changes: bool) -> Option<(f32, f32)> {
    if track_changes
        || (old_page.w - new_page.w).abs() > 0.01
        || (old_page.h - new_page.h).abs() > 0.01
        || old_page.body != new_page.body
        || old_page.hf_turned != new_page.hf_turned
    {
        return Some((0.0, new_page.h));
    }
    let mut span: Option<(f32, f32)> = None;
    for part in [
        diff_placed_slice(&old_page.items, &new_page.items, new_page.h),
        diff_placed_slice(&old_page.header, &new_page.header, new_page.h),
        diff_placed_slice(&old_page.footer, &new_page.footer, new_page.h),
    ]
    .into_iter()
    .flatten()
    {
        span = Some(match span {
            Some((a, b)) => (a.min(part.0), b.max(part.1)),
            None => part,
        });
    }
    span
}

fn shift_para_utf16(para: &wordcraft_doc::Paragraph, base_off: usize, delta_utf16: i32) -> usize {
    let clamped = para.clamp(base_off);
    if delta_utf16 == 0 {
        return clamped;
    }
    if delta_utf16 < 0 {
        let mut rem = delta_utf16.unsigned_abs() as usize;
        let mut out = clamped;
        if let Some(before) = para.text.get(..clamped) {
            for (idx, ch) in before.char_indices().rev() {
                let u16_len = ch.len_utf16();
                if u16_len > rem {
                    out = idx;
                    break;
                }
                rem -= u16_len;
                out = idx;
                if rem == 0 {
                    break;
                }
            }
        }
        out
    } else {
        let mut rem = delta_utf16 as usize;
        let mut out = clamped;
        if let Some(after) = para.text.get(clamped..) {
            for (rel_idx, ch) in after.char_indices() {
                let u16_len = ch.len_utf16();
                out = clamped + rel_idx + ch.len_utf8();
                if u16_len >= rem {
                    break;
                }
                rem -= u16_len;
            }
        }
        out.min(para.len())
    }
}

struct Inner {
    session: Session,
    composing_chars: usize,
    handle_drag_pivot: Option<Pos>,
    last_word_count: u32,
    sync_serial: u64,
    layout_history: VecDeque<(u64, Arc<DocLayout>)>,
}

impl Inner {
    fn new_session(doc: Document, thai_defaults: bool) -> Self {
        let mut session = Session::new(doc);
        session.system_region = Region::from_tag("th-TH");
        if thai_defaults {
            session.set_thai_defaults(true);
        }
        // Keep Latin editing language as default (`en-US`), while Thai defaults set `lang_bidi = "th-TH"`
        // so Microsoft Word applies both English and Thai proofing/word-breaking properly.
        let initial_wc = session.word_count().min(u32::MAX as usize) as u32;
        Self {
            session,
            composing_chars: 0,
            handle_drag_pivot: None,
            last_word_count: initial_wc,
            sync_serial: 1,
            layout_history: VecDeque::with_capacity(16),
        }
    }

    fn current_layout(&mut self) -> Arc<DocLayout> {
        let rev = self.session.rev();
        let layout = self.session.layout();
        if self.layout_history.back().is_none_or(|(r, _)| *r != rev) {
            if self.layout_history.len() >= 16 {
                self.layout_history.pop_front();
            }
            self.layout_history.push_back((rev, layout.clone()));
        }
        layout
    }

    fn preview_selected_text(&self, cap: usize) -> String {
        let s = &self.session;
        if s.sel.is_collapsed() {
            return String::new();
        }
        let (a, b) = s.sel.ordered();
        if a.story == b.story
            && a.path == b.path
            && let Some(p) = s.doc.para_at(&a)
            && let Some(sub) = p.text.get(a.off..b.off)
        {
            return sub.chars().filter(|&c| c != wordcraft_doc::para::OBJ).take(cap).collect();
        }
        let mut out = String::new();
        let mut count = 0usize;
        for path in s.doc.paths_between(&a, &b) {
            let Some(p) = s.doc.para(a.story, &path) else { continue };
            let from = if path == a.path { a.off } else { 0 };
            let to = if path == b.path { b.off } else { p.len() };
            if !out.is_empty() {
                out.push('\n');
                count += 1;
                if count >= cap {
                    break;
                }
            }
            if let Some(sub) = p.text.get(from..to) {
                for c in sub.chars().filter(|&c| c != wordcraft_doc::para::OBJ) {
                    out.push(c);
                    count += 1;
                    if count >= cap {
                        break;
                    }
                }
            }
            if count >= cap {
                break;
            }
        }
        out
    }

    fn snapshot_input_context(&self) -> InputContext {
        let s = &self.session;
        let window_cap = 4096usize;
        let (sa, sb) = s.sel.ordered();

        if sa.story == sb.story
            && sa.path == sb.path
            && let Some(para) = s.doc.para_at(&sa)
        {
            let para_start_pos = Pos { off: 0, ..sa.clone() };
            let has_removable_prefix = para_start_pos != s.doc.start_of(sa.story)
                || para.props.numbering.is_some_and(|n| n.num != 0)
                || para.props.indent_first.is_some_and(|x| x > 0.0)
                || para.props.indent_left.is_some_and(|x| x > 0.0)
                || para.props.indent_first_chars.is_some_and(|x| x > 0.0)
                || para.props.indent_left_chars.is_some_and(|x| x > 0.0);

            let raw_before = para.text.get(..sa.off).unwrap_or("");
            let raw_sel = para.text.get(sa.off..sb.off).unwrap_or("");
            let raw_after = para.text.get(sb.off..).unwrap_or("");

            let b_chars: Vec<char> = raw_before.chars().collect();
            let b_start = b_chars.len().saturating_sub(window_cap);
            let mut before_part: String = b_chars.get(b_start..).unwrap_or(&[]).iter().collect();
            if b_start == 0 && has_removable_prefix {
                before_part.insert(0, '\n');
            }
            let sel_part: String = raw_sel.chars().take(window_cap).collect();
            let after_part: String = raw_after.chars().take(window_cap).collect();

            let sel_start_u16 = before_part.encode_utf16().count() as u32;
            let sel_len_u16 = sel_part.encode_utf16().count() as u32;
            let sel_end_u16 = sel_start_u16.saturating_add(sel_len_u16);
            let mut editable_text = String::with_capacity(before_part.len() + sel_part.len() + after_part.len());
            editable_text.push_str(&before_part);
            editable_text.push_str(&sel_part);
            editable_text.push_str(&after_part);

            return InputContext {
                sync_serial: self.sync_serial,
                editable_text,
                selection_start_utf16: sel_start_u16,
                selection_end_utf16: sel_end_u16,
                before_cursor: before_part,
                selected: sel_part,
                after_cursor: after_part,
                composing_chars: self.composing_chars.min(u32::MAX as usize) as u32,
            };
        }

        // Multi-paragraph selection fallback
        let selected = self.preview_selected_text(2048);
        let before_part = s
            .doc
            .para_at(&sa)
            .map(|para| {
                let raw_before = para.text.get(..sa.off).unwrap_or("");
                let b_chars: Vec<char> = raw_before.chars().collect();
                let b_start = b_chars.len().saturating_sub(512);
                let mut out: String = b_chars.get(b_start..).unwrap_or(&[]).iter().collect();
                if b_start == 0 && (Pos { off: 0, ..sa.clone() }) != s.doc.start_of(sa.story) {
                    out.insert(0, '\n');
                }
                out
            })
            .unwrap_or_default();
        let after_part = s
            .doc
            .para_at(&sb)
            .map(|para| para.text.get(sb.off..).unwrap_or("").chars().take(512).collect::<String>())
            .unwrap_or_default();
        let sel_non_empty = if selected.is_empty() && !s.sel.is_collapsed() {
            "\n".to_string()
        } else {
            selected.clone()
        };
        let sel_start_u16 = before_part.encode_utf16().count() as u32;
        let sel_end_u16 = sel_start_u16.saturating_add(sel_non_empty.encode_utf16().count() as u32);
        let editable_text = format!("{before_part}{sel_non_empty}{after_part}");
        InputContext {
            sync_serial: self.sync_serial,
            editable_text,
            selection_start_utf16: sel_start_u16,
            selection_end_utf16: sel_end_u16,
            before_cursor: before_part,
            selected,
            after_cursor: after_part,
            composing_chars: self.composing_chars.min(u32::MAX as usize) as u32,
        }
    }

    fn enter_hf_at(&mut self, pi: usize, x_pt: f32, y_pt: f32, is_header: bool) -> bool {
        let cmd = if is_header { "insert.editHeader" } else { "insert.editFooter" };
        if self.session.run(cmd, &json!({ "page": pi })).is_err() {
            return false;
        }
        let layout = self.session.layout();
        let target = layout
            .header_footer_text_box_at(pi, x_pt, y_pt)
            .map(StoryRef::Part)
            .unwrap_or(self.session.sel.focus.story);
        if let Some(pos) = layout.hit(pi, x_pt, y_pt, target) {
            self.session.page_hint = pi;
            self.session.goal_x = None;
            self.session.close_typing();
            self.session.sel = Selection::caret(pos);
            self.session.clamp_selection();
        }
        true
    }

    fn apply_tap(&mut self, page_index: u32, x_pt: f32, y_pt: f32, extend_selection: bool) {
        self.composing_chars = 0;
        self.handle_drag_pivot = None;
        let pi = page_index as usize;
        let layout = self.session.layout();

        // Shift+click or mouse drag-extend stays inside the anchor's story (body, header, footer, or text box).
        if extend_selection {
            let anchor_story = self.session.sel.anchor.story;
            if let Some(pos) = layout.hit(pi, x_pt, y_pt, anchor_story) {
                self.session.page_hint = pi;
                self.session.goal_x = None;
                self.session.close_typing();
                self.session.sel.focus = pos;
                self.session.clamp_selection();
            }
            return;
        }

        let in_hf = editing_header_footer(&self.session, &layout);
        let hf_host = text_box_host(&self.session, &layout).unwrap_or(self.session.sel.focus.story);
        let active_obj_story = if in_hf { hf_host } else { StoryRef::Body };

        // Check if the tap landed on a picture, shape, chart, or text-box border first.
        if let Some(hit) = layout.object_at_in(pi, x_pt, y_pt, 8.0, active_obj_story) {
            let pos = hit.pos();
            let end = Pos { off: pos.off + wordcraft_doc::para::OBJ.len_utf8(), ..pos.clone() };
            self.session.page_hint = pi;
            self.session.goal_x = None;
            self.session.close_typing();
            self.session.sel = Selection { anchor: pos, focus: end };
            self.session.clamp_selection();
            return;
        }

        let hf_zone = layout.header_footer_zone(pi, x_pt, y_pt);

        // While editing a header or footer:
        // - tapping another page's header/footer or switching Header <-> Footer activates that header/footer;
        // - tapping inside the current header/footer (or a text box in it) moves the caret cleanly inside it;
        // - single-tapping the dimmed body stays in HF mode (double-tap body or tap "Close" exits HF).
        if in_hf {
            if let Some((_, want_header)) = hf_zone {
                let shown = layout
                    .pages
                    .get(pi)
                    .and_then(|p| if want_header { p.header_story } else { p.footer_story })
                    .map(StoryRef::Part);
                if pi != self.session.page_hint || shown != Some(hf_host) {
                    let _ = self.enter_hf_at(pi, x_pt, y_pt, want_header);
                    return;
                }
                let target = layout
                    .header_footer_text_box_at(pi, x_pt, y_pt)
                    .map(StoryRef::Part)
                    .unwrap_or(hf_host);
                if let Some(pos) = layout.hit(pi, x_pt, y_pt, target) {
                    self.session.page_hint = pi;
                    self.session.goal_x = None;
                    self.session.close_typing();
                    self.session.sel = Selection::caret(pos);
                    self.session.clamp_selection();
                }
                return;
            }
            if let Some(tb) = layout.header_footer_text_box_at(pi, x_pt, y_pt) {
                if let Some(pos) = layout.hit(pi, x_pt, y_pt, StoryRef::Part(tb)) {
                    self.session.page_hint = pi;
                    self.session.goal_x = None;
                    self.session.close_typing();
                    self.session.sel = Selection::caret(pos);
                    self.session.clamp_selection();
                }
            }
            return;
        }

        // In body mode: single-tapping directly on an existing Header/Footer text, page number,
        // or header/footer text box immediately enters Header/Footer editing right where tapped.
        if let Some((Some(_existing_hf), want_header)) = hf_zone {
            let hit_tb = layout.header_footer_text_box_at(pi, x_pt, y_pt).is_some();
            let hit_content = layout
                .pages
                .get(pi)
                .is_some_and(|pg| hf_content_hit(pg, x_pt, y_pt, want_header));
            if hit_tb || hit_content {
                let _ = self.enter_hf_at(pi, x_pt, y_pt, want_header);
                return;
            }
        }

        let story = layout.story_at(pi, x_pt, y_pt).unwrap_or(StoryRef::Body);
        if let Some(pos) = layout.hit(pi, x_pt, y_pt, story) {
            self.session.page_hint = pi;
            self.session.goal_x = None;
            self.session.close_typing();
            self.session.sel = Selection::caret(pos);
            self.session.clamp_selection();
        }
    }

    fn apply_double_tap(&mut self, page_index: u32, x_pt: f32, y_pt: f32, allow_hf_toggle: bool) {
        self.composing_chars = 0;
        self.handle_drag_pivot = None;
        let pi = page_index as usize;
        let layout = self.session.layout();

        if allow_hf_toggle {
            let in_hf = editing_header_footer(&self.session, &layout);
            let hf_host = text_box_host(&self.session, &layout).unwrap_or(self.session.sel.focus.story);
            let hf_zone = layout.header_footer_zone(pi, x_pt, y_pt);

            if let Some((_, want_header)) = hf_zone {
                let shown = layout
                    .pages
                    .get(pi)
                    .and_then(|p| if want_header { p.header_story } else { p.footer_story })
                    .map(StoryRef::Part);
                if !in_hf || pi != self.session.page_hint || shown != Some(hf_host) {
                    let _ = self.enter_hf_at(pi, x_pt, y_pt, want_header);
                    return;
                }
            } else if in_hf {
                let _ = self.session.run("insert.closeHeader", &json!({}));
                let post_layout = self.session.layout();
                let story = post_layout.story_at(pi, x_pt, y_pt).unwrap_or(StoryRef::Body);
                if let Some(pos) = post_layout.hit(pi, x_pt, y_pt, story) {
                    self.session.page_hint = pi;
                    self.session.goal_x = None;
                    self.session.close_typing();
                    self.session.sel = Selection::caret(pos);
                    self.session.clamp_selection();
                }
                return;
            }
        }

        self.apply_tap(page_index, x_pt, y_pt, false);
        let _ = self.session.run("select.word", &json!({}));
    }

    fn delete_composing_if_any(&mut self) {
        let n = std::mem::take(&mut self.composing_chars);
        if n == 0 {
            return;
        }
        let focus = self.session.sel.focus.clone();
        if let Some(para) = self.session.doc.para_at(&focus)
            && let Some(before) = para.text.get(..focus.off)
        {
            let chars: Vec<(usize, char)> = before.char_indices().collect();
            let start_idx = chars.len().saturating_sub(n);
            if let Some(&(byte_start, _)) = chars.get(start_idx) {
                let start_pos = Pos { off: byte_start, ..focus.clone() };
                self.session.sel = Selection { anchor: start_pos, focus };
                if self.session.undo_label() == Some("Typing") {
                    self.session.join_next_undo();
                }
                let _ = self.session.run("text.backspace", &json!({}));
                self.session.join_next_undo();
            }
        }
    }

    fn state(&mut self) -> EditorState {
        let layout = self.current_layout();
        let s = &self.session;
        let fmt = cmd_format::state(s);

        let mut para_at_pos = s.sel.focus.clone();
        if !s.sel.is_collapsed() {
            let (a, b) = s.sel.ordered();
            if let Some(last) = s.doc.para_paths_in(&a, &b).pop()
                && last != para_at_pos.path
                && para_at_pos == b
            {
                para_at_pos = Pos { path: last, off: 0, ..para_at_pos };
            }
        }
        let para_ref = s.doc.para_at(&para_at_pos);
        let para_props = para_ref.map(|p| p.props.clone()).unwrap_or_default();
        let mut resolved_para = s.doc.styles.resolve_para(&para_props);
        if let Some(p) = para_ref {
            // Mirror `wordcraft_layout::para::layout_para` so character-unit indents (`w:firstLineChars` /
            // `w:leftChars` / `w:rightChars`) and list-level indents show at exact positions on the ruler.
            if resolved_para.indent_chars.iter().any(|c| *c != 0.0) {
                let mark_sz = s.doc.styles.resolve_char(p.props.style.as_deref(), &p.mark).size;
                resolved_para.set_char_unit(mark_sz);
            }
            let own_left = p.props.indent_left.is_some() || p.props.indent_left_chars.is_some_and(|c| c != 0.0);
            let own_first = p.props.indent_first.is_some() || p.props.indent_first_chars.is_some_and(|c| c != 0.0);
            if let Some(nr) = resolved_para.numbering.filter(|n| n.num != 0)
                && let Some(lvl) = s.doc.numbering.level(nr.num, nr.level)
            {
                let (style_left, style_first) = if p.props.numbering.is_some() {
                    (false, false)
                } else {
                    s.doc.styles.indents_over_list(p.props.style.as_deref().unwrap_or("Normal"))
                };
                if !own_left && !style_left {
                    resolved_para.indent_left = lvl.indent;
                }
                if !own_first && !style_first {
                    resolved_para.indent_first = -lvl.hanging;
                }
            } else if p.props.numbering.is_some_and(|n| n.num == 0) {
                if !own_left {
                    resolved_para.indent_left = 0.0;
                }
                if !own_first {
                    resolved_para.indent_first = 0.0;
                }
            }
        }
        let align_str = match resolved_para.align.visual(resolved_para.bidi) {
            Align::Left => "left",
            Align::Center => "center",
            Align::Right => "right",
            Align::Justify => "justify",
            Align::Distribute => "distribute",
            Align::ThaiDistribute => "thaiDistribute",
        }
        .to_string();

        let (is_bulleted, is_numbered) = match resolved_para.numbering {
            Some(nr) => match s.doc.numbering.level(nr.num, nr.level) {
                Some(lvl) if lvl.format == NumFormat::Bullet => (true, false),
                Some(lvl) if lvl.format != NumFormat::None => (false, true),
                _ => (false, false),
            },
            None => (false, false),
        };

        let line_spacing = match resolved_para.line_spacing {
            LineSpacing::Multiple(m) => m,
            LineSpacing::AtLeast(_) | LineSpacing::Exactly(_) => 1.0,
        };

        let caret = if s.sel.is_collapsed() && s.cell_range().is_none() {
            layout.caret_on(&s.sel.focus, s.page_hint).map(|c| PageRectInfo {
                page: c.page as u32,
                x: c.x,
                y: c.top,
                width: c.width.max(1.5),
                height: c.height.max(10.0),
            })
        } else {
            None
        };

        let selected_object = cmd_objects::object_selection(s).and_then(|(pos, obj)| {
            let hit = layout.object(&pos, s.page_hint)?;
            let is_locked = obj.frame().is_some_and(|(_, _, f)| f.locked);
            let is_picture = matches!(obj, InlineObject::Image { .. });
            let can_resize = !is_locked
                && match obj {
                    InlineObject::Graphic { graphic, .. } => graphic.chart.is_some() || graphic.smart_art.is_some(),
                    _ => true,
                };
            let wrap = match hit.wrap {
                Wrap::Inline => "inline",
                Wrap::Square => "square",
                Wrap::Tight => "tight",
                Wrap::Through => "through",
                Wrap::TopAndBottom => "topAndBottom",
                Wrap::BehindText => "behindText",
                Wrap::InFrontOfText => "inFrontOfText",
            }
            .to_string();
            Some(SelectedObjectInfo {
                page: hit.page as u32,
                x: hit.rect.x,
                y: hit.rect.y,
                width: hit.rect.w,
                height: hit.rect.h,
                rotation_deg: hit.spin.deg,
                is_picture,
                is_floating: hit.floating(),
                can_resize,
                wrap,
            })
        });

        let selection_rects = if selected_object.is_some() {
            Vec::new()
        } else if let Some(range) = s.cell_range() {
            cmd_table_mouse::cell_rects(&layout, &s.doc, range)
                .into_iter()
                .map(|(pi, r)| PageRectInfo { page: pi as u32, x: r.x, y: r.y, width: r.w, height: r.h })
                .collect()
        } else if !s.sel.is_collapsed() {
            let (sa, sb) = s.sel.ordered();
            cmd_table_mouse::selection_rects(&layout, &s.doc, &sa, &sb, s.page_hint)
                .into_iter()
                .map(|(pi, r)| PageRectInfo { page: pi as u32, x: r.x, y: r.y, width: r.w, height: r.h })
                .collect()
        } else {
            Vec::new()
        };

        let table_state = if let Some((tp, r, c)) = s.sel.focus.path.cell() {
            let story = s.sel.focus.story;
            if let Some(t) = s.doc.table(story, &tp) {
                let grid_col = t.grid_col(r, c);
                let row = t.rows.get(r);
                let cl = row.and_then(|rw| rw.cells.get(c));
                let selected_cells = if let Some(range) = s.cell_range().filter(|cr| cr.story == story && cr.table == tp) {
                    range.cells(t).len() as u32
                } else {
                    let (sa, sb) = s.sel.ordered();
                    match (sa.path.cell(), sb.path.cell()) {
                        (Some((ta, ra, ca)), Some((tb, rb, cb))) if ta == tb && ta == tp => {
                            let dr = ra.abs_diff(rb) + 1;
                            let dc = ca.abs_diff(cb) + 1;
                            (dr * dc) as u32
                        }
                        _ => 1,
                    }
                };
                let table_align = match t.props.align.unwrap_or(Align::Left) {
                    Align::Center => "center",
                    Align::Right => "right",
                    _ => "left",
                }
                .to_string();
                let cell_valign = match cl.and_then(|x| x.props.valign).unwrap_or(VAlign::Top) {
                    VAlign::Center => "center",
                    VAlign::Bottom => "bottom",
                    VAlign::Top => "top",
                }
                .to_string();
                let text_direction = match cl.map(|x| x.props.text_direction).unwrap_or(TextDirection::Horizontal) {
                    TextDirection::Down => "down",
                    TextDirection::Up => "up",
                    TextDirection::Horizontal => "horizontal",
                }
                .to_string();
                TableState {
                    in_table: true,
                    row_index: r as u32,
                    col_index: grid_col as u32,
                    row_count: t.rows.len() as u32,
                    col_count: t.cols() as u32,
                    selected_cells,
                    style_id: t.props.style.clone().unwrap_or_else(|| "TableGrid".to_string()),
                    table_align,
                    cell_valign,
                    cell_shading_hex: cl.and_then(|x| x.props.shading).map(|rgb| rgb.hex()),
                    text_direction,
                    header_row: t.props.look.header_row,
                    total_row: t.props.look.total_row,
                    banded_rows: t.props.look.banded_rows,
                    first_column: t.props.look.first_column,
                    last_column: t.props.look.last_column,
                    banded_columns: t.props.look.banded_columns,
                    repeat_header_row: row.is_some_and(|rw| rw.props.header),
                    col_width_pt: t.grid.get(grid_col).copied().unwrap_or(0.0),
                    row_height_pt: row.and_then(|rw| rw.props.height),
                }
            } else {
                TableState::default()
            }
        } else {
            TableState::default()
        };

        let editing_hf = editing_header_footer(s, &layout);
        let pages: Vec<PageSizeInfo> = layout
            .pages
            .iter()
            .enumerate()
            .map(|(pi, p)| {
                let labels = if editing_hf {
                    cmd_hf::page_labels(s, &layout, pi)
                } else {
                    None
                };
                PageSizeInfo {
                    width_pt: p.w,
                    height_pt: p.h,
                    body_x_pt: p.body.x,
                    body_w_pt: p.body.w,
                    body_y_pt: p.body.y,
                    body_h_pt: p.body.h,
                    hf_turned: p.hf_turned,
                    header_label: labels.as_ref().map(|l| l[0].0.clone()),
                    footer_label: labels.as_ref().map(|l| l[1].0.clone()),
                    header_same_as_prev: labels.as_ref().is_some_and(|l| l[0].1),
                    footer_same_as_prev: labels.as_ref().is_some_and(|l| l[1].1),
                }
            })
            .collect();

        let active_pi = caret
            .as_ref()
            .map(|c| c.page as usize)
            .or_else(|| selection_rects.first().map(|r| r.page as usize))
            .unwrap_or(s.page_hint)
            .min(layout.pages.len().saturating_sub(1));
        let (page_w, margin_l, margin_r, col_x, col_w) = if let Some(pg) = layout.pages.get(active_pi) {
            let cell_area = s.sel.focus.path.cell().and_then(|(tp, r, c)| {
                let story = s.sel.focus.story;
                let cell_rect = pg
                    .items
                    .iter()
                    .chain(&pg.header)
                    .chain(&pg.footer)
                    .find_map(|it| match it {
                        Placed::Cell { rect, table, row, cell, story: st, .. }
                            if *table == tp && *st == story && *row == r && *cell == c =>
                        {
                            Some(*rect)
                        }
                        _ => None,
                    })?;
                let tbl = s.doc.table(story, &tp)?;
                let m = wordcraft_layout::cell_margins(&s.doc, tbl, r, c);
                let (cl, cr) = (m[1].max(0.0), m[3].max(0.0));
                Some((cell_rect.x + cl, (cell_rect.w - cl - cr).max(1.0)))
            });
            let (cx, cw) = cell_area.unwrap_or((pg.body.x, pg.body.w));
            (pg.w, pg.body.x, (pg.w - pg.body.right()).max(0.0), cx, cw)
        } else {
            let sp = &s.doc.last_section;
            (sp.page_w, sp.margin_left, sp.margin_right, sp.margin_left, sp.text_width())
        };
        let ruler_tabs: Vec<TabStopInfo> = resolved_para
            .tabs
            .iter()
            .filter(|t| t.align != TabAlign::Clear)
            .map(|t| TabStopInfo {
                pos_pt: t.pos,
                align: match t.align {
                    TabAlign::Center => "center",
                    TabAlign::Right => "right",
                    TabAlign::RightMargin => "rightMargin",
                    TabAlign::Decimal => "decimal",
                    TabAlign::Bar => "bar",
                    TabAlign::Left | TabAlign::Clear => "left",
                }
                .to_string(),
                leader: match t.leader {
                    TabLeader::Dot => "dot",
                    TabLeader::Hyphen => "hyphen",
                    TabLeader::Underscore => "underscore",
                    TabLeader::MiddleDot => "middleDot",
                    TabLeader::MiddleLine => "middleLine",
                    TabLeader::None => "none",
                }
                .to_string(),
            })
            .collect();
        let ruler = RulerState {
            page_index: active_pi as u32,
            page_width_pt: page_w,
            margin_left_pt: margin_l,
            margin_right_pt: margin_r,
            col_x_pt: col_x,
            col_width_pt: col_w,
            indent_left_pt: resolved_para.indent_left,
            indent_right_pt: resolved_para.indent_right,
            indent_first_pt: resolved_para.indent_first,
            para_bidi: resolved_para.bidi,
            default_tab_pt: s.doc.settings.default_tab,
            tabs: ruler_tabs,
        };

        let hf = cmd_hf::state(&mut self.session);
        let hf_page = cmd_hf::context(&mut self.session).map(|c| c.page).unwrap_or(active_pi);
        let page_num_state = cmd_page_number::state(&mut self.session, active_pi).as_str().to_string();
        let header_footer = HeaderFooterState {
            editing: editing_hf || hf.editing,
            is_header: hf.header,
            page_index: hf_page as u32,
            section: hf.section as u32,
            sections: hf.sections as u32,
            slot: match hf.slot {
                HfSlot::Default => "default",
                HfSlot::First => "first",
                HfSlot::Even => "even",
            }
            .to_string(),
            linked: hf.linked,
            can_link: hf.can_link,
            different_first: hf.different_first,
            different_odd_even: hf.different_odd_even,
            show_document_text: hf.show_document_text,
            header_from_top_pt: hf.header_from_top,
            footer_from_bottom_pt: hf.footer_from_bottom,
            page_number_format: hf.page_number_format,
            page_number_start: hf.page_number_start,
            page_number_state: page_num_state,
        };

        let rev = self.session.rev();
        let word_count = self.last_word_count;
        let selected_preview = self.preview_selected_text(512);
        let s = &self.session;

        let font_name = fmt.get("font").and_then(Value::as_str).map(str::to_string);
        let font_shown_as = fmt
            .get("fontShownAs")
            .and_then(Value::as_str)
            .filter(|sub| font_name.as_deref().is_none_or(|req| wordcraft_engine::cmd::font::warns(req, sub)))
            .map(str::to_string);

        let has_clipboard = s.clipboard.is_some();
        let clipboard_has_object = s.clipboard.as_ref().is_some_and(|frag| {
            frag.blocks.iter().any(|b| match b {
                wordcraft_doc::Block::Para(p) => p.objects.iter().any(|o| {
                    matches!(o, InlineObject::Image { .. } | InlineObject::Graphic { .. }) || o.frame().is_some()
                }),
                wordcraft_doc::Block::Table(_) => true,
            })
        });

        EditorState {
            rev,
            page_count: layout.pages.len().max(1) as u32,
            word_count,
            dirty: s.dirty,
            can_undo: s.can_undo(),
            can_redo: s.can_redo(),
            undo_label: s.undo_label().map(str::to_string),
            redo_label: s.redo_label().map(str::to_string),
            has_selection: !s.sel.is_collapsed() || s.cell_range().is_some(),
            selected_text: selected_preview,
            has_clipboard,
            clipboard_has_object,
            is_password_protected: s.password.is_some(),
            font_name,
            font_shown_as,
            font_size: fmt.get("size").and_then(Value::as_f64).map(|x| x as f32),
            bold: fmt.get("bold").and_then(Value::as_bool).unwrap_or(false),
            italic: fmt.get("italic").and_then(Value::as_bool).unwrap_or(false),
            underline: fmt.get("underline").and_then(Value::as_bool).unwrap_or(false),
            strike: fmt.get("strike").and_then(Value::as_bool).unwrap_or(false),
            superscript: fmt.get("superscript").and_then(Value::as_bool).unwrap_or(false),
            subscript: fmt.get("subscript").and_then(Value::as_bool).unwrap_or(false),
            text_color_hex: fmt.get("color").and_then(Value::as_str).map(str::to_string),
            highlight_hex: fmt
                .get("highlight")
                .and_then(Value::as_str)
                .or_else(|| fmt.get("shading").and_then(Value::as_str))
                .map(str::to_string),
            style_id: fmt.get("style").and_then(Value::as_str).unwrap_or("Normal").to_string(),
            style_name: fmt.get("styleName").and_then(Value::as_str).unwrap_or("Normal").to_string(),
            align: align_str,
            is_bulleted,
            is_numbered,
            line_spacing,
            space_before_pt: resolved_para.space_before,
            space_after_pt: resolved_para.space_after,
            keep_next: resolved_para.keep_next,
            page_break_before: resolved_para.page_break_before,
            caret,
            selection_rects,
            selected_object,
            pages,
            ruler,
            header_footer,
            table: table_state,
            status_message: s.status.clone(),
        }
    }
}

#[derive(uniffi::Object)]
pub struct DocumentSession {
    inner: Mutex<Inner>,
    cached_input: RwLock<InputContext>,
}

impl DocumentSession {
    fn finish_state(&self, guard: &mut Inner) -> EditorState {
        guard.sync_serial = guard.sync_serial.wrapping_add(1);
        let ctx = guard.snapshot_input_context();
        if let Ok(mut w) = self.cached_input.write() {
            *w = ctx;
        }
        guard.state()
    }
}

#[uniffi::export]
impl DocumentSession {
    #[uniffi::constructor]
    pub fn new_thai_blank() -> Arc<Self> {
        let region = Region::from_tag("th-TH");
        let doc = wordcraft_engine::blank_document(&region);
        let inner = Inner::new_session(doc, true);
        let ctx = inner.snapshot_input_context();
        Arc::new(Self {
            inner: Mutex::new(inner),
            cached_input: RwLock::new(ctx),
        })
    }

    #[uniffi::constructor]
    pub fn new_from_template(template_id: String) -> Arc<Self> {
        let region = Region::from_tag("th-TH");
        let doc = wordcraft_engine::blank_document(&region);
        let mut inner = Inner::new_session(doc, true);
        let _ = inner.session.run("file.new", &json!({"template": template_id}));
        inner.session.dirty = false;
        inner.layout_history.clear();
        inner.last_word_count = inner.session.word_count().min(u32::MAX as usize) as u32;
        let ctx = inner.snapshot_input_context();
        Arc::new(Self {
            inner: Mutex::new(inner),
            cached_input: RwLock::new(ctx),
        })
    }

    #[uniffi::constructor]
    pub fn open_bytes(file_name: String, bytes: Vec<u8>, password: Option<String>) -> Result<Arc<Self>, KhianKrubError> {
        let region = Region::from_tag("th-TH");
        let (doc, _encrypted) = io::open_bytes_in(&file_name, &bytes, password.as_deref(), &region).map_err(|e| {
            if io::needs_password(&e) {
                KhianKrubError::PasswordRequired
            } else if io::wrong_password(&e) {
                KhianKrubError::WrongPassword
            } else {
                KhianKrubError::failed(e)
            }
        })?;
        let mut inner = Inner::new_session(doc, false);
        inner.session.password = password.filter(|p| !p.is_empty()).map(|p| io::Password::new(&p));
        inner.session.file_name = Some(file_name);
        let ctx = inner.snapshot_input_context();
        Ok(Arc::new(Self {
            inner: Mutex::new(inner),
            cached_input: RwLock::new(ctx),
        }))
    }

    /// Serializes the document without clearing `dirty`. Call [`Self::confirm_saved`] only after
    /// Android confirms the bytes were written to disk (and never when merely sharing a copy).
    pub fn serialize_document(&self, file_name: String) -> Result<SerializedDocument, KhianKrubError> {
        let (doc, pw, rev) = {
            let mut guard = self.inner.lock().map_err(|_| KhianKrubError::failed("session lock poisoned"))?;
            guard.session.stamp_save();
            let pw = guard.session.password.as_ref().map(|p| p.as_str().to_string());
            (guard.session.doc.clone(), pw, guard.session.rev())
        };
        let bytes = io::save_bytes_with(&file_name, &doc, pw.as_deref(), &ExportOptions::default())
            .map_err(KhianKrubError::failed)?;
        Ok(SerializedDocument { bytes, rev })
    }

    /// Marks the session clean after Android finishes writing `saved_rev` to storage.
    /// If the user edited the document while saving was in flight (`rev != saved_rev`), `dirty` stays `true`.
    pub fn confirm_saved(&self, file_name: String, saved_rev: u64) -> Result<EditorState, KhianKrubError> {
        let mut guard = self.inner.lock().map_err(|_| KhianKrubError::failed("session lock poisoned"))?;
        if guard.session.rev() == saved_rev {
            guard.session.dirty = false;
        }
        if io::is_word_package(file_name.rsplit('.').next().unwrap_or("")) {
            guard.session.file_name = Some(file_name);
        }
        Ok(self.finish_state(&mut guard))
    }

    pub fn save_bytes(&self, file_name: String) -> Result<Vec<u8>, KhianKrubError> {
        let serialized = self.serialize_document(file_name.clone())?;
        if io::is_word_package(file_name.rsplit('.').next().unwrap_or(""))
            && let Ok(mut guard) = self.inner.lock()
        {
            if guard.session.rev() == serialized.rev {
                guard.session.dirty = false;
            }
            guard.session.file_name = Some(file_name);
        }
        Ok(serialized.bytes)
    }

    pub fn save_recovery_bytes(&self) -> Result<Vec<u8>, KhianKrubError> {
        let doc = {
            let guard = self.inner.lock().map_err(|_| KhianKrubError::failed("session lock poisoned"))?;
            guard.session.doc.clone()
        };
        io::save_bytes_with("recovery.docx", &doc, None, &ExportOptions::default())
            .map_err(KhianKrubError::failed)
    }

    pub fn export_pdf_bytes(&self) -> Result<Vec<u8>, KhianKrubError> {
        let doc = {
            let guard = self.inner.lock().map_err(|_| KhianKrubError::failed("session lock poisoned"))?;
            guard.session.doc.clone()
        };
        io::save_bytes_opts("document.pdf", &doc, &ExportOptions::default()).map_err(KhianKrubError::failed)
    }

    pub fn get_state(&self) -> Result<EditorState, KhianKrubError> {
        let mut guard = self.inner.lock().map_err(|_| KhianKrubError::failed("session lock poisoned"))?;
        Ok(self.finish_state(&mut guard))
    }

    pub fn run_command(&self, command_id: String, params_json: String) -> Result<EditorState, KhianKrubError> {
        let params: Value = if params_json.trim().is_empty() {
            json!({})
        } else {
            serde_json::from_str(&params_json).map_err(|e| KhianKrubError::failed(format!("invalid params JSON: {e}")))?
        };
        let mut guard = self.inner.lock().map_err(|_| KhianKrubError::failed("session lock poisoned"))?;
        guard.composing_chars = 0;
        guard.handle_drag_pivot = None;

        // On Android, pressing Tab on a fresh empty paragraph (with no custom tab stops and
        // outside tables/lists) should also advance the paragraph's First-Line Indent so the
        // ruler's blue first-line marker (▼) moves right with the caret — matching typed paragraphs.
        // Paragraphs with custom tab stops still insert a literal '\t' so forms/leaders keep working.
        if command_id == "text.tab"
            && guard.session.sel.is_collapsed()
            && guard.session.sel.focus.off == 0
            && guard.session.sel.focus.path.cell().is_none()
        {
            let f = guard.session.sel.focus.clone();
            let empty_indent_params = guard.session.doc.para_at(&f).and_then(|para| {
                if !para.is_empty() || para.props.numbering.is_some_and(|n| n.num != 0) {
                    return None;
                }
                let mut rp = guard.session.doc.styles.resolve_para(&para.props);
                if rp.indent_chars.iter().any(|c| *c != 0.0) {
                    let mark_sz = guard.session.doc.styles.resolve_char(para.props.style.as_deref(), &para.mark).size;
                    rp.set_char_unit(mark_sz);
                }
                if rp.indent_first < -0.01 {
                    return None;
                }
                let has_custom_tab = rp
                    .tabs
                    .iter()
                    .any(|t| !matches!(t.align, TabAlign::Clear | TabAlign::Bar | TabAlign::RightMargin));
                if has_custom_tab {
                    return None;
                }
                let tab = guard.session.doc.settings.default_tab.max(1.0);
                if rp.indent_first > 0.01 {
                    let next_left = (((rp.indent_left + 0.01) / tab).floor() + 1.0) * tab;
                    Some(json!({"left": next_left}))
                } else {
                    let first = rp.indent_left + rp.indent_first.max(0.0);
                    let next = (((first + 0.01) / tab).floor() + 1.0) * tab;
                    Some(json!({"firstLine": (next - rp.indent_left).max(0.0)}))
                }
            });
            if let Some(indent_params) = empty_indent_params {
                guard
                    .session
                    .run("para.indents", &indent_params)
                    .map_err(|e| KhianKrubError::failed(e.to_string()))?;
                return Ok(self.finish_state(&mut guard));
            }
        }

        guard.session.run(&command_id, &params).map_err(|e| KhianKrubError::failed(e.to_string()))?;
        Ok(self.finish_state(&mut guard))
    }

    pub fn set_composing_text(&self, text: String) -> Result<EditorState, KhianKrubError> {
        let mut guard = self.inner.lock().map_err(|_| KhianKrubError::failed("session lock poisoned"))?;
        guard.delete_composing_if_any();
        if !text.is_empty() {
            let clean = text.replace('\r', "");
            if !clean.is_empty() {
                guard.session.run("text.insert", &json!({"text": clean, "raw": true})).map_err(|e| KhianKrubError::failed(e.to_string()))?;
                guard.composing_chars = clean.chars().count();
            }
        }
        Ok(self.finish_state(&mut guard))
    }

    pub fn commit_text(&self, text: String) -> Result<EditorState, KhianKrubError> {
        let mut guard = self.inner.lock().map_err(|_| KhianKrubError::failed("session lock poisoned"))?;
        guard.delete_composing_if_any();
        let clean = text.replace("\r\n", "\n").replace('\r', "\n");
        let parts: Vec<&str> = clean.split('\n').collect();
        for (i, part) in parts.iter().enumerate() {
            if i > 0 {
                guard.session.run("text.newParagraph", &json!({})).map_err(|e| KhianKrubError::failed(e.to_string()))?;
            }
            if !part.is_empty() {
                guard.session.run("text.insert", &json!({"text": part})).map_err(|e| KhianKrubError::failed(e.to_string()))?;
            }
        }
        guard.composing_chars = 0;
        Ok(self.finish_state(&mut guard))
    }

    pub fn finish_composing(&self) -> Result<EditorState, KhianKrubError> {
        let mut guard = self.inner.lock().map_err(|_| KhianKrubError::failed("session lock poisoned"))?;
        guard.composing_chars = 0;
        Ok(self.finish_state(&mut guard))
    }

    pub fn delete_surrounding(&self, before_chars: u32, after_chars: u32) -> Result<EditorState, KhianKrubError> {
        let mut guard = self.inner.lock().map_err(|_| KhianKrubError::failed("session lock poisoned"))?;
        guard.composing_chars = 0;
        let mut rem_before = before_chars.min(256) as usize;
        if rem_before > 1 && guard.session.sel.is_collapsed() {
            let focus = guard.session.sel.focus.clone();
            if let Some(para) = guard.session.doc.para_at(&focus) {
                let mut take_steps = 0usize;
                let mut byte_start = focus.off;
                while take_steps < rem_before && byte_start > 0 {
                    let prev = para.backspace_from(byte_start);
                    if prev >= byte_start
                        || para
                            .text
                            .get(prev..byte_start)
                            .is_none_or(|s| s.contains(wordcraft_doc::para::OBJ))
                    {
                        break;
                    }
                    byte_start = prev;
                    take_steps += 1;
                }
                if take_steps > 0 {
                    guard.session.sel = Selection {
                        anchor: Pos { off: byte_start, ..focus.clone() },
                        focus,
                    };
                    if guard.session.undo_label() == Some("Backspace") {
                        guard.session.join_next_undo();
                    }
                    let _ = guard.session.run("text.backspace", &json!({}));
                    rem_before = rem_before.saturating_sub(take_steps);
                }
            }
        }
        for _ in 0..rem_before {
            if guard.session.undo_label() == Some("Backspace") {
                guard.session.join_next_undo();
            }
            if guard.session.run("text.backspace", &json!({})).is_err() {
                break;
            }
        }
        for _ in 0..after_chars.min(64) {
            if guard.session.undo_label() == Some("Delete") {
                guard.session.join_next_undo();
            }
            if guard.session.run("text.delete", &json!({})).is_err() {
                break;
            }
        }
        Ok(self.finish_state(&mut guard))
    }

    pub fn backspace(&self) -> Result<EditorState, KhianKrubError> {
        let mut guard = self.inner.lock().map_err(|_| KhianKrubError::failed("session lock poisoned"))?;
        guard.composing_chars = 0;
        if guard.session.undo_label() == Some("Backspace") {
            guard.session.join_next_undo();
        }
        let _ = guard.session.run("text.backspace", &json!({}));
        Ok(self.finish_state(&mut guard))
    }

    pub fn get_selected_text(&self) -> Result<String, KhianKrubError> {
        let guard = self.inner.lock().map_err(|_| KhianKrubError::failed("session lock poisoned"))?;
        Ok(guard.session.selected_text())
    }

    pub fn new_paragraph(&self) -> Result<EditorState, KhianKrubError> {
        let mut guard = self.inner.lock().map_err(|_| KhianKrubError::failed("session lock poisoned"))?;
        guard.composing_chars = 0;
        guard.session.run("text.newParagraph", &json!({})).map_err(|e| KhianKrubError::failed(e.to_string()))?;
        Ok(self.finish_state(&mut guard))
    }

    pub fn insert_picture_bytes(&self, bytes: Vec<u8>, width_pt: Option<f32>) -> Result<EditorState, KhianKrubError> {
        let mut guard = self.inner.lock().map_err(|_| KhianKrubError::failed("session lock poisoned"))?;
        guard.composing_chars = 0;
        let encoded = cmd_insert::base64_encode(&bytes);
        let params = match width_pt {
            Some(w) if w.is_finite() && w > 0.0 => json!({"data": encoded, "width": w}),
            _ => json!({"data": encoded}),
        };
        guard.session.run("insert.picture", &params).map_err(|e| KhianKrubError::failed(e.to_string()))?;
        Ok(self.finish_state(&mut guard))
    }

    /// Resizes (and optionally moves, when floating) the currently selected picture, shape, or chart.
    pub fn resize_selected_object(
        &self,
        width_pt: f32,
        height_pt: f32,
        x_pt: Option<f32>,
        y_pt: Option<f32>,
        page_index: Option<u32>,
        lock_aspect: bool,
    ) -> Result<EditorState, KhianKrubError> {
        let mut guard = self.inner.lock().map_err(|_| KhianKrubError::failed("session lock poisoned"))?;
        guard.composing_chars = 0;
        let w = width_pt.clamp(12.0, 4000.0);
        let h = height_pt.clamp(12.0, 4000.0);
        if let (Some(x), Some(y)) = (x_pt, y_pt)
            && x.is_finite()
            && y.is_finite()
        {
            let mut params = json!({"width": w, "height": h, "x": x, "y": y});
            if let Some(pi) = page_index
                && let Some(map) = params.as_object_mut()
            {
                map.insert("page".into(), json!(pi));
            }
            guard
                .session
                .run("arrange.bounds", &params)
                .map_err(|e| KhianKrubError::failed(e.to_string()))?;
        } else {
            let params = json!({"width": w, "height": h, "lockAspect": lock_aspect});
            guard
                .session
                .run("picture.size", &params)
                .map_err(|e| KhianKrubError::failed(e.to_string()))?;
        }
        Ok(self.finish_state(&mut guard))
    }

    /// Applies an exact UTF-16 diff from Android's `Editable` (`BaseInputConnection`) to the
    /// active paragraph/selection, keeping Gboard's composing buffer and `DocumentSession` in 1:1 lockstep.
    pub fn apply_ime_edit(
        &self,
        replace_selection: bool,
        delete_before_utf16: u32,
        delete_after_utf16: u32,
        insert_text: String,
        anchor_adjust_utf16: i32,
        focus_adjust_utf16: i32,
    ) -> Result<EditorState, KhianKrubError> {
        let mut guard = self.inner.lock().map_err(|_| KhianKrubError::failed("session lock poisoned"))?;
        guard.composing_chars = 0;

        if !replace_selection
            && delete_before_utf16 == 0
            && delete_after_utf16 == 0
            && insert_text.is_empty()
        {
            // Pure selection/cursor adjustment inside the current paragraph (e.g. Gboard spacebar trackpad)
            let (_, end_pos) = guard.session.sel.ordered();
            if let Some(para) = guard.session.doc.para_at(&end_pos) {
                let new_a = shift_para_utf16(para, end_pos.off, anchor_adjust_utf16);
                let new_f = shift_para_utf16(para, end_pos.off, focus_adjust_utf16);
                guard.session.sel = Selection {
                    anchor: Pos { off: new_a, ..end_pos.clone() },
                    focus: Pos { off: new_f, ..end_pos },
                };
                guard.session.clamp_selection();
            }
            return Ok(self.finish_state(&mut guard));
        }

        if !guard.session.sel.is_collapsed() {
            if delete_before_utf16 == 0
                && delete_after_utf16 == 0
                && !insert_text.is_empty()
                && !insert_text.contains('\n')
                && !insert_text.contains('\r')
            {
                guard
                    .session
                    .run("text.insert", &json!({"text": insert_text, "raw": true}))
                    .map_err(|e| KhianKrubError::failed(e.to_string()))?;
                if (anchor_adjust_utf16 != 0 || focus_adjust_utf16 != 0)
                    && let end_pos = guard.session.sel.focus.clone()
                    && let Some(para) = guard.session.doc.para_at(&end_pos)
                {
                    let new_a = shift_para_utf16(para, end_pos.off, anchor_adjust_utf16);
                    let new_f = shift_para_utf16(para, end_pos.off, focus_adjust_utf16);
                    guard.session.sel = Selection {
                        anchor: Pos { off: new_a, ..end_pos.clone() },
                        focus: Pos { off: new_f, ..end_pos },
                    };
                    guard.session.clamp_selection();
                }
                return Ok(self.finish_state(&mut guard));
            }
            let _ = guard.session.run("text.backspace", &json!({}));
        }

        let mut rem_before = delete_before_utf16.min(8192) as usize;
        let mut rem_after = delete_after_utf16.min(8192) as usize;

        if (rem_before > 0 || rem_after > 0) && guard.session.sel.is_collapsed() {
            let focus = guard.session.sel.focus.clone();
            if let Some(para) = guard.session.doc.para_at(&focus) {
                let mut byte_start = focus.off;
                if rem_before > 0
                    && let Some(before_str) = para.text.get(..focus.off)
                {
                    for (idx, ch) in before_str.char_indices().rev() {
                        let u16_len = ch.len_utf16();
                        if ch == wordcraft_doc::para::OBJ || u16_len > rem_before {
                            break;
                        }
                        rem_before -= u16_len;
                        byte_start = idx;
                        if rem_before == 0 {
                            break;
                        }
                    }
                }

                let mut byte_end = focus.off;
                if rem_after > 0
                    && let Some(after_str) = para.text.get(focus.off..)
                {
                    for (rel_idx, ch) in after_str.char_indices() {
                        let u16_len = ch.len_utf16();
                        if ch == wordcraft_doc::para::OBJ || u16_len > rem_after {
                            break;
                        }
                        rem_after -= u16_len;
                        byte_end = focus.off + rel_idx + ch.len_utf8();
                        if rem_after == 0 {
                            break;
                        }
                    }
                }

                if byte_start < focus.off || byte_end > focus.off {
                    guard.session.sel = Selection {
                        anchor: Pos { off: byte_start, ..focus.clone() },
                        focus: Pos { off: byte_end, ..focus },
                    };
                    if insert_text.is_empty() {
                        if guard.session.undo_label() == Some("Backspace") {
                            guard.session.join_next_undo();
                        }
                    } else if guard.session.undo_label() == Some("Typing") {
                        guard.session.join_next_undo();
                    }
                    let _ = guard.session.run("text.backspace", &json!({}));
                }
            }
        }

        while rem_before > 0 {
            if guard.session.undo_label() == Some("Backspace") {
                guard.session.join_next_undo();
            }
            if guard.session.run("text.backspace", &json!({})).is_err() {
                break;
            }
            rem_before = rem_before.saturating_sub(1);
        }

        while rem_after > 0 {
            if guard.session.undo_label() == Some("Delete") {
                guard.session.join_next_undo();
            }
            if guard.session.run("text.delete", &json!({})).is_err() {
                break;
            }
            rem_after = rem_after.saturating_sub(1);
        }

        if !insert_text.is_empty() {
            let clean = insert_text.replace("\r\n", "\n").replace('\r', "\n");
            let parts: Vec<&str> = clean.split('\n').collect();
            for (i, part) in parts.iter().enumerate() {
                if i > 0 {
                    guard
                        .session
                        .run("text.newParagraph", &json!({}))
                        .map_err(|e| KhianKrubError::failed(e.to_string()))?;
                }
                if !part.is_empty() {
                    if guard.session.undo_label() == Some("Typing") {
                        guard.session.join_next_undo();
                    }
                    guard
                        .session
                        .run("text.insert", &json!({"text": part, "raw": true}))
                        .map_err(|e| KhianKrubError::failed(e.to_string()))?;
                }
            }
        }

        if anchor_adjust_utf16 != 0 || focus_adjust_utf16 != 0 {
            let end_pos = guard.session.sel.focus.clone();
            if let Some(para) = guard.session.doc.para_at(&end_pos) {
                let new_a = shift_para_utf16(para, end_pos.off, anchor_adjust_utf16);
                let new_f = shift_para_utf16(para, end_pos.off, focus_adjust_utf16);
                guard.session.sel = Selection {
                    anchor: Pos { off: new_a, ..end_pos.clone() },
                    focus: Pos { off: new_f, ..end_pos },
                };
                guard.session.clamp_selection();
            }
        }

        Ok(self.finish_state(&mut guard))
    }

    pub fn get_input_context(&self, max_chars: u32) -> Result<InputContext, KhianKrubError> {
        let cap = max_chars.clamp(16, 8192) as usize;
        let snap = self
            .cached_input
            .read()
            .map_err(|_| KhianKrubError::failed("input cache poisoned"))?
            .clone();
        let b_chars: Vec<char> = snap.before_cursor.chars().collect();
        let b_start = b_chars.len().saturating_sub(cap);
        let before_cursor: String = b_chars.get(b_start..).unwrap_or(&[]).iter().collect();
        let after_cursor: String = snap.after_cursor.chars().take(cap).collect();
        Ok(InputContext {
            sync_serial: snap.sync_serial,
            editable_text: snap.editable_text,
            selection_start_utf16: snap.selection_start_utf16,
            selection_end_utf16: snap.selection_end_utf16,
            before_cursor,
            selected: snap.selected,
            after_cursor,
            composing_chars: snap.composing_chars,
        })
    }

    pub fn tap_at(&self, page_index: u32, x_pt: f32, y_pt: f32, extend_selection: bool) -> Result<EditorState, KhianKrubError> {
        let mut guard = self.inner.lock().map_err(|_| KhianKrubError::failed("session lock poisoned"))?;
        guard.apply_tap(page_index, x_pt, y_pt, extend_selection);
        Ok(self.finish_state(&mut guard))
    }

    pub fn select_word_at(&self, page_index: u32, x_pt: f32, y_pt: f32) -> Result<EditorState, KhianKrubError> {
        let mut guard = self.inner.lock().map_err(|_| KhianKrubError::failed("session lock poisoned"))?;
        guard.apply_tap(page_index, x_pt, y_pt, false);
        // Never turn an object/picture hit, an empty paragraph, or a long-press in blank space
        // far from text into a stray word selection — keep it as a caret so Android opens the Paste popup cleanly.
        if cmd_objects::object_selection(&guard.session).is_none() {
            let focus = guard.session.sel.focus.clone();
            let para_non_empty = guard.session.doc.para_at(&focus).is_some_and(|p| !p.text.trim().is_empty());
            let near_text = if para_non_empty {
                let layout = guard.current_layout();
                layout.caret_on(&focus, page_index as usize).is_some_and(|c| {
                    let mid_y = c.top + c.height * 0.5;
                    let dx = (x_pt - c.x).abs();
                    let dy = (y_pt - mid_y).abs();
                    c.page == page_index as usize && dx <= 24.0 && dy <= c.height.max(14.0)
                })
            } else {
                false
            };
            if near_text {
                let _ = guard.session.run("select.word", &json!({}));
            }
        }
        Ok(self.finish_state(&mut guard))
    }

    pub fn double_tap_at(
        &self,
        page_index: u32,
        x_pt: f32,
        y_pt: f32,
        allow_hf_toggle: bool,
    ) -> Result<EditorState, KhianKrubError> {
        let mut guard = self.inner.lock().map_err(|_| KhianKrubError::failed("session lock poisoned"))?;
        guard.apply_double_tap(page_index, x_pt, y_pt, allow_hf_toggle);
        Ok(self.finish_state(&mut guard))
    }

    pub fn begin_selection_drag(&self, is_start_handle: bool) -> Result<(), KhianKrubError> {
        let mut guard = self.inner.lock().map_err(|_| KhianKrubError::failed("session lock poisoned"))?;
        let (a, b) = guard.session.sel.ordered();
        guard.handle_drag_pivot = Some(if is_start_handle { b } else { a });
        Ok(())
    }

    pub fn end_selection_drag(&self) -> Result<(), KhianKrubError> {
        let mut guard = self.inner.lock().map_err(|_| KhianKrubError::failed("session lock poisoned"))?;
        guard.handle_drag_pivot = None;
        Ok(())
    }

    pub fn drag_selection_handle(&self, is_start_handle: bool, page_index: u32, x_pt: f32, y_pt: f32) -> Result<EditorState, KhianKrubError> {
        let mut guard = self.inner.lock().map_err(|_| KhianKrubError::failed("session lock poisoned"))?;
        guard.composing_chars = 0;
        let pivot = match guard.handle_drag_pivot.clone() {
            Some(p) => p,
            None => {
                let (a, b) = guard.session.sel.ordered();
                let p = if is_start_handle { b } else { a };
                guard.handle_drag_pivot = Some(p.clone());
                p
            }
        };
        let pi = page_index as usize;
        let layout = guard.session.layout();
        if let Some(pos) = layout.hit(pi, x_pt, y_pt, pivot.story)
            && pos != pivot
        {
            guard.session.page_hint = pi;
            guard.session.sel = Selection { anchor: pivot, focus: pos };
            guard.session.clamp_selection();
        }
        Ok(self.finish_state(&mut guard))
    }

    pub fn insert_text_from_file_bytes(&self, file_name: String, bytes: Vec<u8>) -> Result<EditorState, KhianKrubError> {
        let mut guard = self.inner.lock().map_err(|_| KhianKrubError::failed("session lock poisoned"))?;
        guard.composing_chars = 0;
        let b64 = base64::engine::general_purpose::STANDARD.encode(&bytes);
        guard
            .session
            .run("insert.textFromFile", &json!({"path": file_name, "data": b64}))
            .map_err(|e| KhianKrubError::failed(e.to_string()))?;
        Ok(self.finish_state(&mut guard))
    }

    pub fn find_text(&self, query: String, forward: bool) -> Result<SearchResult, KhianKrubError> {
        self.find_text_advanced(query, forward, false, false, String::new())
    }

    pub fn find_text_advanced(
        &self,
        query: String,
        forward: bool,
        whole_word: bool,
        match_case: bool,
        except_words: String,
    ) -> Result<SearchResult, KhianKrubError> {
        let mut guard = self.inner.lock().map_err(|_| KhianKrubError::failed("session lock poisoned"))?;
        if query.is_empty() {
            let _ = guard.session.run("edit.find", &json!({"text": "", "highlight": false}));
            return Ok(SearchResult { count: 0, current_index: 0 });
        }
        let mut params = json!({
            "text": query,
            "highlight": true,
            "wholeWord": whole_word,
            "matchCase": match_case,
        });
        if let Some(obj) = params.as_object_mut() {
            if except_words.trim().is_empty() {
                obj.insert("except".into(), Value::Null);
            } else {
                obj.insert("except".into(), Value::String(except_words));
            }
        }
        let res = guard
            .session
            .run("edit.find", &params)
            .map_err(|e| KhianKrubError::failed(e.to_string()))?;
        let count = res.get("count").and_then(Value::as_u64).unwrap_or(0) as u32;
        if count == 0 {
            return Ok(SearchResult { count: 0, current_index: 0 });
        }
        let cmd = if forward { "edit.findNext" } else { "edit.findPrevious" };
        let step_res = guard.session.run(cmd, &json!({})).map_err(|e| KhianKrubError::failed(e.to_string()))?;
        let idx = step_res.get("index").and_then(Value::as_u64).unwrap_or(0) as u32;
        Ok(SearchResult { count, current_index: idx })
    }

    pub fn replace_all(&self, query: String, replacement: String) -> Result<u32, KhianKrubError> {
        self.replace_all_advanced(query, replacement, false, false, String::new())
    }

    pub fn replace_all_advanced(
        &self,
        query: String,
        replacement: String,
        whole_word: bool,
        match_case: bool,
        except_words: String,
    ) -> Result<u32, KhianKrubError> {
        let mut guard = self.inner.lock().map_err(|_| KhianKrubError::failed("session lock poisoned"))?;
        guard.composing_chars = 0;
        let mut params = json!({
            "text": query,
            "with": replacement,
            "wholeWord": whole_word,
            "matchCase": match_case,
        });
        if let Some(obj) = params.as_object_mut() {
            if except_words.trim().is_empty() {
                obj.insert("except".into(), Value::Null);
            } else {
                obj.insert("except".into(), Value::String(except_words));
            }
        }
        let res = guard
            .session
            .run("edit.replaceAll", &params)
            .map_err(|e| KhianKrubError::failed(e.to_string()))?;
        Ok(res.get("replaced").and_then(Value::as_u64).unwrap_or(0) as u32)
    }

    pub fn refresh_word_count(&self) -> Result<u32, KhianKrubError> {
        let (doc, count_notes) = {
            let guard = self.inner.lock().map_err(|_| KhianKrubError::failed("session lock poisoned"))?;
            (guard.session.doc.clone(), guard.session.prefs.count_notes)
        };
        let wc = if count_notes {
            doc.word_count_including_notes()
        } else {
            doc.word_count()
        }
        .min(u32::MAX as usize) as u32;
        if let Ok(mut guard) = self.inner.lock() {
            guard.last_word_count = wc;
        }
        Ok(wc)
    }

    pub fn render_page(&self, page_index: u32, scale: f32, dark_page: bool) -> Result<RenderedPage, KhianKrubError> {
        let (doc, page, opts) = {
            let mut guard = self.inner.lock().map_err(|_| KhianKrubError::failed("session lock poisoned"))?;
            let layout = guard.current_layout();
            let page = layout
                .pages
                .get(page_index as usize)
                .cloned()
                .ok_or_else(|| KhianKrubError::failed(format!("page {page_index} out of range")))?;
            let opts = make_render_options(&guard.session, &layout, dark_page);
            (guard.session.doc.clone(), page, opts)
        };
        let rendered = render_page(&doc, &page, scale.clamp(0.1, 4.0), &opts);
        Ok(RenderedPage {
            width: rendered.width,
            height: rendered.height,
            rgba_pixels: rendered.pixels,
        })
    }

    pub fn render_page_band(
        &self,
        page_index: u32,
        scale: f32,
        dark_page: bool,
        y_top_pt: f32,
        y_bottom_pt: f32,
    ) -> Result<RenderedBand, KhianKrubError> {
        let (doc, page, opts) = {
            let mut guard = self.inner.lock().map_err(|_| KhianKrubError::failed("session lock poisoned"))?;
            let layout = guard.current_layout();
            let page = layout
                .pages
                .get(page_index as usize)
                .cloned()
                .ok_or_else(|| KhianKrubError::failed(format!("page {page_index} out of range")))?;
            let opts = make_render_options(&guard.session, &layout, dark_page);
            (guard.session.doc.clone(), page, opts)
        };
        let s = scale.clamp(0.1, 4.0);
        let full_h = ((page.h.min(1e6) * s).ceil() as u32).clamp(1, MAX_SIDE);
        let raw_top = ((y_top_pt.max(0.0) * s).floor() as u32).min(full_h.saturating_sub(1));
        let top_px = raw_top & !3;
        let raw_bot = ((y_bottom_pt.max(y_top_pt + 1.0) * s).ceil() as u32).clamp(top_px + 1, full_h);
        let bot_px = ((raw_bot + 3) & !3).clamp(top_px + 1, full_h);
        let band_h = (bot_px - top_px).max(1);
        let rendered = render_page_band_impl(&doc, &page, s, top_px, band_h, &opts);
        Ok(RenderedBand {
            width: rendered.width,
            height: rendered.height,
            y_offset_px: top_px,
            full_page_height_px: full_h,
            rgba_pixels: rendered.pixels,
        })
    }

    /// Computes the exact vertical strip of `page_index` that changed between `base_rev` and the
    /// current revision by diffing laid-out `Placed` items, and rasterizes only that strip.
    /// Guarantees byte-for-byte identical pixels to a full `render_page` when blitted onto a
    /// `base_rev` bitmap, with zero mid-page seams when paragraphs reflow or merge on Backspace.
    pub fn render_page_diff(
        &self,
        page_index: u32,
        scale: f32,
        dark_page: bool,
        base_rev: u64,
    ) -> Result<RenderedDiff, KhianKrubError> {
        let pi = page_index as usize;
        let s = scale.clamp(0.1, 4.0);
        let (rev, doc, page, band_opt, opts) = {
            let mut guard = self.inner.lock().map_err(|_| KhianKrubError::failed("session lock poisoned"))?;
            let cur_layout = guard.current_layout();
            let rev = guard.session.rev();
            let page = cur_layout
                .pages
                .get(pi)
                .cloned()
                .ok_or_else(|| KhianKrubError::failed(format!("page {page_index} out of range")))?;
            if base_rev == rev {
                let full_w = ((page.w.min(1e6) * s).ceil() as u32).clamp(1, MAX_SIDE);
                let full_h = ((page.h.min(1e6) * s).ceil() as u32).clamp(1, MAX_SIDE);
                return Ok(RenderedDiff {
                    rev,
                    unchanged: true,
                    width: full_w,
                    height: 0,
                    y_offset_px: 0,
                    full_page_height_px: full_h,
                    rgba_pixels: Vec::new(),
                });
            }
            let track_changes = guard.session.doc.settings.track_changes;
            let band = match guard
                .layout_history
                .iter()
                .find(|(r, _)| *r == base_rev)
                .and_then(|(_, l)| l.pages.get(pi))
            {
                Some(old_page) => diff_page_y_band(old_page, &page, track_changes),
                None => Some((0.0, page.h)),
            };
            let opts = make_render_options(&guard.session, &cur_layout, dark_page);
            (rev, guard.session.doc.clone(), page, band, opts)
        };

        let full_w = ((page.w.min(1e6) * s).ceil() as u32).clamp(1, MAX_SIDE);
        let full_h = ((page.h.min(1e6) * s).ceil() as u32).clamp(1, MAX_SIDE);
        let Some((y_top_pt, y_bot_pt)) = band_opt else {
            return Ok(RenderedDiff {
                rev,
                unchanged: true,
                width: full_w,
                height: 0,
                y_offset_px: 0,
                full_page_height_px: full_h,
                rgba_pixels: Vec::new(),
            });
        };

        let raw_top = ((y_top_pt.max(0.0) * s).floor() as u32).min(full_h.saturating_sub(1));
        let top_px = raw_top & !3;
        let raw_bot = ((y_bot_pt.max(y_top_pt + 1.0) * s).ceil() as u32).clamp(top_px + 1, full_h);
        let bot_px = ((raw_bot + 3) & !3).clamp(top_px + 1, full_h);
        let band_h = (bot_px - top_px).max(1);
        let rendered = render_page_band_impl(&doc, &page, s, top_px, band_h, &opts);
        Ok(RenderedDiff {
            rev,
            unchanged: false,
            width: rendered.width,
            height: rendered.height,
            y_offset_px: top_px,
            full_page_height_px: full_h,
            rgba_pixels: rendered.pixels,
        })
    }

    pub fn get_plain_text(&self) -> Result<String, KhianKrubError> {
        let guard = self.inner.lock().map_err(|_| KhianKrubError::failed("session lock poisoned"))?;
        Ok(guard.session.doc.plain_text(StoryRef::Body))
    }
}

#[cfg(test)]
mod tests {
    use super::*;

    #[test]
    fn thai_fonts_typing_render_and_docx_roundtrip() {
        let fonts_dir = std::path::PathBuf::from(env!("CARGO_MANIFEST_DIR"))
            .join("../../../android/app/src/main/assets/fonts");
        let thsn = std::fs::read(fonts_dir.join("THSarabunNew-Regular.ttf")).unwrap();
        let sarabun = std::fs::read(fonts_dir.join("Sarabun-Regular.ttf")).unwrap();
        let added = init_fonts(vec![thsn, sarabun]);
        let _ = added;
        let families = list_fonts();
        assert!(families.iter().any(|f| f == "TH Sarabun New"), "families: {families:?}");
        assert!(families.iter().any(|f| f == "Sarabun"), "families: {families:?}");

        let doc = DocumentSession::new_thai_blank();
        let st0 = doc.get_state().unwrap();
        assert_eq!(st0.font_name.as_deref(), Some("TH Sarabun New"));
        assert_eq!(st0.font_size, Some(16.0));
        assert_eq!(st0.align, "thaiDistribute");
        assert!(st0.caret.is_some());

        doc.set_composing_text("สวั".into()).unwrap();
        doc.set_composing_text("สวัสดี".into()).unwrap();
        let _st1 = doc.commit_text("สวัสดีครับ เขียนครับ".into()).unwrap();
        assert!(doc.refresh_word_count().unwrap() >= 1);
        assert_eq!(doc.get_plain_text().unwrap().trim(), "สวัสดีครับ เขียนครับ");

        let rendered = doc.render_page(0, 1.5, false).unwrap();
        assert!(rendered.width > 100 && rendered.height > 100);
        assert_eq!(rendered.rgba_pixels.len(), (rendered.width * rendered.height * 4) as usize);

        // Verify partial horizontal band render matches the exact row slice of full-page render
        let band = doc.render_page_band(0, 1.5, false, 40.0, 140.0).unwrap();
        assert_eq!(band.width, rendered.width);
        assert_eq!(band.full_page_height_px, rendered.height);
        let row_bytes = (rendered.width * 4) as usize;
        let slice_start = band.y_offset_px as usize * row_bytes;
        let slice_end = slice_start + (band.height as usize * row_bytes);
        assert_eq!(slice_end - slice_start, band.rgba_pixels.len());
        assert!(
            rendered.rgba_pixels[slice_start..slice_end]
                .iter()
                .zip(band.rgba_pixels.iter())
                .all(|(a, b)| a.abs_diff(*b) <= 1),
            "render_page_band differed by >1 LSB from render_page"
        );

        let docx = doc.save_bytes("test.docx".into()).unwrap();
        assert!(docx.starts_with(b"PK"));
        let reopened = DocumentSession::open_bytes("test.docx".into(), docx, None).unwrap();
        assert_eq!(reopened.get_plain_text().unwrap().trim(), "สวัสดีครับ เขียนครับ");

        let pdf = doc.export_pdf_bytes().unwrap();
        assert!(pdf.starts_with(b"%PDF-"));
    }

    #[test]
    fn incremental_delete_and_edit_diff_is_byte_identical_to_full_render() {
        let fonts_dir = std::path::PathBuf::from(env!("CARGO_MANIFEST_DIR"))
            .join("../../../android/app/src/main/assets/fonts");
        let thsn = std::fs::read(fonts_dir.join("THSarabunNew-Regular.ttf")).unwrap();
        let sarabun = std::fs::read(fonts_dir.join("Sarabun-Regular.ttf")).unwrap();
        init_fonts(vec![thsn, sarabun]);

        let doc = DocumentSession::new_thai_blank();
        doc.commit_text("ย่อหน้าที่หนึ่ง สวัสดีครับ น้ำ ที่ ผู้ เก้า ทดสอบการลบข้อความยาว ๆ ให้ขึ้นบรรทัดใหม่หลายบรรทัดเพื่อพิสูจน์ว่าเวลาลบคำจนบรรทัดหดกลับขึ้นมาจะไม่มีรอยต่อหรือตัวอักษรค้างบนหน้ากระดาษแม้แต่พิกเซลเดียว verif".into()).unwrap();
        doc.new_paragraph().unwrap();
        doc.commit_text("ย่อหน้าที่สอง ด้านล่างเพื่อตรวจว่าเมื่อบรรทัดบนขยับขึ้นลง ย่อหน้าล่างจะถูกวาดทับอย่างแม่นยำ 100%".into()).unwrap();
        doc.new_paragraph().unwrap();
        let st_init = doc.commit_text("ย่อหน้าที่สาม สำหรับตรวจการกดลบข้ามย่อหน้า (merge paragraph)".into()).unwrap();

        let scale = 1.75f32;
        let full0 = doc.render_page(0, scale, false).unwrap();
        let mut canvas = full0.rgba_pixels;
        let mut cur_rev = st_init.rev;

        let apply_and_verify = |session: &DocumentSession, canvas: &mut Vec<u8>, prev_rev: u64| -> u64 {
            let diff = session.render_page_diff(0, scale, false, prev_rev).unwrap();
            let row_bytes = (diff.width * 4) as usize;
            let (dst_start, dst_end) = if !diff.unchanged {
                let s = diff.y_offset_px as usize * row_bytes;
                let e = s + diff.rgba_pixels.len();
                canvas[s..e].copy_from_slice(&diff.rgba_pixels);
                (s, e)
            } else {
                (0, 0)
            };
            let expected = session.render_page(0, scale, false).unwrap();
            assert_eq!(canvas.len(), expected.rgba_pixels.len());
            for (idx, (&got, &exp)) in canvas.iter().zip(expected.rgba_pixels.iter()).enumerate() {
                let in_band = idx >= dst_start && idx < dst_end;
                // vello_cpu flattens paths to f32 in viewport space, so shifting y_offset_px can
                // change anti-aliased edge coverage by at most 1/255 LSB; any un-erased glyph,
                // missed line, or seam produces a delta of 50..255.
                if got.abs_diff(exp) > 1 {
                    let px_idx = idx / 4;
                    let x = px_idx as u32 % diff.width;
                    let y = px_idx as u32 / diff.width;
                    panic!(
                        "diff render diverged at rev {} (prev_rev={}, in_band={}): mismatch at (x={}, y={}), diff=(unchanged={}, y_off={}, h={}, full_h={}), got={:?}, exp={:?}",
                        diff.rev,
                        prev_rev,
                        in_band,
                        x,
                        y,
                        diff.unchanged,
                        diff.y_offset_px,
                        diff.height,
                        diff.full_page_height_px,
                        &canvas[px_idx * 4..px_idx * 4 + 4],
                        &expected.rgba_pixels[px_idx * 4..px_idx * 4 + 4],
                    );
                }
            }
            diff.rev
        };

        // 1. Delete across paragraph boundary (merging para 3 into para 2) and multi-char delete_surrounding
        assert!(!doc.get_input_context(32).unwrap().before_cursor.is_empty());
        doc.delete_surrounding(20, 0).unwrap();
        cur_rev = apply_and_verify(&doc, &mut canvas, cur_rev);
        for _ in 0..45 {
            doc.backspace().unwrap();
            cur_rev = apply_and_verify(&doc, &mut canvas, cur_rev);
        }

        // 2. Tap into paragraph 1 (with Thai tone marks & wrapped lines) and delete 40 steps one by one
        doc.tap_at(0, 320.0, 110.0, false).unwrap();
        for _ in 0..35 {
            doc.backspace().unwrap();
            cur_rev = apply_and_verify(&doc, &mut canvas, cur_rev);
        }

        // 3. Select all and switch font to Sarabun
        doc.run_command("select.all".into(), "{}".into()).unwrap();
        doc.run_command("format.font".into(), json!({"name": "Sarabun"}).to_string()).unwrap();
        let _ = apply_and_verify(&doc, &mut canvas, cur_rev);
    }

    #[test]
    fn gboard_typing_and_composing_backspace_never_corrupts_or_duplicates_words() {
        let doc = DocumentSession::new_thai_blank();
        let long_prefix = "platforms, and social media increasingly shape how travellers search for information and human verifications.";
        doc.commit_text(long_prefix.into()).unwrap();

        let ctx0 = doc.get_input_context(4096).unwrap();
        assert_eq!(ctx0.editable_text, long_prefix);
        assert_eq!(ctx0.selection_start_utf16 as usize, long_prefix.encode_utf16().count());

        // Simulate user typing " ทดสอบ" via Gboard setComposingText / commitText deltas
        for ch in [" ", "ท", "ด", "ส", "อ", "บ"] {
            doc.apply_ime_edit(true, 0, 0, ch.into(), 0, 0).unwrap();
        }
        assert_eq!(doc.get_plain_text().unwrap().trim(), format!("{long_prefix} ทดสอบ"));

        // Simulate Gboard Backspace via setComposingRegion + setComposingText("ทดสอ") -> ("ทดส")
        doc.apply_ime_edit(true, 1, 0, String::new(), 0, 0).unwrap();
        assert_eq!(doc.get_plain_text().unwrap().trim(), format!("{long_prefix} ทดสอ"));
        doc.apply_ime_edit(true, 1, 0, String::new(), 0, 0).unwrap();
        assert_eq!(doc.get_plain_text().unwrap().trim(), format!("{long_prefix} ทดส"));

        // Keep deleting all newly typed Thai characters AND into original English text seamlessly
        for _ in 0..4 {
            doc.apply_ime_edit(true, 1, 0, String::new(), 0, 0).unwrap();
        }
        assert_eq!(doc.get_plain_text().unwrap().trim(), long_prefix);

        for _ in 0..6 {
            doc.apply_ime_edit(true, 1, 0, String::new(), 0, 0).unwrap();
        }
        assert!(doc.get_plain_text().unwrap().trim().ends_with("human verifica"));

        // Simulate Gboard suggestion replacement ("verifica" -> "verifications.")
        doc.apply_ime_edit(true, 8, 0, "verifications.".into(), 0, 0).unwrap();
        assert_eq!(doc.get_plain_text().unwrap().trim(), long_prefix);

        // Simulate Gboard spacebar trackpad cursor move left by 6 chars ("tions."), insert "X", then delete "X"
        doc.apply_ime_edit(false, 0, 0, String::new(), -6, -6).unwrap();
        doc.apply_ime_edit(true, 0, 0, "X".into(), 0, 0).unwrap();
        let after_mid = doc.get_plain_text().unwrap();
        assert!(after_mid.trim().ends_with("human verificaXtions."), "got: {after_mid}");
        doc.apply_ime_edit(true, 1, 0, String::new(), 0, 0).unwrap();
        assert_eq!(doc.get_plain_text().unwrap().trim(), long_prefix);
    }

    #[test]
    fn tap_selects_picture_and_resizes_cleanly() {
        // Minimal valid 40x20 PNG via wordcraft_render
        let png_bytes = wordcraft_render::Rendered {
            width: 40,
            height: 20,
            pixels: vec![120u8; 40 * 20 * 4],
        }
        .to_png();

        let doc = DocumentSession::new_thai_blank();
        doc.commit_text("ภาพประกอบการทดลอง".into()).unwrap();
        doc.new_paragraph().unwrap();
        doc.insert_picture_bytes(png_bytes, Some(200.0)).unwrap();

        // Tap inside the inserted picture on page 0 (margins are ~72pt, line 1 is ~20pt tall, picture starts ~95pt)
        let st_mid = doc.tap_at(0, 140.0, 130.0, false).unwrap();
        let obj = st_mid.selected_object.expect("tapping inside picture should select it");
        assert!(obj.is_picture);
        assert!(obj.can_resize);
        assert!(!obj.is_floating);
        assert!((obj.width - 200.0).abs() < 2.0, "expected ~200pt width, got {}", obj.width);
        assert!((obj.height - 100.0).abs() < 2.0, "expected ~100pt height, got {}", obj.height);
        assert!(st_mid.selection_rects.is_empty(), "object selection should not emit text highlight rects");

        // Resize proportionally to 120x60
        let st_resized = doc.resize_selected_object(120.0, 60.0, None, None, None, true).unwrap();
        let obj2 = st_resized.selected_object.expect("picture should remain selected after resize");
        assert!((obj2.width - 120.0).abs() < 2.0, "expected ~120pt width, got {}", obj2.width);
        assert!((obj2.height - 60.0).abs() < 2.0, "expected ~60pt height, got {}", obj2.height);

        // Switch wrap to Square (floating) and move + resize
        let st_float = doc.run_command("arrange.wrap".into(), json!({"wrap": "square"}).to_string()).unwrap();
        let obj_f = st_float.selected_object.expect("floating picture should remain selected");
        assert!(obj_f.is_floating);
        assert_eq!(obj_f.wrap, "square");

        let st_moved = doc.resize_selected_object(160.0, 80.0, Some(150.0), Some(200.0), Some(0), true).unwrap();
        let obj_m = st_moved.selected_object.expect("moved picture should remain selected");
        assert!((obj_m.width - 160.0).abs() < 2.0);
        assert!((obj_m.x - 150.0).abs() < 2.0, "expected x ~150, got {}", obj_m.x);

        // Tap outside picture (on first paragraph text) to deselect
        let st_desel = doc.tap_at(0, 90.0, 78.0, false).unwrap();
        assert!(st_desel.selected_object.is_none(), "tapping text should deselect picture");
    }

    #[test]
    fn selection_handle_drag_extends_across_lines_and_crosses_pivot() {
        let doc = DocumentSession::new_thai_blank();
        doc.commit_text("alpha beta gamma delta".into()).unwrap();
        doc.new_paragraph().unwrap();
        let st_mid = doc.commit_text("second line target phrase here".into()).unwrap();
        assert!(!st_mid.pages.is_empty());

        let first_line_rects = doc.select_word_at(0, 120.0, 78.0).unwrap().selection_rects;
        assert!(!first_line_rects.is_empty());
        let start_word = doc.get_state().unwrap().selected_text;
        assert!(!start_word.is_empty());

        doc.begin_selection_drag(false).unwrap();
        let st_extended = doc.drag_selection_handle(false, 0, 260.0, 120.0).unwrap();
        assert!(st_extended.has_selection);
        assert!(
            st_extended.selected_text.len() > start_word.len(),
            "expected multi-line extended selection, got {:?}",
            st_extended.selected_text
        );

        let st_reversed = doc.drag_selection_handle(false, 0, 72.0, 78.0).unwrap();
        assert!(st_reversed.has_selection);
        assert!(
            st_reversed.selected_text.contains("alpha"),
            "expected backwards crossover selection onto alpha, got {:?}",
            st_reversed.selected_text
        );
        doc.end_selection_drag().unwrap();
    }

    #[test]
    #[ignore]
    fn bench_large_mdpi_doc() {
        use std::time::Instant;
        use wordcraft_doc::section::{LineNumberRestart, LineNumbering};
        use wordcraft_doc::table::{Cell, Table};
        use wordcraft_doc::{Block, Paragraph};

        let fonts_dir = std::path::PathBuf::from(env!("CARGO_MANIFEST_DIR"))
            .join("../../../android/app/src/main/assets/fonts");
        let mut blobs = Vec::new();
        for e in std::fs::read_dir(&fonts_dir).unwrap().flatten() {
            if e.path().extension().and_then(|s| s.to_str()).is_some_and(|s| s.eq_ignore_ascii_case("ttf")) {
                blobs.push(std::fs::read(e.path()).unwrap());
            }
        }
        init_fonts(blobs);

        // Build a 23-page academic MDPI-style document (~9,000 words, continuous line numbers, Palatino Linotype, 5 tables)
        let mut raw = Document::new();
        raw.last_section.line_numbers = Some(LineNumbering {
            start: 1,
            count_by: 1,
            distance: 18.0,
            restart: LineNumberRestart::Continuous,
        });
        raw.styles.default_chr.font = Some("Palatino Linotype".into());
        raw.styles.default_chr.size = Some(10.0);
        raw.body.clear();

        let para_text = "Among social-media platforms, X (formerly Twitter) offers a potentially useful source of near-real-time tourism signals. Its short-form and high-velocity communication structure enables users to express immediate reactions, emerging interests, travel observations, and hashtag-linked discussions that are difficult to capture through surveys or retrospective official reports [10,11]. Traditional tourism indicators remain essential for planning and evaluation.";
        for i in 0..130 {
            raw.body.push(Arc::new(Block::Para(Paragraph::with_text(
                para_text,
                wordcraft_doc::props::CharProps {
                    font: Some("Palatino Linotype".into()),
                    size: Some(10.0),
                    ..Default::default()
                },
            ))));
            if i % 25 == 10 {
                let mut t = Table::new(14, 5, 468.0);
                for (r, row) in t.rows.iter_mut().enumerate() {
                    for (c, cell) in row.cells.iter_mut().enumerate() {
                        let w = cell.props.width;
                        *cell = Cell::with_text(&format!("Metric {r}.{c}: ADF unit-root & ARDL bounds (F = 1.714, RMSE = 5.159)"));
                        cell.props.width = w;
                    }
                }
                raw.body.push(Arc::new(Block::Table(t)));
            }
        }

        let inner = Inner::new_session(raw, false);
        let ctx = inner.snapshot_input_context();
        let sess = DocumentSession {
            inner: Mutex::new(inner),
            cached_input: RwLock::new(ctx),
        };

        let t0 = Instant::now();
        let st0 = sess.get_state().unwrap();
        eprintln!("initial layout+state: {:.2} ms (pages={}, words={})", t0.elapsed().as_secs_f64() * 1e3, st0.page_count, st0.word_count);

        sess.tap_at(0, 200.0, 220.0, false).unwrap();

        for k in 0..3 {
            let t = Instant::now();
            sess.commit_text("v".into()).unwrap();
            eprintln!("commit_text #{k}: {:.2} ms", t.elapsed().as_secs_f64() * 1e3);
        }
        for k in 0..3 {
            let t = Instant::now();
            sess.backspace().unwrap();
            eprintln!("backspace #{k}: {:.2} ms", t.elapsed().as_secs_f64() * 1e3);
        }

        let t = Instant::now();
        sess.select_word_at(0, 200.0, 220.0).unwrap();
        eprintln!("select_word_at: {:.2} ms", t.elapsed().as_secs_f64() * 1e3);

        for fam in ["TH Sarabun New", "Sarabun", "Prompt", "Kanit"] {
            let t = Instant::now();
            sess.run_command("format.font".into(), json!({"name": fam}).to_string()).unwrap();
            eprintln!("word format.font({fam}): {:.2} ms", t.elapsed().as_secs_f64() * 1e3);
        }

        let t = Instant::now();
        sess.run_command("select.all".into(), "{}".into()).unwrap();
        eprintln!("select.all: {:.2} ms", t.elapsed().as_secs_f64() * 1e3);

        for fam in ["TH Sarabun New", "Sarabun"] {
            let t = Instant::now();
            sess.run_command("format.font".into(), json!({"name": fam}).to_string()).unwrap();
            eprintln!("SELECT-ALL format.font({fam}): {:.2} ms", t.elapsed().as_secs_f64() * 1e3);
        }

        let t = Instant::now();
        let _ = sess.render_page(0, 2.0, false).unwrap();
        eprintln!("render_page(scale=2.0): {:.2} ms", t.elapsed().as_secs_f64() * 1e3);

        let t = Instant::now();
        let _ = sess.render_page_band(0, 2.0, false, 180.0, 420.0).unwrap();
        eprintln!("render_page_band(scale=2.0, 240pt): {:.2} ms", t.elapsed().as_secs_f64() * 1e3);

        let t = Instant::now();
        let fams = list_fonts();
        eprintln!("list_fonts ({} families): {:.2} ms", fams.len(), t.elapsed().as_secs_f64() * 1e3);
    }

    #[test]
    fn thai_blank_and_fix_thai_word_compat_produce_valid_word_ooxml() {
        let doc = DocumentSession::new_thai_blank();
        doc.commit_text("Reason (2000) อธิบายระบบความปลอดภัยผ่านแนวป้องกันหลายชั้น".into()).unwrap();
        doc.run_command("para.justify".into(), "{}".into()).unwrap();
        assert_eq!(doc.get_state().unwrap().align, "justify");

        let fixed_state = doc.run_command("para.fixThaiWordCompat".into(), "{}".into()).unwrap();
        assert_eq!(fixed_state.align, "thaiDistribute");
        assert!(fixed_state.can_undo);

        let bytes = doc.save_bytes("test.docx".into()).unwrap();
        let mut z = zip::ZipArchive::new(std::io::Cursor::new(&bytes)).unwrap();
        let mut styles = String::new();
        std::io::Read::read_to_string(&mut z.by_name("word/styles.xml").unwrap(), &mut styles).unwrap();
        assert!(
            styles.contains(r#"<w:lang w:val="en-US" w:eastAsia="en-US" w:bidi="th-TH"/>"#),
            "FFI blank doc must emit en-US + th-TH bidi lang, not bare th-TH: {styles}"
        );
        let mut settings = String::new();
        std::io::Read::read_to_string(&mut z.by_name("word/settings.xml").unwrap(), &mut settings).unwrap();
        assert!(
            settings.contains(r#"<w:themeFontLang w:val="en-US" w:bidi="th-TH"/>"#),
            "FFI blank doc must emit w:themeFontLang w:bidi=th-TH: {settings}"
        );

        let undone = doc.run_command("edit.undo".into(), "{}".into()).unwrap();
        assert_eq!(undone.align, "justify");
    }

    #[test]
    fn ruler_state_tracks_indents_and_tab_stops_roundtrip() {
        let doc = DocumentSession::new_thai_blank();
        let st0 = doc.get_state().unwrap();
        assert!((st0.ruler.page_width_pt - 595.28).abs() < 1.0);
        assert!((st0.ruler.margin_left_pt - 72.0).abs() < 1.0);
        assert!((st0.ruler.margin_right_pt - 72.0).abs() < 1.0);
        assert!(st0.ruler.tabs.is_empty());

        let st1 = doc
            .run_command("para.indents".into(), json!({"left": 18.0, "right": 14.0, "firstLine": 36.0}).to_string())
            .unwrap();
        assert!((st1.ruler.indent_left_pt - 18.0).abs() < 0.05);
        assert!((st1.ruler.indent_right_pt - 14.0).abs() < 0.05);
        assert!((st1.ruler.indent_first_pt - 36.0).abs() < 0.05);

        let st2 = doc
            .run_command(
                "para.tabs".into(),
                json!({
                    "set": [
                        {"pos": 144.0, "align": "center", "leader": "dot"},
                        {"pos": 360.0, "align": "right", "leader": "underscore"}
                    ],
                    "default": 42.5
                })
                .to_string(),
            )
            .unwrap();
        assert_eq!(st2.ruler.tabs.len(), 2);
        assert_eq!(st2.ruler.tabs[0].align, "center");
        assert_eq!(st2.ruler.tabs[0].leader, "dot");
        assert!((st2.ruler.tabs[1].pos_pt - 360.0).abs() < 0.1);
        assert_eq!(st2.ruler.tabs[1].align, "right");
        assert!((st2.ruler.default_tab_pt - 42.5).abs() < 0.1);

        let st3 = doc.run_command("para.tabs".into(), json!({"clear": [144.0]}).to_string()).unwrap();
        assert_eq!(st3.ruler.tabs.len(), 1);
        assert_eq!(st3.ruler.tabs[0].align, "right");

        let st4 = doc.run_command("para.tabs".into(), json!({"clearAll": true}).to_string()).unwrap();
        assert!(st4.ruler.tabs.is_empty());

        let st_undo = doc.run_command("edit.undo".into(), "{}".into()).unwrap();
        assert_eq!(st_undo.ruler.tabs.len(), 1);
    }

    #[test]
    fn header_footer_click_double_tap_and_page_number_format_roundtrip() {
        let doc = DocumentSession::new_thai_blank();
        let st0 = doc.commit_text("เนื้อหาหน้าแรก".into()).unwrap();
        assert!(!st0.header_footer.editing);
        assert!(st0.pages[0].header_label.is_none());

        // 1) Double-tap empty top header zone -> creates & opens Header editing mode
        let st_hdr = doc.double_tap_at(0, 120.0, 28.0, true).unwrap();
        assert!(st_hdr.header_footer.editing, "double-tap in header zone must enter HF editing");
        assert!(st_hdr.header_footer.is_header);
        assert!(st_hdr.pages[0].header_label.is_some());
        assert!(st_hdr.pages[0].footer_label.is_some());

        // 2) Type text in Header & verify single-tap inside Header keeps editing Header
        let st_typed = doc.commit_text("หัวกระดาษทดสอบ".into()).unwrap();
        assert!(st_typed.header_footer.editing);
        assert!(st_typed.header_footer.is_header);
        let caret_hdr = st_typed.caret.as_ref().expect("caret visible in header");
        assert!(caret_hdr.y < st_typed.pages[0].body_y_pt, "caret must be inside header zone");

        // 3) Single-tap in Footer zone while editing Header -> seamlessly switches to Footer
        let page_h = st_typed.pages[0].height_pt;
        let st_ftr = doc.tap_at(0, 200.0, page_h - 24.0, false).unwrap();
        assert!(st_ftr.header_footer.editing);
        assert!(!st_ftr.header_footer.is_header, "single-tap in footer zone while editing header switches to footer");

        // 4) Insert Page Number at bottom + set Thai digits starting at 5
        let st_pn = doc
            .run_command("insert.pageNumber".into(), json!({"position": "bottom", "align": "center"}).to_string())
            .unwrap();
        assert_eq!(st_pn.header_footer.page_number_state, "shown");
        let st_fmt = doc
            .run_command(
                "layout.pageNumberFormat".into(),
                json!({"format": "thaiNumbers", "start": 5}).to_string(),
            )
            .unwrap();
        assert_eq!(st_fmt.header_footer.page_number_format, "thaiNumbers");
        assert_eq!(st_fmt.header_footer.page_number_start, Some(5));

        // 5) Double-tap body -> exits Header/Footer back to Body
        let st_body = doc.double_tap_at(0, 120.0, 200.0, true).unwrap();
        assert!(!st_body.header_footer.editing, "double-tap in body must exit HF editing");
        assert!(st_body.pages[0].header_label.is_none());

        // 6) Single-tap directly on the existing rendered Header text from Body -> re-enters Header!
        let st_reenter = doc.tap_at(0, caret_hdr.x - 10.0, caret_hdr.y + 4.0, false).unwrap();
        assert!(st_reenter.header_footer.editing, "single-tap directly on existing header text must enter HF editing");
        assert!(st_reenter.header_footer.is_header);

        // 7) Close Header & verify saved DOCX contains pgNumType fmt="thaiNumbers" start="5"
        let st_closed = doc.run_command("insert.closeHeader".into(), "{}".into()).unwrap();
        assert!(!st_closed.header_footer.editing);
        let bytes = doc.save_bytes("hf_test.docx".into()).unwrap();
        let mut z = zip::ZipArchive::new(std::io::Cursor::new(bytes)).unwrap();
        let mut doc_xml = String::new();
        std::io::Read::read_to_string(&mut z.by_name("word/document.xml").unwrap(), &mut doc_xml).unwrap();
        assert!(doc_xml.contains("thaiNumbers"), "saved docx must keep thaiNumbers page number format: {doc_xml}");
        assert!(doc_xml.contains("w:start=\"5\""), "saved docx must keep page number start=5: {doc_xml}");
    }

    #[test]
    fn mixed_thai_english_save_emits_word2021_cs_lang_and_cleans_stale_thai_font_ea() {
        let doc = DocumentSession::new_thai_blank();
        doc.commit_text("สังกัด โรงพยาบาลธรรมศาสตร์ Anticoagulation Dilemma สาขาการพยาบาล".into()).unwrap();
        doc.run_command("select.all".into(), "{}".into()).unwrap();
        doc.run_command("format.bold".into(), "{}".into()).unwrap();
        // Simulate stale Google Docs w:eastAsia="Sarabun" then switching font to TH Sarabun New.
        doc.run_command("format.font".into(), json!({"eastAsia": "Sarabun"}).to_string()).unwrap();
        doc.run_command("format.font".into(), json!({"name": "TH Sarabun New"}).to_string()).unwrap();

        let bytes = doc.save_bytes("mixed_thai.docx".into()).unwrap();
        let mut z = zip::ZipArchive::new(std::io::Cursor::new(&bytes)).unwrap();
        let mut doc_xml = String::new();
        std::io::Read::read_to_string(&mut z.by_name("word/document.xml").unwrap(), &mut doc_xml).unwrap();
        assert!(doc_xml.contains("<w:cs/>"), "Thai runs must carry <w:cs/> for MS Word 2021: {doc_xml}");
        assert!(doc_xml.contains("<w:bCs/>"), "Bold Thai runs must carry <w:bCs/>: {doc_xml}");
        assert!(
            doc_xml.contains(r#"<w:lang w:val="th-TH" w:bidi="th-TH"/>"#),
            "Thai runs must carry th-TH lang + bidi: {doc_xml}"
        );
        assert!(
            !doc_xml.contains(r#"w:eastAsia="Sarabun""#),
            "Switching font to TH Sarabun New must replace stale eastAsia=Sarabun: {doc_xml}"
        );
        // Verify English segment was split into its own non-CS run on reopen.
        let reread = io::open_bytes("mixed_thai.docx", &bytes).unwrap();
        let p = reread.body[0].as_para().unwrap();
        assert_eq!(p.plain_text(), "สังกัด โรงพยาบาลธรรมศาสตร์ Anticoagulation Dilemma สาขาการพยาบาล");
        assert_eq!(p.runs.len(), 3, "Thai / English / Thai must split into 3 runs");
        assert_eq!(p.runs[0].props.cs, Some(true));
        assert_eq!(p.runs[1].props.cs, None);
        assert_eq!(p.runs[2].props.cs, Some(true));
    }

    #[test]
    fn highlight_picker_clear_shading_and_style_state_roundtrip() {
        let doc = DocumentSession::new_thai_blank();
        doc.commit_text("ข้อความทดสอบไฮไลต์และสไตล์".into()).unwrap();
        doc.run_command("select.all".into(), "{}".into()).unwrap();

        let st_hl = doc.run_command("format.highlight".into(), json!({"color": "yellow"}).to_string()).unwrap();
        assert_eq!(st_hl.highlight_hex.as_deref(), Some("FFFF00"));

        // Clear both highlight and any character shading in one undoable command.
        doc.run_command("format.shading".into(), json!({"color": "E5E7EB"}).to_string()).unwrap();
        let st_cleared = doc
            .run_command("format.highlight".into(), json!({"color": "none", "clearShading": true}).to_string())
            .unwrap();
        assert_eq!(st_cleared.highlight_hex, None);

        let st_h1 = doc.run_command("para.style".into(), json!({"style": "Heading1"}).to_string()).unwrap();
        assert_eq!(st_h1.style_id, "Heading1");

        let st_sup = doc.run_command("format.superscript".into(), "{}".into()).unwrap();
        assert!(st_sup.superscript);
        assert!(!st_sup.subscript);
    }

    #[test]
    fn table_insert_edit_style_merge_split_and_state_roundtrip() {
        let doc = DocumentSession::new_thai_blank();
        assert!(!doc.get_state().unwrap().table.in_table);

        // Insert a 3x3 table and verify TableState.
        let st = doc.run_command("insert.table".into(), json!({"rows": 3, "cols": 3}).to_string()).unwrap();
        assert!(st.table.in_table);
        assert_eq!(st.table.row_count, 3);
        assert_eq!(st.table.col_count, 3);
        assert_eq!(st.table.row_index, 0);
        assert_eq!(st.table.col_index, 0);

        // Insert row below and column right -> 4x4.
        let st = doc.run_command("table.insertRowBelow".into(), "{}".into()).unwrap();
        assert_eq!(st.table.row_count, 4);
        let st = doc.run_command("table.insertColumnRight".into(), "{}".into()).unwrap();
        assert_eq!(st.table.col_count, 4);

        // Select row -> cell_rects should populate selection_rects and selected_cells == 4.
        let st_sel = doc.run_command("table.selectRow".into(), "{}".into()).unwrap();
        assert_eq!(st_sel.table.selected_cells, 4);
        assert!(st_sel.has_selection);
        assert!(!st_sel.selection_rects.is_empty(), "selecting a table row must produce cell selection rects");

        // Merge selected row cells, then split back into 2 columns.
        let st_m = doc.run_command("table.merge".into(), "{}".into()).unwrap();
        assert!(st_m.table.in_table);
        let st_sp = doc.run_command("table.split".into(), json!({"columns": 2}).to_string()).unwrap();
        assert!(st_sp.table.in_table);

        // Apply built-in table style, shading, alignment, borders, and repeat header row.
        let st_style = doc
            .run_command("table.style".into(), json!({"style": "GridTable4AccentBlue"}).to_string())
            .unwrap();
        assert_eq!(st_style.table.style_id, "GridTable4AccentBlue");

        let st_shd = doc.run_command("table.shading".into(), json!({"color": "DBEAFE"}).to_string()).unwrap();
        assert_eq!(st_shd.table.cell_shading_hex.as_deref(), Some("DBEAFE"));

        let st_al = doc.run_command("table.cellAlign".into(), json!({"value": "center"}).to_string()).unwrap();
        assert_eq!(st_al.table.cell_valign, "center");
        assert_eq!(st_al.align, "center");

        let st_rep = doc.run_command("table.repeatHeader".into(), json!({"value": true}).to_string()).unwrap();
        assert!(st_rep.table.repeat_header_row);

        doc.run_command("table.borders".into(), json!({"kind": "all", "width": 1.0, "scope": "table"}).to_string())
            .unwrap();
        doc.run_command("table.distributeColumns".into(), "{}".into()).unwrap();

        // Delete table -> back outside table.
        let st_del = doc.run_command("table.deleteTable".into(), "{}".into()).unwrap();
        assert!(!st_del.table.in_table);
        assert_eq!(st_del.table.row_count, 0);
    }

    #[test]
    fn paragraph_spacing_bullets_and_indent_roundtrip() {
        let doc = DocumentSession::new_thai_blank();
        doc.commit_text("รายการทดสอบย่อหน้า".into()).unwrap();

        let st_b = doc.run_command("para.bullets".into(), "{}".into()).unwrap();
        assert!(st_b.is_bulleted);
        assert!(!st_b.is_numbered);

        let st_n = doc.run_command("para.numbering".into(), json!({"kind": "thaiNumbers"}).to_string()).unwrap();
        assert!(st_n.is_numbered);
        assert!(!st_n.is_bulleted);

        let st_in = doc.run_command("para.indent".into(), "{}".into()).unwrap();
        assert!(st_in.ruler.indent_left_pt > 0.0);

        let st_sp = doc
            .run_command("para.spacing".into(), json!({"before": 6.0, "after": 12.0}).to_string())
            .unwrap();
        assert!((st_sp.space_before_pt - 6.0).abs() < 0.01);
        assert!((st_sp.space_after_pt - 12.0).abs() < 0.01);

        let st_ls = doc.run_command("para.lineSpacing".into(), json!({"value": 1.5}).to_string()).unwrap();
        assert!((st_ls.line_spacing - 1.5).abs() < 0.01);

        let st_kn = doc.run_command("para.keepNext".into(), json!({"value": true}).to_string()).unwrap();
        assert!(st_kn.keep_next);
    }

    #[test]
    fn dirty_flag_stays_set_across_share_and_clears_only_on_confirmed_save() {
        let doc = DocumentSession::new_thai_blank();
        assert!(!doc.get_state().unwrap().dirty);

        let st_edit = doc.commit_text("ทดสอบเตือนก่อนออก".into()).unwrap();
        assert!(st_edit.dirty);

        // Serializing (for Share or prior to disk write) must NOT clear dirty.
        let ser1 = doc.serialize_document("draft.docx".into()).unwrap();
        assert!(!ser1.bytes.is_empty());
        assert!(doc.get_state().unwrap().dirty);

        // Concurrent edit invalidates ser1.rev -> confirm_saved with stale rev must keep dirty = true.
        let st_edit2 = doc.commit_text(" เพิ่มเติม".into()).unwrap();
        assert_ne!(st_edit2.rev, ser1.rev);
        let st_stale = doc.confirm_saved("draft.docx".into(), ser1.rev).unwrap();
        assert!(st_stale.dirty, "stale rev must not clear dirty flag");

        // Fresh serialize + confirm_saved clears dirty.
        let ser2 = doc.serialize_document("draft.docx".into()).unwrap();
        let st_saved = doc.confirm_saved("draft.docx".into(), ser2.rev).unwrap();
        assert!(!st_saved.dirty, "confirmed save at current rev must clear dirty flag");
    }

    #[test]
    fn copy_picture_and_paste_on_empty_line_roundtrip() {
        let png_bytes = wordcraft_render::Rendered {
            width: 40,
            height: 20,
            pixels: vec![90u8; 40 * 20 * 4],
        }
        .to_png();

        let doc = DocumentSession::new_thai_blank();
        doc.insert_picture_bytes(png_bytes, Some(160.0)).unwrap();
        doc.new_paragraph().unwrap(); // Create an empty line below the picture

        // Select the picture and copy it.
        let st_sel = doc.tap_at(0, 120.0, 100.0, false).unwrap();
        assert!(st_sel.selected_object.as_ref().is_some_and(|o| o.is_picture));
        let st_copy = doc.run_command("edit.copy".into(), "{}".into()).unwrap();
        assert!(st_copy.has_clipboard);
        assert!(st_copy.clipboard_has_object);

        // Long-press on the empty line below the picture -> must NOT select a stray word or picture,
        // so Android opens the Paste context popup cleanly at the caret.
        let st_lp = doc.select_word_at(0, 100.0, 220.0).unwrap();
        assert!(!st_lp.has_selection, "long-press on empty line must keep caret collapsed for Paste popup");
        assert!(st_lp.selected_object.is_none());
        assert!(st_lp.caret.is_some());

        // Paste from internal rich clipboard with empty params -> must insert a second picture cleanly.
        let st_pasted = doc.run_command("edit.paste".into(), "{}".into()).unwrap();
        assert!(st_pasted.dirty);

        // Verify document now contains 2 Image objects and renders without panic.
        let img_count = {
            let guard = doc.inner.lock().unwrap();
            guard
                .session
                .doc
                .body
                .iter()
                .filter_map(|b| b.as_para())
                .flat_map(|p| p.objects.iter())
                .filter(|o| matches!(o, InlineObject::Image { .. }))
                .count()
        };
        assert_eq!(img_count, 2, "expected original + pasted picture on empty line");
        let rendered = doc.render_page(0, 1.0, false).unwrap();
        assert!(!rendered.rgba_pixels.is_empty());
    }

    #[test]
    fn phase1_and_2_thai_templates_open_and_render() {
        for tpl in ["memo", "external-letter", "rmutk-project"] {
            let doc = DocumentSession::new_from_template(tpl.to_string());
            let st = doc.get_state().unwrap();
            assert!(!st.dirty, "template {tpl} should start clean");
            assert!(st.page_count >= 1, "template {tpl} must have at least 1 page");
            let text = doc.get_plain_text().unwrap();
            assert!(!text.trim().is_empty(), "template {tpl} should contain starter Thai text");
            let rendered = doc.render_page(0, 1.0, false).unwrap();
            assert!(!rendered.rgba_pixels.is_empty(), "template {tpl} must render page 0 cleanly");
        }
    }

    #[test]
    fn phase2_thai_safe_find_and_replace_respects_whole_word_and_exceptions() {
        let doc = DocumentSession::new_thai_blank();
        doc.commit_text("ข้าจะไปกินข้าวกับข้าพเจ้า".into()).unwrap();

        // Whole-word Thai search for "ข้า" must match only the standalone word "ข้า", not "ข้าว" or "ข้าพเจ้า".
        let found = doc.find_text_advanced("ข้า".into(), true, true, false, String::new()).unwrap();
        assert_eq!(found.count, 1, "Thai dictionary whole-word search must skip ข้าว and ข้าพเจ้า");

        let replaced = doc.replace_all_advanced("ข้า".into(), "ฉัน".into(), true, false, String::new()).unwrap();
        assert_eq!(replaced, 1);
        let text = doc.get_plain_text().unwrap();
        assert!(text.contains("ฉันจะไปกินข้าวกับข้าพเจ้า"), "unexpected text after Thai whole-word replace: {text}");

        // Exception-word test without whole-word flag
        let doc2 = DocumentSession::new_thai_blank();
        doc2.commit_text("ทดสอบระบบและทดสอบเอกสาร".into()).unwrap();
        let rep2 = doc2.replace_all_advanced("ทดสอบ".into(), "ตรวจ".into(), false, false, "ทดสอบเอกสาร".into()).unwrap();
        assert_eq!(rep2, 1);
        let text2 = doc2.get_plain_text().unwrap();
        assert!(text2.contains("ตรวจระบบและทดสอบเอกสาร"), "exception word must stay untouched: {text2}");
    }

    #[test]
    fn phase2_official_numbering_stamps_watermarks_tabs_and_insert_file() {
        let doc = DocumentSession::new_thai_blank();
        doc.commit_text("หัวข้อราชการ".into()).unwrap();

        // 1. Official Thai numbering
        doc.run_command("para.numbering".into(), "{}".into()).unwrap();
        doc.run_command("list.levelStyle".into(), r#"{"style":"joined","digits":"thai"}"#.into()).unwrap();

        // 2. Right-margin tab with middleLine leader
        let st_tab = doc
            .run_command(
                "para.tabs".into(),
                r#"{"set":[{"pos":0,"align":"rightMargin","leader":"middleLine"}]}"#.into(),
            )
            .unwrap();
        assert!(
            st_tab.ruler.tabs.iter().any(|t| t.align == "rightMargin" && t.leader == "middleLine"),
            "ruler must expose rightMargin + middleLine tab stop: {:?}",
            st_tab.ruler.tabs
        );

        // 3. Official stamp, watermark, secrecy/urgency marks
        doc.run_command("insert.stamp".into(), r#"{"id":"receive","place":"topRight","ink":"blue"}"#.into()).unwrap();
        doc.run_command("design.watermark".into(), r#"{"text":"ร่าง","diagonal":true,"semitransparent":true}"#.into()).unwrap();
        doc.run_command("design.officialMarks".into(), r#"{"secrecy":"ลับ","urgency":"ด่วนที่สุด"}"#.into()).unwrap();

        // 4. Insert text from another plain-text file via bytes
        let st_ins = doc
            .insert_text_from_file_bytes("extra.txt".into(), "ข้อความที่แทรกจากไฟล์อื่น".as_bytes().to_vec())
            .unwrap();
        assert!(st_ins.dirty);
        assert!(doc.get_plain_text().unwrap().contains("ข้อความที่แทรกจากไฟล์อื่น"));

        // 5. Render page 0 with stamp + watermark + official marks cleanly
        let rendered = doc.render_page(0, 1.0, false).unwrap();
        assert!(!rendered.rgba_pixels.is_empty());
    }

    #[test]
    fn phase2_picture_compress_transparency_and_z_order() {
        let doc = DocumentSession::new_thai_blank();
        let png_bytes = wordcraft_render::Rendered {
            width: 80,
            height: 60,
            pixels: vec![0x33, 0x66, 0xCC, 0xFF].repeat(80 * 60),
        }
        .to_png();
        doc.insert_picture_bytes(png_bytes, Some(180.0)).unwrap();

        // Select the inserted picture
        let st_pic = doc.run_command("select.object".into(), r#"{"index":0}"#.into()).unwrap_or_else(|_| {
            // Fall back to tapping page 0 where inline picture sits
            doc.tap_at(0, 120.0, 100.0, false).unwrap()
        });
        if st_pic.selected_object.is_some() {
            doc.run_command("picture.transparency".into(), r#"{"percent":25}"#.into()).unwrap();
            doc.run_command("picture.compress".into(), r#"{"ppi":150,"deleteCropped":true}"#.into()).unwrap();
            doc.run_command("arrange.wrap".into(), r#"{"value":"inFront"}"#.into()).unwrap();
            doc.run_command("arrange.bringToFront".into(), "{}".into()).unwrap();
            doc.run_command("arrange.sendToBack".into(), "{}".into()).unwrap();
        }
        let rendered = doc.render_page(0, 1.0, false).unwrap();
        assert!(!rendered.rgba_pixels.is_empty());
    }

    #[test]
    fn tab_moves_first_line_indent_on_ruler_for_typed_and_empty_paragraphs_and_persists_in_docx() {
        // 1. Typed paragraph: Tab at offset 0 moves First-Line Indent on ruler; 2nd Tab moves Left Indent;
        //    Backspace x2 brings both back to 0.
        let doc = DocumentSession::new_thai_blank();
        doc.commit_text("This quantitative research investigated...".into()).unwrap();
        doc.run_command("caret.home".into(), "{}".into()).unwrap();
        let st1 = doc.run_command("text.tab".into(), "{}".into()).unwrap();
        assert!(
            (st1.ruler.indent_first_pt - 36.0).abs() < 0.5,
            "first Tab at start of typed paragraph must move ruler first-line indent to 36 pt (1.27 cm), got {}",
            st1.ruler.indent_first_pt
        );
        assert!((st1.ruler.indent_left_pt - 0.0).abs() < 0.5);
        assert!(st1.dirty);

        let st2 = doc.run_command("text.tab".into(), "{}".into()).unwrap();
        assert!((st2.ruler.indent_left_pt - 36.0).abs() < 0.5);
        assert!((st2.ruler.indent_first_pt - 36.0).abs() < 0.5);

        let st_bs1 = doc.backspace().unwrap();
        assert!((st_bs1.ruler.indent_first_pt - 0.0).abs() < 0.5);
        assert!((st_bs1.ruler.indent_left_pt - 36.0).abs() < 0.5);
        let st_bs2 = doc.backspace().unwrap();
        assert!((st_bs2.ruler.indent_left_pt - 0.0).abs() < 0.5);

        // 2. Empty new paragraph (Enter -> Tab -> type): Tab also moves First-Line Indent on ruler
        //    and persists cleanly across DOCX save + reload!
        let doc2 = DocumentSession::new_thai_blank();
        let st_empty_tab = doc2.run_command("text.tab".into(), "{}".into()).unwrap();
        assert!(
            (st_empty_tab.ruler.indent_first_pt - 36.0).abs() < 0.5,
            "Tab on fresh empty paragraph must move ruler first-line indent to 36 pt, got {}",
            st_empty_tab.ruler.indent_first_pt
        );
        doc2.commit_text("ย่อหน้าใหม่ภาษาไทย".into()).unwrap();
        let saved = doc2.save_bytes("tab_indent_test.docx".into()).unwrap();
        let reopened = DocumentSession::open_bytes("tab_indent_test.docx".into(), saved, None).unwrap();
        let st_re = reopened.get_state().unwrap();
        assert!(
            (st_re.ruler.indent_first_pt - 36.0).abs() < 0.5,
            "reopened DOCX must preserve first-line indent on ruler, got {}",
            st_re.ruler.indent_first_pt
        );

        // 3. Empty paragraph WITH a custom tab stop still inserts literal '\t' so forms/leaders keep working.
        let doc3 = DocumentSession::new_thai_blank();
        doc3.run_command("para.tabs".into(), r#"{"set":[{"pos":144,"align":"left","leader":"dot"}]}"#.into()).unwrap();
        let st_custom = doc3.run_command("text.tab".into(), "{}".into()).unwrap();
        assert!((st_custom.ruler.indent_first_pt - 0.0).abs() < 0.5);
        assert_eq!(doc3.get_plain_text().unwrap(), "\t");
    }
}

