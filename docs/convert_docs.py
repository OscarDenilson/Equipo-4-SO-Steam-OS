import os
import re
from docx import Document
from docx.shared import Inches, Pt, RGBColor
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.enum.table import WD_TABLE_ALIGNMENT
from docx.oxml import OxmlElement, parse_xml
from docx.oxml.ns import nsdecls, qn

ARTIFACTS_DIR = r"C:\Users\oscar\.gemini\antigravity-ide\brain\24a8e6fa-5565-447c-a9c4-f919db64435c"
DOCS_DIR = r"c:\Users\oscar\OneDrive\Escritorio\Sistemas Operativo Steam OS\docs"

# Colors
COLOR_STEAM_DARK = RGBColor(23, 26, 33)      # #171a21
COLOR_STEAM_BLUE = RGBColor(26, 159, 255)    # #1a9fff
COLOR_NAVY_TITLE = RGBColor(16, 44, 87)      # Deep blue
COLOR_TEXT_MAIN  = RGBColor(33, 37, 41)
COLOR_TEXT_MUTED = RGBColor(108, 117, 125)
COLOR_CODE_BG    = "F4F6F9"
COLOR_TH_BG      = "171A21"
COLOR_TH_TEXT    = RGBColor(255, 255, 255)
COLOR_BORDER     = "CCCCCC"

def set_cell_background(cell, fill_hex):
    tcPr = cell._tc.get_or_add_tcPr()
    shd = parse_xml(f'<w:shd {nsdecls("w")} w:fill="{fill_hex}"/>')
    tcPr.append(shd)

def set_cell_margins(cell, top=100, bottom=100, left=150, right=150):
    tcPr = cell._tc.get_or_add_tcPr()
    tcMar = parse_xml(f'<w:tcMar {nsdecls("w")}><w:top w:w="{top}" w:type="dxa"/><w:bottom w:w="{bottom}" w:type="dxa"/><w:left w:w="{left}" w:type="dxa"/><w:right w:w="{right}" w:type="dxa"/></w:tcMar>')
    tcPr.append(tcMar)

def set_table_borders(table, color=COLOR_BORDER, sz="4", val="single"):
    tblPr = table._tbl.tblPr
    borders = parse_xml(
        f'<w:tblBorders {nsdecls("w")}>'
        f'<w:top w:val="{val}" w:sz="{sz}" w:space="0" w:color="{color}"/>'
        f'<w:bottom w:val="{val}" w:sz="{sz}" w:space="0" w:color="{color}"/>'
        f'<w:insideH w:val="{val}" w:sz="{sz}" w:space="0" w:color="{color}"/>'
        f'<w:insideV w:val="{val}" w:sz="{sz}" w:space="0" w:color="{color}"/>'
        f'<w:left w:val="none"/>'
        f'<w:right w:val="none"/>'
        f'</w:tblBorders>'
    )
    tblPr.append(borders)

def add_styled_heading(doc, text, level):
    p = doc.add_paragraph()
    run = p.add_run(text)
    run.bold = True
    p.paragraph_format.keep_with_next = True
    
    if level == 1:
        p.paragraph_format.space_before = Pt(18)
        p.paragraph_format.space_after = Pt(6)
        run.font.size = Pt(20)
        run.font.color.rgb = COLOR_NAVY_TITLE
    elif level == 2:
        p.paragraph_format.space_before = Pt(14)
        p.paragraph_format.space_after = Pt(4)
        run.font.size = Pt(15)
        run.font.color.rgb = COLOR_STEAM_BLUE
    elif level == 3:
        p.paragraph_format.space_before = Pt(10)
        p.paragraph_format.space_after = Pt(2)
        run.font.size = Pt(12)
        run.font.color.rgb = COLOR_STEAM_DARK
    return p

def add_code_block(doc, code_lines):
    table = doc.add_table(rows=1, cols=1)
    table.alignment = WD_TABLE_ALIGNMENT.CENTER
    cell = table.cell(0, 0)
    set_cell_background(cell, COLOR_CODE_BG)
    set_cell_margins(cell, top=120, bottom=120, left=180, right=180)
    
    # Border for code block
    tcPr = cell._tc.get_or_add_tcPr()
    tcBorders = parse_xml(f'<w:tcBorders {nsdecls("w")}><w:left w:val="single" w:sz="24" w:color="1A9FFF"/><w:top w:val="none"/><w:right w:val="none"/><w:bottom w:val="none"/></w:tcBorders>')
    tcPr.append(tcBorders)
    
    p = cell.paragraphs[0]
    p.paragraph_format.space_before = Pt(2)
    p.paragraph_format.space_after = Pt(2)
    p.paragraph_format.line_spacing = 1.15
    
    full_code = "\n".join(code_lines)
    run = p.add_run(full_code)
    run.font.name = "Consolas"
    run.font.size = Pt(8.5)
    run.font.color.rgb = RGBColor(40, 44, 52)
    
    doc.add_paragraph().paragraph_format.space_after = Pt(4)

