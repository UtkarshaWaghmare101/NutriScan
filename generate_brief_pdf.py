import os
from reportlab.lib.pagesizes import letter
from reportlab.lib import colors
from reportlab.platypus import SimpleDocTemplate, Paragraph, Spacer, HRFlowable, Table, TableStyle
from reportlab.lib.styles import getSampleStyleSheet, ParagraphStyle
from reportlab.lib.enums import TA_CENTER, TA_LEFT, TA_JUSTIFY

def generate_pdf():
    pdf_filename = "NutriScan_Project_Brief_and_Disclaimer.pdf"
    doc = SimpleDocTemplate(
        pdf_filename,
        pagesize=letter,
        rightMargin=45,
        leftMargin=45,
        topMargin=40,
        bottomMargin=40
    )

    story = []
    styles = getSampleStyleSheet()

    # Custom Color Palette
    PRIMARY = colors.HexColor("#0D9488")     # Teal accent
    PRIMARY_DARK = colors.HexColor("#0F172A")# Deep slate
    TEXT_MAIN = colors.HexColor("#1E293B")   # Slate 800
    TEXT_MUTED = colors.HexColor("#64748B")  # Slate 500
    BG_CARD = colors.HexColor("#F8FAFC")     # Slate 50
    BORDER_COLOR = colors.HexColor("#E2E8F0")

    # Typography Styles
    title_style = ParagraphStyle(
        'DocTitle',
        parent=styles['Heading1'],
        fontName='Helvetica-Bold',
        fontSize=24,
        leading=28,
        textColor=PRIMARY_DARK,
        alignment=TA_CENTER
    )

    badge_style = ParagraphStyle(
        'Badge',
        parent=styles['Normal'],
        fontName='Helvetica-Bold',
        fontSize=9,
        leading=12,
        textColor=PRIMARY,
        alignment=TA_CENTER
    )

    subtitle_style = ParagraphStyle(
        'Subtitle',
        parent=styles['Normal'],
        fontName='Helvetica',
        fontSize=11,
        leading=16,
        textColor=TEXT_MUTED,
        alignment=TA_CENTER
    )

    section_heading = ParagraphStyle(
        'SectionHeading',
        parent=styles['Heading2'],
        fontName='Helvetica-Bold',
        fontSize=13,
        leading=17,
        textColor=PRIMARY_DARK,
        spaceAfter=6
    )

    body_style = ParagraphStyle(
        'BodyDark',
        parent=styles['Normal'],
        fontName='Helvetica',
        fontSize=9.5,
        leading=14.5,
        textColor=TEXT_MAIN,
        alignment=TA_LEFT
    )

    footer_style = ParagraphStyle(
        'FooterText',
        parent=styles['Normal'],
        fontName='Helvetica-Bold',
        fontSize=10,
        leading=14,
        textColor=PRIMARY_DARK,
        alignment=TA_CENTER
    )

    footer_sub = ParagraphStyle(
        'FooterSub',
        parent=styles['Normal'],
        fontName='Helvetica',
        fontSize=8.5,
        leading=12,
        textColor=TEXT_MUTED,
        alignment=TA_CENTER
    )

    # 1. Header & Badge
    story.append(Paragraph("NUTRISCAN", title_style))
    story.append(Spacer(1, 4))
    story.append(Paragraph("INITIAL PRODUCTION RELEASE &bull; EDUCATIONAL &amp; HEALTH AWARENESS", badge_style))
    story.append(Spacer(1, 8))
    story.append(Paragraph(
        "<i>Empowering everyday consumer awareness through privacy-first food intelligence.</i>",
        subtitle_style
    ))
    story.append(Spacer(1, 14))
    story.append(HRFlowable(width="100%", thickness=1, color=PRIMARY, spaceAfter=14))

    # 2. Key Notice / Disclaimer Box
    disclaimer_text = (
        "<b>Important Notice:</b> NutriScan does <b>not</b> claim 100% real-time or definitive medical accuracy. "
        "This application is engineered solely for <b>educational exploration, dietary curiosity, and public health awareness</b>. "
        "All scanning engines reference public food databases and open APIs. Always inspect actual physical product labels "
        "and consult healthcare professionals for dietary decisions."
    )
    disc_p = Paragraph(disclaimer_text, body_style)
    box_table = Table([[disc_p]], colWidths=[520])
    box_table.setStyle(TableStyle([
        ('BACKGROUND', (0, 0), (-1, -1), colors.HexColor("#F0FDFA")),
        ('BORDER', (0, 0), (-1, -1), 1, colors.HexColor("#99F6E4")),
        ('LEFTPADDING', (0, 0), (-1, -1), 14),
        ('RIGHTPADDING', (0, 0), (-1, -1), 14),
        ('TOPPADDING', (0, 0), (-1, -1), 10),
        ('BOTTOMPADDING', (0, 0), (-1, -1), 10),
    ]))
    story.append(box_table)
    story.append(Spacer(1, 14))

    # 3. Technology Stack & Engines
    story.append(Paragraph("Architecture &amp; Intelligence Stack", section_heading))
    tech_data = [
        [Paragraph("<b>Engine Component</b>", body_style), Paragraph("<b>Technology / Source</b>", body_style), Paragraph("<b>Functionality</b>", body_style)],
        [Paragraph("Barcode Decoding", body_style), Paragraph("ZXing &amp; Google ML Kit", body_style), Paragraph("High-speed EAN-13 / UPC detection and catalog mapping", body_style)],
        [Paragraph("Text Recognition (OCR)", body_style), Paragraph("Google ML Kit Vision Engine", body_style), Paragraph("On-device extraction of nutritional tables and ingredients", body_style)],
        [Paragraph("Nutritional Intelligence", body_style), Paragraph("Cloudflare D1 &amp; Open Food Facts", body_style), Paragraph("Dynamic macro validation and fallback catalog resolution", body_style)],
        [Paragraph("AI Diagnostics", body_style), Paragraph("Edge Heuristics &amp; Pollinations AI", body_style), Paragraph("Health score modeling, risk alerts, and dietary warnings", body_style)]
    ]
    t = Table(tech_data, colWidths=[130, 150, 240])
    t.setStyle(TableStyle([
        ('BACKGROUND', (0, 0), (-1, 0), colors.HexColor("#E2E8F0")),
        ('TEXTCOLOR', (0, 0), (-1, 0), PRIMARY_DARK),
        ('BOTTOMPADDING', (0, 0), (-1, -1), 5),
        ('TOPPADDING', (0, 0), (-1, -1), 5),
        ('LEFTPADDING', (0, 0), (-1, -1), 8),
        ('RIGHTPADDING', (0, 0), (-1, -1), 8),
        ('GRID', (0, 0), (-1, -1), 0.5, BORDER_COLOR),
        ('ROWBACKGROUNDS', (0, 1), (-1, -1), [colors.white, BG_CARD])
    ]))
    story.append(t)
    story.append(Spacer(1, 14))

    # 4. Privacy & Continuous Evolution
    story.append(Paragraph("Privacy-First Commitment &amp; Future Roadmap", section_heading))
    p1 = (
        "<b>Privacy by Design:</b> Your health, camera scans, and nutritional inquiries belong strictly to you. "
        "The app processes scanner data with maximum on-device isolation, using public database queries only for lookup, "
        "without saving user trackers or intrusive analytics."
    )
    story.append(Paragraph(p1, body_style))
    story.append(Spacer(1, 6))

    p2 = (
        "<b>Continuous Improvement:</b> This marks our <b>first production release (v1.0)</b>. As an early milestone, "
        "we actively recognize that edge cases, barcode catalog gaps, and OCR variance exist. Our team is actively committed "
        "to pushing regular OTA updates, refining AI heuristics, resolving parser bugs, and ensuring an increasingly transparent and accurate experience."
    )
    story.append(Paragraph(p2, body_style))
    story.append(Spacer(1, 16))

    # 5. Footer / Credits
    story.append(HRFlowable(width="100%", thickness=0.8, color=BORDER_COLOR, spaceAfter=12))
    story.append(Paragraph("Crafted with Passion by Utkarsha and Team", footer_style))
    story.append(Spacer(1, 4))
    story.append(Paragraph("NutriScan v1.0 &bull; First Production Build &bull; Educational Health Initiative &bull; 2026", footer_sub))

    doc.build(story)
    print(f"PDF Generated Successfully: {pdf_filename}")

if __name__ == "__main__":
    generate_pdf()
