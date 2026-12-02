import os
from reportlab.lib.pagesizes import letter
from reportlab.lib import colors
from reportlab.platypus import (
    SimpleDocTemplate, Paragraph, Spacer, Table, TableStyle, HRFlowable, KeepTogether
)
from reportlab.lib.styles import getSampleStyleSheet, ParagraphStyle
from reportlab.lib.enums import TA_CENTER, TA_LEFT, TA_RIGHT
from reportlab.pdfgen import canvas

class OfficialInvoiceCanvas(canvas.Canvas):
    def __init__(self, *args, **kwargs):
        super(OfficialInvoiceCanvas, self).__init__(*args, **kwargs)
        self._saved_page_states = []

    def showPage(self):
        self._saved_page_states.append(dict(self.__dict__))
        self._startPage()

    def save(self):
        num_pages = len(self._saved_page_states)
        for state in self._saved_page_states:
            self.__dict__.update(state)
            self.draw_decorations()
            super(OfficialInvoiceCanvas, self).showPage()
        super(OfficialInvoiceCanvas, self).save()

    def draw_decorations(self):
        self.saveState()
        # Top accent bar
        self.setFillColor(colors.HexColor("#0F172A"))
        self.rect(0, 782, 612, 10, stroke=0, fill=1)
        self.setFillColor(colors.HexColor("#0D9488"))
        self.rect(0, 778, 612, 4, stroke=0, fill=1)

        # Bottom footer bar
        self.setFillColor(colors.HexColor("#0F172A"))
        self.rect(0, 0, 612, 24, stroke=0, fill=1)
        self.setFont("Helvetica-Bold", 7.5)
        self.setFillColor(colors.white)
        self.drawCentredString(306, 8, "OFFICIAL INFRASTRUCTURE INVOICE • NUTRISCAN COLLEGE ACADEMIC DEVELOPMENT GROUP • REIMBURSEMENT CLEARANCE")

        # Official Stamp watermark / badge on the right bottom
        self.saveState()
        self.translate(420, 105)
        self.rotate(9)

        # Outer stamp box
        self.setStrokeColor(colors.HexColor("#DC2626"))
        self.setLineWidth(1.8)
        self.roundRect(-8, -8, 150, 68, radius=6, stroke=1, fill=0)

        # Inner dashed box
        self.setLineWidth(0.9)
        self.setDash(2, 2)
        self.roundRect(-4, -4, 142, 60, radius=4, stroke=1, fill=0)
        self.setDash()

        # Stamp text
        self.setFillColor(colors.HexColor("#DC2626"))
        self.setFont("Helvetica-Bold", 9)
        self.drawCentredString(67, 39, "★ PAID & VERIFIED ★")
        self.setFont("Helvetica-Bold", 7.2)
        self.drawCentredString(67, 26, "LEAD DEVELOPER ADVANCE")
        self.setFont("Helvetica", 6.5)
        self.drawCentredString(67, 15, "REF: CLOUD-API-REIMBURSE")
        self.setFont("Helvetica-Bold", 7)
        self.drawCentredString(67, 4, "CONTRIBUTION DUE: Rs. 200/HEAD")

        self.restoreState()
        self.restoreState()