def add_image_with_caption(doc, img_path, caption_text, width_inches=4.8):
    if os.path.exists(img_path):
        p_img = doc.add_paragraph()
        p_img.alignment = WD_ALIGN_PARAGRAPH.CENTER
        p_img.paragraph_format.space_before = Pt(8)
        p_img.paragraph_format.space_after = Pt(2)
        p_img.add_run().add_picture(img_path, width=Inches(width_inches))
        
        p_cap = doc.add_paragraph()
        p_cap.alignment = WD_ALIGN_PARAGRAPH.CENTER
        p_cap.paragraph_format.space_before = Pt(0)
        p_cap.paragraph_format.space_after = Pt(12)
        r_cap = p_cap.add_run(f"Figura: {caption_text}")
        r_cap.font.size = Pt(9)
        r_cap.font.italic = True
        r_cap.font.color.rgb = COLOR_TEXT_MUTED

def parse_markdown_to_docx(md_content, output_path, is_user_manual=False):
    doc = Document()
    
    # Page Setup - Normal Margins (1 inch)
    for section in doc.sections:
        section.top_margin = Inches(0.9)
        section.bottom_margin = Inches(0.9)
        section.left_margin = Inches(0.9)
        section.right_margin = Inches(0.9)
    
    lines = md_content.splitlines()
    i = 0
    in_code_block = False
    code_lines = []
    
    # Track images inserted in User Manual
    inserted_login_img = False
    inserted_menu_img = False
    inserted_integrantes_img = False
    inserted_fundamentales_img = False

    while i < len(lines):
        line = lines[i].rstrip()
        
        # Check code fence
        if line.startswith("```"):
            if in_code_block:
                add_code_block(doc, code_lines)
                code_lines = []
                in_code_block = False
            else:
                in_code_block = True
                code_lines = []
            i += 1
            continue
            
        if in_code_block:
            code_lines.append(line)
            i += 1
            continue
            
        # Empty line
        if not line:
            i += 1
            continue
            
        # Horizontal rule
        if line.strip() in ["---", "***", "___"]:
            # Subtle divider
            p = doc.add_paragraph()
            p.paragraph_format.space_before = Pt(4)
            p.paragraph_format.space_after = Pt(4)
            p_run = p.add_run("__________________________________________________________________")
            p_run.font.size = Pt(6)
            p_run.font.color.rgb = RGBColor(210, 215, 220)
            i += 1
            continue
            
        # Markdown Table Detection
        if line.startswith("|") and i + 1 < len(lines) and "|---" in lines[i+1]:
            table_lines = [line]
            i += 2 # skip header and separator
            while i < len(lines) and lines[i].strip().startswith("|"):
                table_lines.append(lines[i].strip())
                i += 1
                
            # Render Table
            headers = [c.strip() for c in table_lines[0].strip("|").split("|")]
            num_cols = len(headers)
            
            table = doc.add_table(rows=len(table_lines), cols=num_cols)
            table.alignment = WD_TABLE_ALIGNMENT.CENTER
            set_table_borders(table)
            
            # Header row
            hdr_cells = table.rows[0].cells
            for col_idx, h_text in enumerate(headers):
                hdr_cells[col_idx].text = h_text
                set_cell_background(hdr_cells[col_idx], COLOR_TH_BG)
                set_cell_margins(hdr_cells[col_idx], top=80, bottom=80, left=100, right=100)
                for r in hdr_cells[col_idx].paragraphs[0].runs:
                    r.font.bold = True
                    r.font.size = Pt(9.5)
                    r.font.color.rgb = COLOR_TH_TEXT
            
            # Data rows
            for row_idx, row_str in enumerate(table_lines[1:], start=1):
                cells_text = [c.strip() for c in row_str.strip("|").split("|")]
                row_cells = table.rows[row_idx].cells
                fill_color = "F9FBFC" if row_idx % 2 == 1 else "FFFFFF"
                for col_idx in range(min(num_cols, len(cells_text))):
                    row_cells[col_idx].text = cells_text[col_idx]
                    set_cell_background(row_cells[col_idx], fill_color)
                    set_cell_margins(row_cells[col_idx], top=60, bottom=60, left=100, right=100)
                    for r in row_cells[col_idx].paragraphs[0].runs:
                        r.font.size = Pt(9)
                        r.font.color.rgb = COLOR_TEXT_MAIN
            
            p_spacer = doc.add_paragraph()
            p_spacer.paragraph_format.space_after = Pt(4)
            continue
            
        # Headings
        if line.startswith("# "):
            add_styled_heading(doc, line[2:].strip(), 1)
            i += 1
            continue
        elif line.startswith("## "):
            sec_title = line[3:].strip()
            add_styled_heading(doc, sec_title, 2)
            
            # Contextual Image insertion for User Manual
            if is_user_manual:
                if "2. Acceso y Autenticación" in sec_title and not inserted_login_img:
                    add_image_with_caption(
                        doc, 
                        os.path.join(ARTIFACTS_DIR, "manual_login_mockup_1789603522797.jpg"),
                        "Pantalla de Inicio de Sesión, Registro y Modo Invitado en SOSteam OS"
                    )
                    inserted_login_img = True
                elif "3. Menú Principal" in sec_title and not inserted_menu_img:
                    add_image_with_caption(
                        doc, 
                        os.path.join(ARTIFACTS_DIR, "manual_menu_mockup_1789603538880.jpg"),
                        "Menú Principal con Navegación a Integrantes, Fundamentales y Proyecto SteamOS"
                    )
                    inserted_menu_img = True
                elif "4. Módulo de Integrantes" in sec_title and not inserted_integrantes_img:
                    add_image_with_caption(
                        doc, 
                        os.path.join(ARTIFACTS_DIR, "manual_integrantes_mockup_1789603554560.jpg"),
                        "Directorio de Integrantes con Barra Bicolor de Participación y Orden Alfabético"
                    )
                    inserted_integrantes_img = True
                elif "5. Módulo de Fundamentales" in sec_title and not inserted_fundamentales_img:
                    add_image_with_caption(
                        doc, 
                        os.path.join(ARTIFACTS_DIR, "manual_fundamentales_mockup_1789603747942.jpg"),
                        "Sección Dual con TabLayout: Actividades Fundamentales y Portadas Revisadas"
                    )
                    inserted_fundamentales_img = True
            i += 1
            continue
        elif line.startswith("### "):
            add_styled_heading(doc, line[4:].strip(), 3)
            i += 1
            continue
        elif line.startswith("#### "):
            add_styled_heading(doc, line[5:].strip(), 3)
            i += 1
            continue

        # Lists
        is_bullet = line.lstrip().startswith(("- ", "* "))
        is_numbered = bool(re.match(r"^\s*\d+\.\s+", line))
        
        if is_bullet or is_numbered:
            indent_level = (len(line) - len(line.lstrip())) // 2
            raw_text = re.sub(r"^\s*([*\-]|(\d+\.))\s+", "", line)
            
            p = doc.add_paragraph(style='List Bullet' if is_bullet else 'List Number')
            p.paragraph_format.left_indent = Inches(0.25 * (indent_level + 1))
            p.paragraph_format.space_before = Pt(1)
            p.paragraph_format.space_after = Pt(2)
            
            # Format inline bold/italic
            render_inline_formatting(p, raw_text)
            i += 1
            continue

        # Regular Paragraph
        p = doc.add_paragraph()
        p.paragraph_format.space_before = Pt(2)
        p.paragraph_format.space_after = Pt(4)
        p.paragraph_format.line_spacing = 1.15
        render_inline_formatting(p, line)
        i += 1
        
    doc.save(output_path)
    print(f"Document saved successfully: {output_path}")

def render_inline_formatting(paragraph, text):
    # Matches markdown tokens: `code`, **bold**, *italic*
    token_pattern = re.compile(r'(`[^`]+`|\*\*[^*]+\*\*|\*[^*]+\*)')
    parts = token_pattern.split(text)
    
    for part in parts:
        if not part:
            continue
        if part.startswith("`") and part.endswith("`"):
            run = paragraph.add_run(part[1:-1])
            run.font.name = "Consolas"
            run.font.size = Pt(9.5)
            run.font.color.rgb = RGBColor(214, 51, 132) # pinkish code inline
        elif part.startswith("**") and part.endswith("**"):
            run = paragraph.add_run(part[2:-2])
            run.bold = True
            run.font.size = Pt(10)
            run.font.color.rgb = COLOR_TEXT_MAIN
        elif part.startswith("*") and part.endswith("*"):
            run = paragraph.add_run(part[1:-1])
            run.italic = True
            run.font.size = Pt(10)
            run.font.color.rgb = COLOR_TEXT_MAIN
        else:
            run = paragraph.add_run(part)
            run.font.size = Pt(10)
            run.font.color.rgb = COLOR_TEXT_MAIN

def main():
    user_md = os.path.join(DOCS_DIR, "MANUAL_DE_USUARIO.md")
    tech_md = os.path.join(DOCS_DIR, "MANUAL_TECNICO.md")
    
    out_user_docx = os.path.join(DOCS_DIR, "Manual_de_Usuario_SOSteam_OS.docx")
    out_tech_docx = os.path.join(DOCS_DIR, "Manual_Tecnico_SOSteam_OS.docx")
    
    with open(user_md, "r", encoding="utf-8") as f:
        user_content = f.read()
    parse_markdown_to_docx(user_content, out_user_docx, is_user_manual=True)
    
    with open(tech_md, "r", encoding="utf-8") as f:
        tech_content = f.read()
    parse_markdown_to_docx(tech_content, out_tech_docx, is_user_manual=False)

if __name__ == "__main__":
    main()