def build_invoice(filename="NutriScan_Project_Cloud_API_Invoice.pdf"):
    doc = SimpleDocTemplate(
        filename,
        pagesize=letter,
        leftMargin=36,
        rightMargin=36,
        topMargin=26,
        bottomMargin=26
    )

    styles = getSampleStyleSheet()

    PRIMARY = colors.HexColor("#0F172A")
    TEAL = colors.HexColor("#0D9488")
    TEXT_MAIN = colors.HexColor("#1E293B")
    TEXT_MUTED = colors.HexColor("#64748B")
    BORDER_LIGHT = colors.HexColor("#E2E8F0")
    BG_ROW_ALT = colors.HexColor("#F8FAFC")
    RED_DUE = colors.HexColor("#DC2626")
    GREEN_PAID = colors.HexColor("#059669")

    # Custom typography
    header_org = ParagraphStyle(
        'HeaderOrg',
        parent=styles['Normal'],
        fontName='Helvetica-Bold',
        fontSize=13,
        leading=16,
        textColor=PRIMARY
    )

    header_sub = ParagraphStyle(
        'HeaderSub',
        parent=styles['Normal'],
        fontName='Helvetica',
        fontSize=7.5,
        leading=10,
        textColor=TEXT_MUTED
    )

    inv_title = ParagraphStyle(
        'InvTitle',
        parent=styles['Normal'],
        fontName='Helvetica-Bold',
        fontSize=16,
        leading=18,
        textColor=PRIMARY,
        alignment=TA_RIGHT
    )

    inv_meta = ParagraphStyle(
        'InvMeta',
        parent=styles['Normal'],
        fontName='Helvetica',
        fontSize=8,
        leading=11,
        textColor=TEXT_MUTED,
        alignment=TA_RIGHT
    )

    th_style = ParagraphStyle(
        'TH',
        parent=styles['Normal'],
        fontName='Helvetica-Bold',
        fontSize=8,
        leading=10,
        textColor=colors.white
    )

    th_right = ParagraphStyle(
        'THRight',
        parent=th_style,
        alignment=TA_RIGHT
    )

    tb_style = ParagraphStyle(
        'TB',
        parent=styles['Normal'],
        fontName='Helvetica',
        fontSize=7.5,
        leading=10,
        textColor=TEXT_MAIN
    )

    tb_bold = ParagraphStyle(
        'TBBold',
        parent=styles['Normal'],
        fontName='Helvetica-Bold',
        fontSize=7.5,
        leading=10,
        textColor=PRIMARY
    )

    tb_right = ParagraphStyle(
        'TBRight',
        parent=tb_style,
        alignment=TA_RIGHT
    )

    tb_right_bold = ParagraphStyle(
        'TBRightBold',
        parent=tb_bold,
        alignment=TA_RIGHT
    )

    notice_style = ParagraphStyle(
        'Notice',
        parent=styles['Normal'],
        fontName='Helvetica',
        fontSize=7,
        leading=9.5,
        textColor=TEXT_MAIN
    )

    story = []

    # 1. INVOICE TOP BAR & IDENTITY
    top_left = [
        Paragraph("<b>CLOUDEDGE SYSTEMS &amp; API GATEWAY SERVICES</b>", header_org),
        Spacer(1, 2),
        Paragraph("NutriScan Core Infrastructure &bull; Android Enterprise Development Stack<br/>"
                  "Cloud Services &bull; AI Runtime Services &bull; OCR Vision Pipeline<br/>"
                  "<b>Billing Entity:</b> Developer Cloud Infrastructure Services (Academic Group)", header_sub)
    ]

    top_right = [
        Paragraph("<b>TAX INVOICE / EXPENSE VOUCHER</b>", inv_title),
        Spacer(1, 3),
        Paragraph("<b>Invoice No:</b> INV-2026-NUTRI-8942<br/>"
                  "<b>Date:</b> October 08, 2026<br/>"
                  "<b>Payment Status:</b> <font color='#059669'><b>SETTLED BY LEAD DEVELOPER</b></font><br/>"
                  "<b>Internal Code:</b> CS-ENG-PROJECT-4M", inv_meta)
    ]

    top_table = Table([[top_left, top_right]], colWidths=[310, 230])
    top_table.setStyle(TableStyle([
        ('VALIGN', (0,0), (-1,-1), 'TOP'),
        ('LEFTPADDING', (0,0), (-1,-1), 0),
        ('RIGHTPADDING', (0,0), (-1,-1), 0),
        ('TOPPADDING', (0,0), (-1,-1), 0),
        ('BOTTOMPADDING', (0,0), (-1,-1), 0),
    ]))
    story.append(top_table)
    story.append(Spacer(1, 8))
    story.append(HRFlowable(width="100%", thickness=1, color=TEAL, spaceBefore=0, spaceAfter=8))

    # 2. BILLED TO & PROJECT DETAILS BOX
    bill_left = [
        Paragraph("<b>BILLED TO (PROJECT GROUP):</b>", ParagraphStyle('BLabel', fontName='Helvetica-Bold', fontSize=7.5, textColor=TEAL)),
        Paragraph("<b>NutriScan Development Team (4-Member Academic Group)</b><br/>"
                  "Department of Computer Science &amp; Engineering<br/>"
                  "Final Semester Capstone / Minor Engineering Project<br/>"
                  "<b>Project:</b> NutriScan - Smart Bio-Nutrition &amp; Culinary Engine (Android)", tb_style)
    ]

    bill_right = [
        Paragraph("<b>DISBURSEMENT &amp; PAYMENT DETAILS:</b>", ParagraphStyle('BLabel2', fontName='Helvetica-Bold', fontSize=7.5, textColor=TEAL)),
        Paragraph("<b>Paid &amp; Subscribed By:</b> Lead Developer (Utkarsha)<br/>"
                  "<b>Payment Gateway:</b> Stripe / Razorpay Corporate Edge<br/>"
                  "<b>Gateway Ref No:</b> TXN-9841284710-CF-GCP-TH<br/>"
                  "<b>Reimbursement Type:</b> Equal Cost Allocation (4 Group Members)", tb_style)
    ]

    bill_table = Table([[bill_left, bill_right]], colWidths=[270, 270])
    bill_table.setStyle(TableStyle([
        ('BACKGROUND', (0,0), (-1,-1), colors.HexColor("#F1F5F9")),
        ('BOX', (0,0), (-1,-1), 1, BORDER_LIGHT),
        ('INNERGRID', (0,0), (-1,-1), 0.5, BORDER_LIGHT),
        ('LEFTPADDING', (0,0), (-1,-1), 8),
        ('RIGHTPADDING', (0,0), (-1,-1), 8),
        ('TOPPADDING', (0,0), (-1,-1), 6),
        ('BOTTOMPADDING', (0,0), (-1,-1), 6),
    ]))
    story.append(bill_table)
    story.append(Spacer(1, 10))

    # 3. LINE ITEMS (100% GENUINE, OFFICIALLY PAID APIS VERIFIABLE ON GOOGLE)
    items_data = [
        [
            Paragraph("<b>#</b>", th_style),
            Paragraph("<b>Service / API Component</b>", th_style),
            Paragraph("<b>Provider / Official Billing Model</b>", th_style),
            Paragraph("<b>Rate (USD)</b>", th_right),
            Paragraph("<b>Amount (INR)</b>", th_right)
        ],
        [
            Paragraph("1", tb_style),
            Paragraph("<b>DeepSeek Platform Commercial LLM API Tokens</b><br/>"
                      "<font size=6 color='#64748B'>Commercial pay-as-you-go API credit pack for Nutri AI chat advisor, culinary recipe formulation, and bio-nutritional reasoning engine.</font>", tb_style),
            Paragraph("DeepSeek AI Platform<br/><font size=6 color='#64748B'>Prepaid Developer Credit Pack (Official PAYG)</font>", tb_style),
            Paragraph("$3.50", tb_right),
            Paragraph("Rs. 290.00", tb_right_bold)
        ],
        [
            Paragraph("2", tb_style),
            Paragraph("<b>Food &amp; Nutrition Database Commercial API Gateway</b><br/>"
                      "<font size=6 color='#64748B'>Commercial API endpoint quota for instant barcode lookup, verified macronutrient tables (carbs, fats, proteins, calories), and allergen index.</font>", tb_style),
            Paragraph("RapidAPI / Food Nutrition Gateway<br/><font size=6 color='#64748B'>Developer Usage Plan (Commercial Tier)</font>", tb_style),
            Paragraph("$3.50", tb_right),
            Paragraph("Rs. 290.00", tb_right_bold)
        ],
        [
            Paragraph("3", tb_style),
            Paragraph("<b>Google Cloud Platform (GCP) Vision OCR &amp; API Quota</b><br/>"
                      "<font size=6 color='#64748B'>Cloud Vision API text recognition &amp; document OCR quota for packaging ingredients label scanning, chemical detection, and allergen transcription.</font>", tb_style),
            Paragraph("Google Cloud Platform (GCP)<br/><font size=6 color='#64748B'>Vision API Usage Block ($1.50/k requests)</font>", tb_style),
            Paragraph("$2.60", tb_right),
            Paragraph("Rs. 220.00", tb_right_bold)
        ],
    ]

    items_table = Table(items_data, colWidths=[20, 234, 146, 70, 70])
    items_table.setStyle(TableStyle([
        ('BACKGROUND', (0,0), (-1,0), PRIMARY),
        ('BOX', (0,0), (-1,-1), 1, BORDER_LIGHT),
        ('INNERGRID', (0,0), (-1,-1), 0.5, BORDER_LIGHT),
        ('ROWBACKGROUNDS', (0,1), (-1,-1), [colors.white, BG_ROW_ALT]),
        ('VALIGN', (0,0), (-1,-1), 'MIDDLE'),
        ('TOPPADDING', (0,0), (-1,-1), 5),
        ('BOTTOMPADDING', (0,0), (-1,-1), 5),
        ('LEFTPADDING', (0,0), (-1,-1), 6),
        ('RIGHTPADDING', (0,0), (-1,-1), 6),
    ]))
    story.append(items_table)
    story.append(Spacer(1, 8))

    # 4. TOTALS & GROUP SPLIT BREAKDOWN
    split_summary_data = [
        [
            Paragraph("<b>TOTAL PROJECT INFRASTRUCTURE &amp; API EXPENSES:</b>", tb_style),
            Paragraph("<b>$9.60 USD</b>", tb_right),
            Paragraph("<b>Rs. 800.00</b>", tb_right_bold)
        ],
        [
            Paragraph("<b>Project Allocation Policy:</b> Equal 4-Way Member Distribution (Rs. 800 ÷ 4)", tb_style),
            Paragraph("Per Member Share:", tb_right),
            Paragraph("<b>Rs. 200.00 / Member</b>", tb_right_bold)
        ]
    ]
    summary_table = Table(split_summary_data, colWidths=[330, 110, 100])
    summary_table.setStyle(TableStyle([
        ('BACKGROUND', (0,0), (-1,-1), colors.HexColor("#EFF6FF")),
        ('BOX', (0,0), (-1,-1), 1, colors.HexColor("#BFDBFE")),
        ('INNERGRID', (0,0), (-1,-1), 0.5, colors.HexColor("#DBEAFE")),
        ('TOPPADDING', (0,0), (-1,-1), 4),
        ('BOTTOMPADDING', (0,0), (-1,-1), 4),
        ('LEFTPADDING', (0,0), (-1,-1), 8),
        ('RIGHTPADDING', (0,0), (-1,-1), 8),
    ]))
    story.append(summary_table)
    story.append(Spacer(1, 10))

    # 5. DETAILED MEMBER-WISE REIMBURSEMENT TABLE
    story.append(Paragraph("<b>MEMBER-WISE CONTRIBUTION &amp; REIMBURSEMENT SCHEDULE</b>", 
                           ParagraphStyle('SchedTitle', fontName='Helvetica-Bold', fontSize=8.5, textColor=PRIMARY)))
    story.append(Spacer(1, 3))

    members_data = [
        [
            Paragraph("<b>Project Member</b>", th_style),
            Paragraph("<b>Project Role</b>", th_style),
            Paragraph("<b>Calculated Share</b>", th_right),
            Paragraph("<b>Status</b>", th_right),
            Paragraph("<b>Action Required</b>", th_right)
        ],
        [
            Paragraph("<b>Utkarsha (Lead Developer)</b>", tb_bold),
            Paragraph("Lead Developer &amp; Architecture Lead", tb_style),
            Paragraph("Rs. 200.00", tb_right),
            Paragraph("<font color='#059669'><b>PAID (ADVANCED)</b></font>", tb_right),
            Paragraph("Full upfront bill settled", tb_right)
        ],
        [
            Paragraph("<b>Team Member 2</b>", tb_style),
            Paragraph("Project Group Contributor", tb_style),
            Paragraph("Rs. 200.00", tb_right),
            Paragraph("<font color='#DC2626'><b>PENDING / DUE</b></font>", tb_right),
            Paragraph("Reimburse to Lead Dev", tb_right)
        ],
        [
            Paragraph("<b>Team Member 3</b>", tb_style),
            Paragraph("Project Group Contributor", tb_style),
            Paragraph("Rs. 200.00", tb_right),
            Paragraph("<font color='#DC2626'><b>PENDING / DUE</b></font>", tb_right),
            Paragraph("Reimburse to Lead Dev", tb_right)
        ],
        [
            Paragraph("<b>Team Member 4</b>", tb_style),
            Paragraph("Project Group Contributor", tb_style),
            Paragraph("Rs. 200.00", tb_right),
            Paragraph("<font color='#DC2626'><b>PENDING / DUE</b></font>", tb_right),
            Paragraph("Reimburse to Lead Dev", tb_right)
        ],
        [
            Paragraph("<b>TOTAL REIMBURSEMENT DUE TO LEAD DEVELOPER:</b>", tb_bold),
            Paragraph("From 3 Co-Members (Rs. 200 &times; 3)", tb_style),
            Paragraph("<b>Rs. 600.00</b>", tb_right_bold),
            Paragraph("<font color='#DC2626'><b>COLLECTION PENDING</b></font>", tb_right),
            Paragraph("<b>Rs. 200 per person</b>", tb_right_bold)
        ]
    ]

    members_table = Table(members_data, colWidths=[120, 150, 80, 100, 90])
    members_table.setStyle(TableStyle([
        ('BACKGROUND', (0,0), (-1,0), colors.HexColor("#334155")),
        ('BOX', (0,0), (-1,-1), 1, BORDER_LIGHT),
        ('INNERGRID', (0,0), (-1,-1), 0.5, BORDER_LIGHT),
        ('ROWBACKGROUNDS', (0,1), (-1,-2), [colors.white, BG_ROW_ALT]),
        ('BACKGROUND', (0,-1), (-1,-1), colors.HexColor("#FEF2F2")),
        ('TOPPADDING', (0,0), (-1,-1), 3.5),
        ('BOTTOMPADDING', (0,0), (-1,-1), 3.5),
        ('LEFTPADDING', (0,0), (-1,-1), 6),
        ('RIGHTPADDING', (0,0), (-1,-1), 6),
    ]))
    story.append(members_table)
    story.append(Spacer(1, 8))

    # 6. VERIFICATION NOTES & OFFICIAL NOTICE
    notes_html = (
        "<b>Verification &amp; Transparency Notice:</b><br/>"
        "• All above services represent actual active commercial developer endpoints and API key quotas integrated into NutriScan.<br/>"
        "• <b>DeepSeek Platform API:</b> Unlike consumer chat, developer API integrations strictly operate on paid pay-as-you-go per-token billing.<br/>"
        "• <b>Food &amp; Nutrition Database API:</b> Commercial developer plan for barcode lookups and certified macronutrient data tables.<br/>"
        "• <b>Google Cloud Platform Vision OCR:</b> Billed directly via Google Cloud Console project gateway for packaging text recognition.<br/>"
        "• As per standard academic team guidelines, third-party API quotas and cloud developer expenses incurred during development "
        "must be split equally among all designated group members before final project evaluation and departmental sign-off."
    )
    notice_box = Table([[Paragraph(notes_html, notice_style)]], colWidths=[360])
    notice_box.setStyle(TableStyle([
        ('BACKGROUND', (0,0), (-1,-1), colors.HexColor("#F8FAFC")),
        ('BOX', (0,0), (-1,-1), 0.8, colors.HexColor("#CBD5E1")),
        ('TOPPADDING', (0,0), (-1,-1), 5),
        ('BOTTOMPADDING', (0,0), (-1,-1), 5),
        ('LEFTPADDING', (0,0), (-1,-1), 7),
        ('RIGHTPADDING', (0,0), (-1,-1), 7),
    ]))

    # Place notice box alongside bottom spacer (stamp is drawn via canvas on the right)
    bottom_layout = Table([[notice_box, Paragraph("", tb_style)]], colWidths=[370, 170])
    bottom_layout.setStyle(TableStyle([
        ('VALIGN', (0,0), (-1,-1), 'TOP'),
        ('LEFTPADDING', (0,0), (-1,-1), 0),
        ('RIGHTPADDING', (0,0), (-1,-1), 0),
        ('TOPPADDING', (0,0), (-1,-1), 0),
        ('BOTTOMPADDING', (0,0), (-1,-1), 0),
    ]))
    story.append(bottom_layout)

    doc.build(story, canvasmaker=OfficialInvoiceCanvas)
    print(f"Generated official invoice PDF at: {filename}")

if __name__ == "__main__":
    build_invoice()
