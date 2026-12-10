import os
import pptx
from pptx.util import Inches, Pt
from pptx.dml.color import RGBColor
from pptx.enum.text import PP_ALIGN, MSO_ANCHOR
from pptx.enum.shapes import MSO_SHAPE

def create_deck():
    prs = pptx.Presentation()
    # 16:9 Widescreen
    prs.slide_width = Inches(13.333)
    prs.slide_height = Inches(7.5)

    # Clean Color Palette
    NAVY_DARK = RGBColor(11, 37, 69)     # #0B2545
    NAVY_MID = RGBColor(19, 64, 116)     # #134074
    BLUE_ACCENT = RGBColor(2, 132, 199)  # #0284C7
    LIGHT_BLUE = RGBColor(224, 242, 254) # #E0F2FE
    ICE_BLUE = RGBColor(240, 248, 255)   # #F0F8FF
    SLATE_BG = RGBColor(248, 250, 252)   # #F8FAFC
    WHITE = RGBColor(255, 255, 255)
    TEXT_DARK = RGBColor(30, 41, 59)     # #1E293B
    TEXT_MUTED = RGBColor(100, 116, 139) # #64748B
    BORDER_COLOR = RGBColor(219, 234, 254) # #DBEAFE
    CODE_BG = RGBColor(241, 245, 249)    # #F1F5F9
    GREEN_ACCENT = RGBColor(16, 149, 106)
    AMBER_ACCENT = RGBColor(217, 119, 6)
    CYAN_LIGHT = RGBColor(56, 189, 248)

    FONT_MAIN = "Segoe UI"
    FONT_CODE = "Consolas"

    blank_layout = prs.slide_layouts[6]

    def set_background(slide, color=SLATE_BG):
        bg = slide.shapes.add_shape(MSO_SHAPE.RECTANGLE, 0, 0, prs.slide_width, prs.slide_height)
        bg.fill.solid()
        bg.fill.fore_color.rgb = color
        bg.line.fill.background()
        return bg

    def add_header(slide, title_text, category_text, slide_num_str):
        # Header banner card
        banner = slide.shapes.add_shape(MSO_SHAPE.RECTANGLE, 0, 0, prs.slide_width, Inches(1.1))
        banner.fill.solid()
        banner.fill.fore_color.rgb = WHITE
        banner.line.color.rgb = BORDER_COLOR
        banner.line.width = Pt(1)

        # Category Badge
        badge = slide.shapes.add_shape(MSO_SHAPE.ROUNDED_RECTANGLE, Inches(0.8), Inches(0.2), Inches(2.2), Inches(0.3))
        badge.fill.solid()
        badge.fill.fore_color.rgb = LIGHT_BLUE
        badge.line.fill.background()
        tf_b = badge.text_frame
        tf_b.word_wrap = True
        tf_b.margin_left = tf_b.margin_top = tf_b.margin_right = tf_b.margin_bottom = 0
        p_b = tf_b.paragraphs[0]
        p_b.text = category_text.upper()
        p_b.font.name = FONT_MAIN
        p_b.font.size = Pt(9.5)
        p_b.font.bold = True
        p_b.font.color.rgb = BLUE_ACCENT
        p_b.alignment = PP_ALIGN.CENTER

        # Title
        tb_t = slide.shapes.add_textbox(Inches(0.8), Inches(0.52), Inches(9.5), Inches(0.48))
        tf_t = tb_t.text_frame
        tf_t.word_wrap = True
        tf_t.margin_left = tf_t.margin_top = tf_t.margin_right = tf_t.margin_bottom = 0
        p_t = tf_t.paragraphs[0]
        p_t.text = title_text
        p_t.font.name = FONT_MAIN
        p_t.font.size = Pt(21)
        p_t.font.bold = True
        p_t.font.color.rgb = NAVY_DARK

        # Slide Number Pill
        pill = slide.shapes.add_shape(MSO_SHAPE.ROUNDED_RECTANGLE, Inches(11.4), Inches(0.35), Inches(1.1), Inches(0.4))
        pill.fill.solid()
        pill.fill.fore_color.rgb = ICE_BLUE
        pill.line.color.rgb = BORDER_COLOR
        pill.line.width = Pt(1)
        tf_p = pill.text_frame
        tf_p.word_wrap = True
        tf_p.margin_left = tf_p.margin_top = tf_p.margin_right = tf_p.margin_bottom = 0
        p_p = tf_p.paragraphs[0]
        p_p.text = slide_num_str
        p_p.font.name = FONT_MAIN
        p_p.font.size = Pt(11)
        p_p.font.bold = True
        p_p.font.color.rgb = NAVY_MID
        p_p.alignment = PP_ALIGN.CENTER

    def add_card(slide, left, top, width, height, bg_color=WHITE, border_color=BORDER_COLOR):
        card = slide.shapes.add_shape(MSO_SHAPE.ROUNDED_RECTANGLE, left, top, width, height)
        card.fill.solid()
        card.fill.fore_color.rgb = bg_color
        if border_color:
            card.line.color.rgb = border_color
            card.line.width = Pt(1)
        else:
            card.line.fill.background()
        return card

    # =========================================================================
    # SLIDE 1 — TITLE
    # =========================================================================
    s1 = prs.slides.add_slide(blank_layout)
    set_background(s1, SLATE_BG)

    # Left Container Card
    c1_left = add_card(s1, Inches(0.8), Inches(0.9), Inches(7.2), Inches(5.7), WHITE, BORDER_COLOR)
    tb1 = s1.shapes.add_textbox(Inches(1.2), Inches(1.3), Inches(6.4), Inches(4.9))
    tf1 = tb1.text_frame
    tf1.word_wrap = True

    p = tf1.paragraphs[0]
    p.text = "MCA PRACTICAL PROJECT PRESENTATION"
    p.font.name = FONT_MAIN
    p.font.size = Pt(11)
    p.font.bold = True
    p.font.color.rgb = BLUE_ACCENT
    p.space_after = Pt(10)

    p = tf1.add_paragraph()
    p.text = "SHIPPORT"
    p.font.name = FONT_MAIN
    p.font.size = Pt(38)
    p.font.bold = True
    p.font.color.rgb = NAVY_DARK
    p.space_after = Pt(4)

    p = tf1.add_paragraph()
    p.text = "Ship & Port Management System"
    p.font.name = FONT_MAIN
    p.font.size = Pt(20)
    p.font.bold = True
    p.font.color.rgb = BLUE_ACCENT
    p.space_after = Pt(16)

    p = tf1.add_paragraph()
    p.text = "A complete web-based platform designed to manage vessels, port docks, berth allocations, and maritime voyage schedules across all four phases of Java practical implementation."
    p.font.name = FONT_MAIN
    p.font.size = Pt(12)
    p.font.color.rgb = TEXT_MUTED
    p.space_after = Pt(22)

    # Info subcard inside
    c_info = add_card(s1, Inches(1.2), Inches(4.3), Inches(6.4), Inches(1.9), ICE_BLUE, BORDER_COLOR)
    tb_info = s1.shapes.add_textbox(Inches(1.4), Inches(4.45), Inches(6.0), Inches(1.6))
    tf_info = tb_info.text_frame
    tf_info.word_wrap = True

    p = tf_info.paragraphs[0]
    p.text = "STUDENT CREDENTIALS"
    p.font.name = FONT_MAIN
    p.font.size = Pt(9.5)
    p.font.bold = True
    p.font.color.rgb = BLUE_ACCENT
    p.space_after = Pt(6)

    def add_meta_line(tf, label, value):
        p = tf.add_paragraph()
        run1 = p.add_run()
        run1.text = f"{label}: "
        run1.font.name = FONT_MAIN
        run1.font.size = Pt(11.5)
        run1.font.bold = True
        run1.font.color.rgb = NAVY_DARK
        run2 = p.add_run()
        run2.text = value
        run2.font.name = FONT_MAIN
        run2.font.size = Pt(11.5)
        run2.font.color.rgb = TEXT_DARK
        p.space_after = Pt(3)

    add_meta_line(tf_info, "Presented by", "Josanto Shibu")
    add_meta_line(tf_info, "Roll Number", "26MCAA28")
    add_meta_line(tf_info, "Course & Subject", "MCA — Java and Web Programming Practical")

    # Right Container: Vector Ship & Port Maritime Illustration
    c1_right = add_card(s1, Inches(8.3), Inches(0.9), Inches(4.2), Inches(5.7), NAVY_DARK, None)

    # Draw native vector maritime illustration inside right container
    # Sky / upper backdrop inside card
    sky = s1.shapes.add_shape(MSO_SHAPE.RECTANGLE, Inches(8.3), Inches(0.9), Inches(4.2), Inches(3.6))
    sky.fill.solid()
    sky.fill.fore_color.rgb = NAVY_MID
    sky.line.fill.background()

    # Port Lighthouse / Crane tower
    crane_base = s1.shapes.add_shape(MSO_SHAPE.RECTANGLE, Inches(8.6), Inches(2.2), Inches(0.2), Inches(1.8))
    crane_base.fill.solid()
    crane_base.fill.fore_color.rgb = CYAN_LIGHT
    crane_base.line.fill.background()

    crane_arm = s1.shapes.add_shape(MSO_SHAPE.RECTANGLE, Inches(8.5), Inches(2.2), Inches(1.4), Inches(0.12))
    crane_arm.fill.solid()
    crane_arm.fill.fore_color.rgb = CYAN_LIGHT
    crane_arm.line.fill.background()

    # Ship Superstructure / Bridge (White & Cyan)
    bridge_base = s1.shapes.add_shape(MSO_SHAPE.RECTANGLE, Inches(9.8), Inches(2.6), Inches(1.3), Inches(0.9))
    bridge_base.fill.solid()
    bridge_base.fill.fore_color.rgb = WHITE
    bridge_base.line.fill.background()

    # Windows on bridge
    win = s1.shapes.add_shape(MSO_SHAPE.RECTANGLE, Inches(9.9), Inches(2.75), Inches(1.1), Inches(0.2))
    win.fill.solid()
    win.fill.fore_color.rgb = BLUE_ACCENT
    win.line.fill.background()

    # Funnel / Chimney
    funnel = s1.shapes.add_shape(MSO_SHAPE.RECTANGLE, Inches(10.7), Inches(2.1), Inches(0.3), Inches(0.5))
    funnel.fill.solid()
    funnel.fill.fore_color.rgb = AMBER_ACCENT
    funnel.line.fill.background()

    # Cargo Containers stacked on deck
    c_box1 = s1.shapes.add_shape(MSO_SHAPE.RECTANGLE, Inches(11.2), Inches(2.9), Inches(0.9), Inches(0.6))
    c_box1.fill.solid()
    c_box1.fill.fore_color.rgb = BLUE_ACCENT
    c_box1.line.color.rgb = WHITE
    c_box1.line.width = Pt(1)

    c_box2 = s1.shapes.add_shape(MSO_SHAPE.RECTANGLE, Inches(9.0), Inches(3.0), Inches(0.7), Inches(0.5))
    c_box2.fill.solid()
    c_box2.fill.fore_color.rgb = GREEN_ACCENT
    c_box2.line.color.rgb = WHITE
    c_box2.line.width = Pt(1)

    # Ship Hull (Trapezoid)
    hull = s1.shapes.add_shape(MSO_SHAPE.TRAPEZOID, Inches(8.7), Inches(3.5), Inches(3.5), Inches(0.9))
    hull.rotation = 180
    hull.fill.solid()
    hull.fill.fore_color.rgb = RGBColor(30, 58, 138) # Deep maritime blue
    hull.line.color.rgb = CYAN_LIGHT
    hull.line.width = Pt(1.5)

    # Water / Waves ribbon
    water1 = s1.shapes.add_shape(MSO_SHAPE.RECTANGLE, Inches(8.3), Inches(4.3), Inches(4.2), Inches(0.4))
    water1.fill.solid()
    water1.fill.fore_color.rgb = BLUE_ACCENT
    water1.line.fill.background()

    water2 = s1.shapes.add_shape(MSO_SHAPE.RECTANGLE, Inches(8.3), Inches(4.7), Inches(4.2), Inches(1.9))
    water2.fill.solid()
    water2.fill.fore_color.rgb = NAVY_DARK
    water2.line.fill.background()

    # Illustration badges at bottom of right card
    badge_tb = s1.shapes.add_textbox(Inches(8.5), Inches(5.0), Inches(3.8), Inches(1.3))
    badge_tf = badge_tb.text_frame
    badge_tf.word_wrap = True
    p = badge_tf.paragraphs[0]
    p.text = "MARITIME LOGISTICS ENGINE"
    p.font.name = FONT_MAIN
    p.font.size = Pt(10)
    p.font.bold = True
    p.font.color.rgb = CYAN_LIGHT
    p.alignment = PP_ALIGN.CENTER
    p.space_after = Pt(6)

    p = badge_tf.add_paragraph()
    p.text = "⚓ Port Docks  •  🚢 Vessels  •  📋 Berths"
    p.font.name = FONT_MAIN
    p.font.size = Pt(11)
    p.font.bold = True
    p.font.color.rgb = WHITE
    p.alignment = PP_ALIGN.CENTER

    s1.notes_slide.notes_text_frame.text = (
        "Good morning respected teachers and examiners. I am Josanto Shibu, roll number 26MCAA28, "
        "presenting my MCA practical project titled 'SHIPPORT — Ship & Port Management System'. "
        "In this presentation, I will explain what our system does, how it works, and how it systematically "
        "covers all four phases of our Java and Web Programming practical syllabus."
    )

    # =========================================================================
    # SLIDE 2 — INTRODUCTION AND OBJECTIVE
    # =========================================================================
    s2 = prs.slides.add_slide(blank_layout)
    set_background(s2, SLATE_BG)
    add_header(s2, "Introduction & Project Objectives", "Project Overview", "02 / 10")

    # Left Card: Introduction
    c2_l = add_card(s2, Inches(0.8), Inches(1.4), Inches(5.6), Inches(5.5), WHITE, BORDER_COLOR)
    tb2_l = s2.shapes.add_textbox(Inches(1.1), Inches(1.6), Inches(5.0), Inches(5.0))
    tf2_l = tb2_l.text_frame
    tf2_l.word_wrap = True

    p = tf2_l.paragraphs[0]
    p.text = "SYSTEM INTRODUCTION"
    p.font.name = FONT_MAIN
    p.font.size = Pt(14)
    p.font.bold = True
    p.font.color.rgb = NAVY_DARK
    p.space_after = Pt(12)

    intro_points = [
        ("Web-Based Maritime Platform: ", "SHIPPORT is a web-based application used to manage ships, ports, berths, and ship schedules efficiently."),
        ("Centralized Coordination: ", "It provides a common digital platform connecting port authorities with visiting ship operators."),
        ("Digitizing Paper Logs: ", "Replaces traditional manual record-keeping, telephone calls, and spreadsheet logs with automated tracking."),
        ("Operational Clarity: ", "Eliminates scheduling conflicts and minimizes vessel waiting times at harbor entrances.")
    ]
    for b_title, b_desc in intro_points:
        p = tf2_l.add_paragraph()
        p.space_after = Pt(10)
        r1 = p.add_run()
        r1.text = "• " + b_title
        r1.font.bold = True
        r1.font.size = Pt(12)
        r1.font.color.rgb = NAVY_MID
        r2 = p.add_run()
        r2.text = b_desc
        r2.font.size = Pt(12)
        r2.font.color.rgb = TEXT_DARK

    # Sub-callout box inside left card
    call_l = add_card(s2, Inches(1.1), Inches(5.3), Inches(5.0), Inches(1.3), ICE_BLUE, BORDER_COLOR)
    tb_cl = s2.shapes.add_textbox(Inches(1.25), Inches(5.4), Inches(4.7), Inches(1.1))
    tf_cl = tb_cl.text_frame
    tf_cl.word_wrap = True
    p = tf_cl.paragraphs[0]
    p.text = "Core Value Proposition"
    p.font.bold = True
    p.font.size = Pt(11)
    p.font.color.rgb = BLUE_ACCENT
    p.space_after = Pt(3)
    p = tf_cl.add_paragraph()
    p.text = "Simplifies harbor logistics by ensuring that every ship has a confirmed, conflict-free docking berth before arriving at port."
    p.font.size = Pt(10.5)
    p.font.color.rgb = TEXT_DARK

    # Right Card: Objectives
    c2_r = add_card(s2, Inches(6.8), Inches(1.4), Inches(5.7), Inches(5.5), WHITE, BORDER_COLOR)
    tb2_r = s2.shapes.add_textbox(Inches(7.1), Inches(1.6), Inches(5.1), Inches(5.0))
    tf2_r = tb2_r.text_frame
    tf2_r.word_wrap = True

    p = tf2_r.paragraphs[0]
    p.text = "PROJECT OBJECTIVES"
    p.font.name = FONT_MAIN
    p.font.size = Pt(14)
    p.font.bold = True
    p.font.color.rgb = NAVY_DARK
    p.space_after = Pt(12)

    objectives = [
        ("Manage Ship Information", "Store and maintain vessel records including IMO number, tonnage, and captain details."),
        ("Manage Ports and Berths", "Configure physical port facilities, dock numbers, and berth handling capacities."),
        ("Digital Port Entry Requests", "Allow ships to select destination ports and submit arrival/departure requests online."),
        ("Allocate Berths Efficiently", "Empower port administrators to review, approve, or reject berth requests without conflicts."),
        ("Maintain Live Schedules", "Keep organized, real-time arrival (ETA) and departure (ETD) timelines for every vessel."),
        ("Streamline Operations", "Make overall port administration faster, error-free, and systematically organized.")
    ]

    for num, (obj_title, obj_desc) in enumerate(objectives, 1):
        p = tf2_r.add_paragraph()
        p.space_after = Pt(8)
        r1 = p.add_run()
        r1.text = f"{num}. {obj_title}: "
        r1.font.bold = True
        r1.font.size = Pt(11.5)
        r1.font.color.rgb = NAVY_MID
        r2 = p.add_run()
        r2.text = obj_desc
        r2.font.size = Pt(11)
        r2.font.color.rgb = TEXT_DARK

    s2.notes_slide.notes_text_frame.text = (
        "Slide 2 outlines the introduction and key objectives of SHIPPORT. Traditionally, port call coordination "
        "and berth allocation involve complex manual logs, emails, and phone calls, often leading to vessel delays. "
        "SHIPPORT solves this by providing a unified web platform where port authorities and vessel operators collaborate. "
        "Our six core objectives are: managing ship records, managing port and berth capacities, enabling digital port-entry requests, "
        "allowing conflict-free berth allocation, maintaining live arrival and departure schedules, and making port logistics organized."
    )

    # =========================================================================
    # SLIDE 3 — USER ROLES AND SYSTEM OVERVIEW
    # =========================================================================
    s3 = prs.slides.add_slide(blank_layout)
    set_background(s3, SLATE_BG)
    add_header(s3, "User Roles & System Overview", "System Architecture", "03 / 10")

    # Role 1: Admin Card
    c3_l = add_card(s3, Inches(0.8), Inches(1.35), Inches(5.6), Inches(3.6), WHITE, BORDER_COLOR)
    tb3_l = s3.shapes.add_textbox(Inches(1.05), Inches(1.45), Inches(5.1), Inches(3.4))
    tf3_l = tb3_l.text_frame
    tf3_l.word_wrap = True

    p = tf3_l.paragraphs[0]
    p.text = "ADMINISTRATOR (Port Authority)"
    p.font.name = FONT_MAIN
    p.font.size = Pt(13.5)
    p.font.bold = True
    p.font.color.rgb = NAVY_DARK
    p.space_after = Pt(8)

    admin_tasks = [
        "Logs into the central administrator portal.",
        "Adds and manages ship records and port profiles.",
        "Creates secure ship login accounts and credentials.",
        "Manages ports, docks, and berth availability.",
        "Reviews incoming port-call requests from vessel operators.",
        "Allocates berths or rejects requests based on dock capacity.",
        "Monitors live schedules and overall port occupancy."
    ]
    for task in admin_tasks:
        p = tf3_l.add_paragraph()
        p.space_after = Pt(4.5)
        r1 = p.add_run()
        r1.text = "• "
        r1.font.bold = True
        r1.font.color.rgb = BLUE_ACCENT
        r2 = p.add_run()
        r2.text = task
        r2.font.size = Pt(11)
        r2.font.color.rgb = TEXT_DARK

    # Role 2: Ship User Card
    c3_r = add_card(s3, Inches(6.8), Inches(1.35), Inches(5.7), Inches(3.6), WHITE, BORDER_COLOR)
    tb3_r = s3.shapes.add_textbox(Inches(7.05), Inches(1.45), Inches(5.2), Inches(3.4))
    tf3_r = tb3_r.text_frame
    tf3_r.word_wrap = True

    p = tf3_r.paragraphs[0]
    p.text = "SHIP USER (Vessel Operator / Captain)"
    p.font.name = FONT_MAIN
    p.font.size = Pt(13.5)
    p.font.bold = True
    p.font.color.rgb = NAVY_DARK
    p.space_after = Pt(8)

    ship_tasks = [
        "Logs in securely using credentials created by the admin.",
        "Selects the destination port from registered harbors.",
        "Submits planned arrival (ETA) and departure (ETD) details.",
        "Checks live status of the submitted port-call request.",
        "Views confirmed schedule and allocated berth assignment.",
        "Maintains updated vessel voyage details."
    ]
    for task in ship_tasks:
        p = tf3_r.add_paragraph()
        p.space_after = Pt(5)
        r1 = p.add_run()
        r1.text = "• "
        r1.font.bold = True
        r1.font.color.rgb = GREEN_ACCENT
        r2 = p.add_run()
        r2.text = task
        r2.font.size = Pt(11)
        r2.font.color.rgb = TEXT_DARK

    # Bottom Architecture Diagram Card
    c3_arch = add_card(s3, Inches(0.8), Inches(5.1), Inches(11.7), Inches(1.9), ICE_BLUE, BORDER_COLOR)
    tb_at = s3.shapes.add_textbox(Inches(1.0), Inches(5.18), Inches(11.3), Inches(0.35))
    tf_at = tb_at.text_frame
    p = tf_at.paragraphs[0]
    p.text = "SYSTEM ARCHITECTURE: CLIENT-TO-DATABASE FLOW"
    p.font.bold = True
    p.font.size = Pt(10.5)
    p.font.color.rgb = NAVY_MID
    p.alignment = PP_ALIGN.CENTER

    # Flow Box 1: Users
    b1 = add_card(s3, Inches(1.2), Inches(5.6), Inches(2.9), Inches(1.15), WHITE, BLUE_ACCENT)
    tf = b1.text_frame
    tf.word_wrap = True
    p = tf.paragraphs[0]
    p.text = "User Roles"
    p.font.bold = True
    p.font.size = Pt(11)
    p.font.color.rgb = NAVY_DARK
    p.alignment = PP_ALIGN.CENTER
    p = tf.add_paragraph()
    p.text = "Admin  +  Ship User\n(Browser Client UI)"
    p.font.size = Pt(9.5)
    p.font.color.rgb = TEXT_MUTED
    p.alignment = PP_ALIGN.CENTER

    # Arrow 1
    arr1 = s3.shapes.add_shape(MSO_SHAPE.RIGHT_ARROW, Inches(4.3), Inches(6.0), Inches(0.6), Inches(0.35))
    arr1.fill.solid()
    arr1.fill.fore_color.rgb = BLUE_ACCENT
    arr1.line.fill.background()

    # Flow Box 2: SHIPPORT Application
    b2 = add_card(s3, Inches(5.1), Inches(5.6), Inches(3.3), Inches(1.15), WHITE, BLUE_ACCENT)
    tf = b2.text_frame
    tf.word_wrap = True
    p = tf.paragraphs[0]
    p.text = "SHIPPORT Application"
    p.font.bold = True
    p.font.size = Pt(11)
    p.font.color.rgb = NAVY_DARK
    p.alignment = PP_ALIGN.CENTER
    p = tf.add_paragraph()
    p.text = "Spring Boot / Java Backend\nControllers, Services & Servlets"
    p.font.size = Pt(9.5)
    p.font.color.rgb = TEXT_MUTED
    p.alignment = PP_ALIGN.CENTER

    # Arrow 2
    arr2 = s3.shapes.add_shape(MSO_SHAPE.RIGHT_ARROW, Inches(8.6), Inches(6.0), Inches(0.6), Inches(0.35))
    arr2.fill.solid()
    arr2.fill.fore_color.rgb = BLUE_ACCENT
    arr2.line.fill.background()

    # Flow Box 3: Database
    b3 = add_card(s3, Inches(9.4), Inches(5.6), Inches(2.7), Inches(1.15), WHITE, BLUE_ACCENT)
    tf = b3.text_frame
    tf.word_wrap = True
    p = tf.paragraphs[0]
    p.text = "Database Engine"
    p.font.bold = True
    p.font.size = Pt(11)
    p.font.color.rgb = NAVY_DARK
    p.alignment = PP_ALIGN.CENTER
    p = tf.add_paragraph()
    p.text = "H2 / MySQL Database\nJPA Hibernate Entities"
    p.font.size = Pt(9.5)
    p.font.color.rgb = TEXT_MUTED
    p.alignment = PP_ALIGN.CENTER

    s3.notes_slide.notes_text_frame.text = (
        "On Slide 3, we define the two primary user roles and the system overview. The Administrator represents "
        "the port authority who manages physical ports, berths, ship records, and reviews port entry requests to allocate berths without conflict. "
        "The Ship User represents ship operators who log in, submit arrival and departure requests for specific ports, and check confirmation status. "
        "At the bottom, the system overview diagram shows both user types accessing the SHIPPORT application via their browsers, "
        "which processes business rules and persists state in the database."
    )

    # =========================================================================
    # SLIDE 4 — PHASE 1: CORE APPLICATION SETUP AND DESIGN
    # =========================================================================
    s4 = prs.slides.add_slide(blank_layout)
    set_background(s4, SLATE_BG)
    add_header(s4, "Phase 1: Core Application Setup & Design", "Syllabus Phase 1", "04 / 10")

    # Left Column: Explanations + Diagram
    c4_l = add_card(s4, Inches(0.8), Inches(1.35), Inches(5.6), Inches(5.6), WHITE, BORDER_COLOR)
    tb4_l = s4.shapes.add_textbox(Inches(1.05), Inches(1.45), Inches(5.1), Inches(3.2))
    tf4_l = tb4_l.text_frame
    tf4_l.word_wrap = True

    p = tf4_l.paragraphs[0]
    p.text = "PHASE 1 CORE CONCEPTS"
    p.font.name = FONT_MAIN
    p.font.size = Pt(13.5)
    p.font.bold = True
    p.font.color.rgb = NAVY_DARK
    p.space_after = Pt(8)

    p1_concepts = [
        ("1. User Entity: ", "Encapsulated Java User class (com.shipportmanagement.model.User) containing username, password, fullName, and UserRole."),
        ("2. Class Structure: ", "Demonstrates class design with private attributes, overloaded constructors (default & parameterized), and public getters/setters."),
        ("3. Java Validation: ", "String handling using .trim(), null checking, .isEmpty(), and minimum length rules before object creation.")
    ]
    for c_title, c_desc in p1_concepts:
        p = tf4_l.add_paragraph()
        p.space_after = Pt(6)
        r1 = p.add_run()
        r1.text = c_title
        r1.font.bold = True
        r1.font.size = Pt(11)
        r1.font.color.rgb = NAVY_MID
        r2 = p.add_run()
        r2.text = c_desc
        r2.font.size = Pt(10.5)
        r2.font.color.rgb = TEXT_DARK

    # Visual Class Diagram Box on Left
    c4_diag = add_card(s4, Inches(1.05), Inches(4.35), Inches(5.1), Inches(2.4), ICE_BLUE, BORDER_COLOR)
    tb_d = s4.shapes.add_textbox(Inches(1.2), Inches(4.45), Inches(4.8), Inches(2.2))
    tf_d = tb_d.text_frame
    tf_d.word_wrap = True

    p = tf_d.paragraphs[0]
    p.text = "User Class Structure (Encapsulation)"
    p.font.name = FONT_MAIN
    p.font.size = Pt(11)
    p.font.bold = True
    p.font.color.rgb = BLUE_ACCENT
    p.space_after = Pt(4)

    diagram_lines = [
        "User Class",
        "   ├── private String username;",
        "   ├── private String password;",
        "   ├── public User() { /* Default constructor */ }",
        "   ├── public User(username, password, role) { ... }",
        "   └── public boolean isValid() { /* String validation */ }"
    ]
    for line in diagram_lines:
        p = tf_d.add_paragraph()
        p.text = line
        p.font.name = FONT_CODE
        p.font.size = Pt(9.5)
        p.font.color.rgb = NAVY_DARK
        p.space_after = Pt(2)

    # Right Column: Java Code Example
    c4_r = add_card(s4, Inches(6.8), Inches(1.35), Inches(5.7), Inches(5.6), WHITE, BORDER_COLOR)
    tb4_r = s4.shapes.add_textbox(Inches(7.05), Inches(1.45), Inches(5.2), Inches(5.3))
    tf4_r = tb4_r.text_frame
    tf4_r.word_wrap = True

    p = tf4_r.paragraphs[0]
    p.text = "JAVA CODE EXAMPLE (User.java)"
    p.font.name = FONT_MAIN
    p.font.size = Pt(13.5)
    p.font.bold = True
    p.font.color.rgb = NAVY_DARK
    p.space_after = Pt(8)

    p = tf4_r.add_paragraph()
    p.text = "Actual implementation showing constructor & string validation:"
    p.font.size = Pt(10.5)
    p.font.color.rgb = TEXT_MUTED
    p.space_after = Pt(6)

    # Code container
    code_card = add_card(s4, Inches(7.05), Inches(2.25), Inches(5.2), Inches(4.45), CODE_BG, BORDER_COLOR)
    tb_c = s4.shapes.add_textbox(Inches(7.15), Inches(2.35), Inches(5.0), Inches(4.25))
    tf_c = tb_c.text_frame
    tf_c.word_wrap = True

    code_text = (
        "package com.shipportmanagement.model;\n\n"
        "public class User {\n"
        "    private String username;\n"
        "    private String password;\n"
        "    private UserRole role;\n\n"
        "    // Default constructor\n"
        "    public User() {}\n\n"
        "    // Parameterized constructor with String handling\n"
        "    public User(String username, String password) {\n"
        "        this.username = (username != null) \n"
        "                        ? username.trim() : null;\n"
        "        this.password = password;\n"
        "    }\n\n"
        "    // String validation logic\n"
        "    public boolean isValid() {\n"
        "        return username != null && !username.isEmpty()\n"
        "            && password != null && password.length() >= 6;\n"
        "    }\n"
        "}"
    )
    for i, line in enumerate(code_text.split('\n')):
        if i == 0:
            p = tf_c.paragraphs[0]
        else:
            p = tf_c.add_paragraph()
        p.text = line
        p.font.name = FONT_CODE
        p.font.size = Pt(9.5)
        p.font.color.rgb = NAVY_DARK
        p.space_after = Pt(1)

    s4.notes_slide.notes_text_frame.text = (
        "Slide 4 presents Phase 1 of our practical syllabus: Core Application Setup and Design. "
        "We created the foundation of the system using Core Java principles. The User class models system users "
        "with proper encapsulation using private fields, getters, setters, and overloaded constructors. "
        "We applied Java String handling such as trimming whitespace, validating that strings are not null or blank, "
        "and enforcing password length constraints. As shown in the code snippet, this ensures clean and reliable object initialization."
    )

    # =========================================================================
    # SLIDE 5 — PHASE 2: STRUCTURED PROGRAMMING AND RELIABILITY
    # =========================================================================
    s5 = prs.slides.add_slide(blank_layout)
    set_background(s5, SLATE_BG)
    add_header(s5, "Phase 2: Structured Programming & Reliability", "Syllabus Phase 2", "05 / 10")

    # Left Column: Packages & Architecture
    c5_l = add_card(s5, Inches(0.8), Inches(1.35), Inches(5.6), Inches(5.6), WHITE, BORDER_COLOR)
    tb5_l = s5.shapes.add_textbox(Inches(1.05), Inches(1.45), Inches(5.1), Inches(2.6))
    tf5_l = tb5_l.text_frame
    tf5_l.word_wrap = True

    p = tf5_l.paragraphs[0]
    p.text = "STRUCTURE & RELIABILITY CONCEPTS"
    p.font.name = FONT_MAIN
    p.font.size = Pt(13.5)
    p.font.bold = True
    p.font.color.rgb = NAVY_DARK
    p.space_after = Pt(8)

    p2_points = [
        ("1. Java Packages: ", "Organizes related classes into clear architectural layers for maintainability and separation of concerns."),
        ("2. Java Interfaces: ", "Defines operational contracts such as UserOperations for authentication and validation."),
        ("3. Exception Handling: ", "Custom checked & runtime exceptions (InvalidUserException, AllocationConflictException) with try-catch blocks to prevent crashes.")
    ]
    for c_title, c_desc in p2_points:
        p = tf5_l.add_paragraph()
        p.space_after = Pt(5)
        r1 = p.add_run()
        r1.text = c_title
        r1.font.bold = True
        r1.font.size = Pt(11)
        r1.font.color.rgb = NAVY_MID
        r2 = p.add_run()
        r2.text = c_desc
        r2.font.size = Pt(10.5)
        r2.font.color.rgb = TEXT_DARK

    # Package diagram box on left
    c5_pkg = add_card(s5, Inches(1.05), Inches(3.9), Inches(5.1), Inches(2.85), ICE_BLUE, BORDER_COLOR)
    tb_pkg = s5.shapes.add_textbox(Inches(1.2), Inches(4.0), Inches(4.8), Inches(2.65))
    tf_pkg = tb_pkg.text_frame
    tf_pkg.word_wrap = True

    p = tf_pkg.paragraphs[0]
    p.text = "SHIPPORT Package Architecture"
    p.font.name = FONT_MAIN
    p.font.size = Pt(11)
    p.font.bold = True
    p.font.color.rgb = BLUE_ACCENT
    p.space_after = Pt(4)

    pkg_tree = [
        "com.shipportmanagement",
        "  ├── model       : User, Ship, Port, Berth, Schedule",
        "  ├── repository  : UserRepository, ShipRepository, ...",
        "  ├── service     : UserService, BerthService, ...",
        "  ├── controller  : AuthServlet, ScheduleController, ...",
        "  └── exception   : InvalidUserException, ConflictException"
    ]
    for line in pkg_tree:
        p = tf_pkg.add_paragraph()
        p.text = line
        p.font.name = FONT_CODE
        p.font.size = Pt(9.5)
        p.font.color.rgb = NAVY_DARK
        p.space_after = Pt(2)

    # Right Column: Interface & Exception Code
    c5_r = add_card(s5, Inches(6.8), Inches(1.35), Inches(5.7), Inches(5.6), WHITE, BORDER_COLOR)
    tb5_r = s5.shapes.add_textbox(Inches(7.05), Inches(1.45), Inches(5.2), Inches(5.3))
    tf5_r = tb5_r.text_frame
    tf5_r.word_wrap = True

    p = tf5_r.paragraphs[0]
    p.text = "INTERFACE & EXCEPTION CODE"
    p.font.name = FONT_MAIN
    p.font.size = Pt(13.5)
    p.font.bold = True
    p.font.color.rgb = NAVY_DARK
    p.space_after = Pt(8)

    p = tf5_r.add_paragraph()
    p.text = "Actual UserOperations interface contract and custom exception:"
    p.font.size = Pt(10.5)
    p.font.color.rgb = TEXT_MUTED
    p.space_after = Pt(6)

    # Code container
    code_card5 = add_card(s5, Inches(7.05), Inches(2.25), Inches(5.2), Inches(4.45), CODE_BG, BORDER_COLOR)
    tb_c5 = s5.shapes.add_textbox(Inches(7.15), Inches(2.35), Inches(5.0), Inches(4.25))
    tf_c5 = tb_c5.text_frame
    tf_c5.word_wrap = True

    code_text5 = (
        "package com.shipportmanagement.service;\n"
        "import com.shipportmanagement.model.User;\n"
        "import com.shipportmanagement.exception.InvalidUserException;\n\n"
        "/** Phase 2 Interface Contract */\n"
        "public interface UserOperations {\n"
        "    boolean validateUser(User user) \n"
        "        throws InvalidUserException;\n\n"
        "    boolean authenticate(User user, String user, String pass)\n"
        "        throws InvalidUserException;\n"
        "}\n\n"
        "/** Phase 2 Custom Exception */\n"
        "public class InvalidUserException extends Exception {\n"
        "    public InvalidUserException(String message) {\n"
        "        super(message);\n"
        "    }\n"
        "}"
    )
    for i, line in enumerate(code_text5.split('\n')):
        if i == 0:
            p = tf_c5.paragraphs[0]
        else:
            p = tf_c5.add_paragraph()
        p.text = line
        p.font.name = FONT_CODE
        p.font.size = Pt(9.5)
        p.font.color.rgb = NAVY_DARK
        p.space_after = Pt(1)

    s5.notes_slide.notes_text_frame.text = (
        "Slide 5 covers Phase 2: Structured Programming and Reliability. In this phase, we organized our classes "
        "into standard Java packages under com.shipportmanagement—separating models, repositories, business services, and controllers. "
        "We defined interfaces like UserOperations to establish contracts for authentication and validation, allowing clean abstraction. "
        "For reliability, we created custom exception classes such as InvalidUserException and AllocationConflictException, "
        "handled using robust try-catch blocks to prevent crashes on invalid inputs or scheduling collisions."
    )

    # =========================================================================
    # SLIDE 6 — PHASE 3: WEB INTERFACE AND CLIENT INTERACTION
    # =========================================================================
    s6 = prs.slides.add_slide(blank_layout)
    set_background(s6, SLATE_BG)
    add_header(s6, "Phase 3: Web Interface & Client Interaction", "Syllabus Phase 3", "06 / 10")

    # Top Section: 5 Web Points (Split in 2 Cards)
    c6_l = add_card(s6, Inches(0.8), Inches(1.35), Inches(5.6), Inches(3.45), WHITE, BORDER_COLOR)
    tb6_l = s6.shapes.add_textbox(Inches(1.05), Inches(1.45), Inches(5.1), Inches(3.2))
    tf6_l = tb6_l.text_frame
    tf6_l.word_wrap = True

    p = tf6_l.paragraphs[0]
    p.text = "FRONTEND ARCHITECTURE"
    p.font.name = FONT_MAIN
    p.font.size = Pt(13)
    p.font.bold = True
    p.font.color.rgb = NAVY_DARK
    p.space_after = Pt(8)

    web_pts_l = [
        ("1. HTML5 (Structure): ", "Creates semantic web pages, registration/login forms, modal dialogs, and schedule data tables."),
        ("2. CSS3 (Design): ", "Professional maritime palette (navy, white, sky blue), responsive layout, and color-coded status badges."),
        ("3. JavaScript (Client Validation): ", "Checks user input immediately before submission (non-empty check, valid date logic).")
    ]
    for c_title, c_desc in web_pts_l:
        p = tf6_l.add_paragraph()
        p.space_after = Pt(6)
        r1 = p.add_run()
        r1.text = c_title
        r1.font.bold = True
        r1.font.size = Pt(11)
        r1.font.color.rgb = NAVY_MID
        r2 = p.add_run()
        r2.text = c_desc
        r2.font.size = Pt(10.5)
        r2.font.color.rgb = TEXT_DARK

    c6_r = add_card(s6, Inches(6.8), Inches(1.35), Inches(5.7), Inches(3.45), WHITE, BORDER_COLOR)
    tb6_r = s6.shapes.add_textbox(Inches(7.05), Inches(1.45), Inches(5.2), Inches(3.2))
    tf6_r = tb6_r.text_frame
    tf6_r.word_wrap = True

    p = tf6_r.paragraphs[0]
    p.text = "DATA TRANSMISSION & FORMAT"
    p.font.name = FONT_MAIN
    p.font.size = Pt(13)
    p.font.bold = True
    p.font.color.rgb = NAVY_DARK
    p.space_after = Pt(8)

    web_pts_r = [
        ("4. Form Submission: ", "Captures user entries (ship details, arrival/departure dates) and transmits them asynchronously to backend endpoints via HTTP POST."),
        ("5. JSON Data Format: ", "Represents structured data exchanged between client browser and Java backend for seamless, page-refresh-free updates."),
        ("Client Benefit: ", "Immediate feedback on invalid dates (e.g. ETA after ETD) without waiting for round-trip server errors.")
    ]
    for c_title, c_desc in web_pts_r:
        p = tf6_r.add_paragraph()
        p.space_after = Pt(6)
        r1 = p.add_run()
        r1.text = c_title
        r1.font.bold = True
        r1.font.size = Pt(11)
        r1.font.color.rgb = NAVY_MID
        r2 = p.add_run()
        r2.text = c_desc
        r2.font.size = Pt(10.5)
        r2.font.color.rgb = TEXT_DARK

    # Bottom Section: Flow Diagram
    c6_flow = add_card(s6, Inches(0.8), Inches(4.95), Inches(11.7), Inches(2.05), ICE_BLUE, BORDER_COLOR)
    tb_fl = s6.shapes.add_textbox(Inches(1.0), Inches(5.02), Inches(11.3), Inches(0.35))
    tf_fl = tb_fl.text_frame
    p = tf_fl.paragraphs[0]
    p.text = "CLIENT-SIDE TO SERVER-SIDE INTERACTION FLOW"
    p.font.bold = True
    p.font.size = Pt(10.5)
    p.font.color.rgb = NAVY_MID
    p.alignment = PP_ALIGN.CENTER

    steps_flow = [
        ("User Input", "User fills form\n(ETA, ETD, Port)"),
        ("HTML Form", "Captures fields &\nsets input types"),
        ("JS Validation", "Checks required &\ndate consistency"),
        ("Backend", "Spring Boot / Servlet\nprocesses data"),
        ("JSON Data", "Structured response\nupdates UI view")
    ]
    x_start = 1.05
    step_w = 1.85
    gap = 0.55

    for idx, (step_t, step_sub) in enumerate(steps_flow):
        x_pos = Inches(x_start + idx * (step_w + gap))
        sb = add_card(s6, x_pos, Inches(5.45), Inches(step_w), Inches(1.35), WHITE, BLUE_ACCENT)
        tf_s = sb.text_frame
        tf_s.word_wrap = True
        p = tf_s.paragraphs[0]
        p.text = f"{idx+1}. {step_t}"
        p.font.bold = True
        p.font.size = Pt(10.5)
        p.font.color.rgb = NAVY_DARK
        p.alignment = PP_ALIGN.CENTER
        p = tf_s.add_paragraph()
        p.text = step_sub
        p.font.size = Pt(9)
        p.font.color.rgb = TEXT_MUTED
        p.alignment = PP_ALIGN.CENTER

        # Arrow
        if idx < 4:
            arr = s6.shapes.add_shape(MSO_SHAPE.RIGHT_ARROW, x_pos + Inches(step_w + 0.1), Inches(6.0), Inches(0.35), Inches(0.25))
            arr.fill.solid()
            arr.fill.fore_color.rgb = BLUE_ACCENT
            arr.line.fill.background()

    s6.notes_slide.notes_text_frame.text = (
        "In Phase 3, shown on Slide 6, we designed the user-facing web interface. We used HTML5 to create structured "
        "forms for ship registration, port entry requests, and schedules. CSS provides a clean maritime visual theme with clear status indicators. "
        "JavaScript intercepts form submissions to validate user inputs on the client side—such as ensuring arrival dates are before departure dates—preventing "
        "unnecessary server calls. Validated data is sent via HTTP POST requests and exchanged seamlessly as JSON payloads."
    )

    # =========================================================================
    # SLIDE 7 — PHASE 4: SERVER-SIDE INTEGRATION AND EXECUTION
    # =========================================================================
    s7 = prs.slides.add_slide(blank_layout)
    set_background(s7, SLATE_BG)
    add_header(s7, "Phase 4: Server-Side Integration & Execution", "Syllabus Phase 4", "07 / 10")

    # Left Card: 7 Syllabus Points
    c7_l = add_card(s7, Inches(0.8), Inches(1.35), Inches(6.8), Inches(3.8), WHITE, BORDER_COLOR)
    tb7_l = s7.shapes.add_textbox(Inches(1.05), Inches(1.45), Inches(6.3), Inches(3.6))
    tf7_l = tb7_l.text_frame
    tf7_l.word_wrap = True

    p = tf7_l.paragraphs[0]
    p.text = "ALL 7 SYLLABUS POINTS IMPLEMENTED IN SHIPPORT"
    p.font.name = FONT_MAIN
    p.font.size = Pt(12.5)
    p.font.bold = True
    p.font.color.rgb = NAVY_DARK
    p.space_after = Pt(6)

    syllabus_points = [
        ("1. Servlets: ", "AuthenticationServlet handles login/logout via doGet() and doPost(); Spring REST controllers handle API routes."),
        ("2. Server Validation: ", "Backend verifies credentials, checks user roles, and validates berth conflict schedules."),
        ("3. HttpSession: ", "AuthenticationSessionService manages user sessions, storing user ID and role securely in session context."),
        ("4. JSP (JavaServer Pages): ", "DashboardServlet forwards authenticated requests to dynamic /WEB-INF/jsp/dashboard.jsp."),
        ("5. Access Restriction: ", "Security filter (FilterRegistrationBean) redirects unauthenticated users back to login.html."),
        ("6. Logout: ", "Session invalidation terminates user state, clears session cookies, and redirects safely."),
        ("7. Deployment: ", "Packaged as standard WAR/JAR and deployed on an embedded Apache Tomcat web server (port 8080).")
    ]
    for sp_title, sp_desc in syllabus_points:
        p = tf7_l.add_paragraph()
        p.space_after = Pt(2.5)
        r1 = p.add_run()
        r1.text = sp_title
        r1.font.bold = True
        r1.font.size = Pt(10)
        r1.font.color.rgb = NAVY_MID
        r2 = p.add_run()
        r2.text = sp_desc
        r2.font.size = Pt(9.5)
        r2.font.color.rgb = TEXT_DARK

    # Right Card: Spring Boot & Syllabus Harmony
    c7_r = add_card(s7, Inches(7.8), Inches(1.35), Inches(4.7), Inches(3.8), ICE_BLUE, BORDER_COLOR)
    tb7_r = s7.shapes.add_textbox(Inches(8.0), Inches(1.45), Inches(4.3), Inches(3.6))
    tf7_r = tb7_r.text_frame
    tf7_r.word_wrap = True

    p = tf7_r.paragraphs[0]
    p.text = "SPRING BOOT & SERVLET HARMONY"
    p.font.name = FONT_MAIN
    p.font.size = Pt(12.5)
    p.font.bold = True
    p.font.color.rgb = BLUE_ACCENT
    p.space_after = Pt(8)

    p = tf7_r.add_paragraph()
    p.text = "• How our project bridges both:"
    p.font.bold = True
    p.font.size = Pt(11)
    p.font.color.rgb = NAVY_DARK
    p.space_after = Pt(4)

    p = tf7_r.add_paragraph()
    p.text = "SHIPPORT runs on Spring Boot, but directly implements classic Java EE components. We registered custom Servlets (AuthenticationServlet, DashboardServlet) using Spring's ServletRegistrationBean."
    p.font.size = Pt(10)
    p.font.color.rgb = TEXT_DARK
    p.space_after = Pt(6)

    p = tf7_r.add_paragraph()
    p.text = "• Embedded JSP Support:"
    p.font.bold = True
    p.font.size = Pt(11)
    p.font.color.rgb = NAVY_DARK
    p.space_after = Pt(4)

    p = tf7_r.add_paragraph()
    p.text = "Using tomcat-embed-jasper, our embedded Tomcat server natively compiles and renders dashboard.jsp for authenticated sessions, satisfying all academic syllabus requirements while maintaining modern architecture."
    p.font.size = Pt(10)
    p.font.color.rgb = TEXT_DARK

    # Bottom Diagram: Phase 4 Execution Flow
    c7_diag = add_card(s7, Inches(0.8), Inches(5.3), Inches(11.7), Inches(1.7), WHITE, BORDER_COLOR)
    tb_d7 = s7.shapes.add_textbox(Inches(1.0), Inches(5.38), Inches(11.3), Inches(0.3))
    tf_d7 = tb_d7.text_frame
    p = tf_d7.paragraphs[0]
    p.text = "SERVER-SIDE EXECUTION & SECURITY PIPELINE"
    p.font.bold = True
    p.font.size = Pt(10.5)
    p.font.color.rgb = NAVY_MID
    p.alignment = PP_ALIGN.CENTER

    d7_steps = [
        ("Client Browser", "Sends HTTP GET/POST\nRequest"),
        ("Servlets / APIs", "AuthenticationServlet &\nControllers"),
        ("Validation Layer", "Credential & Date\nVerification"),
        ("HttpSession", "Session Created &\nRole Context Saved"),
        ("Dashboard View", "JSP View / REST JSON\nRendered")
    ]
    x_start7 = 1.05
    step_w7 = 1.85
    gap7 = 0.55

    for idx, (st_t, st_sub) in enumerate(d7_steps):
        x_pos = Inches(x_start7 + idx * (step_w7 + gap7))
        sb = add_card(s7, x_pos, Inches(5.72), Inches(step_w7), Inches(1.15), ICE_BLUE, BLUE_ACCENT)
        tf_s = sb.text_frame
        tf_s.word_wrap = True
        p = tf_s.paragraphs[0]
        p.text = st_t
        p.font.bold = True
        p.font.size = Pt(10)
        p.font.color.rgb = NAVY_DARK
        p.alignment = PP_ALIGN.CENTER
        p = tf_s.add_paragraph()
        p.text = st_sub
        p.font.size = Pt(8.5)
        p.font.color.rgb = TEXT_MUTED
        p.alignment = PP_ALIGN.CENTER

        if idx < 4:
            arr = s7.shapes.add_shape(MSO_SHAPE.RIGHT_ARROW, x_pos + Inches(step_w7 + 0.1), Inches(6.15), Inches(0.35), Inches(0.25))
            arr.fill.solid()
            arr.fill.fore_color.rgb = BLUE_ACCENT
            arr.line.fill.background()

    s7.notes_slide.notes_text_frame.text = (
        "Slide 7 covers Phase 4: Server-Side Integration and Execution, addressing all seven syllabus requirements. "
        "While SHIPPORT is built on Spring Boot, it directly implements these syllabus components. We have dedicated Servlets like "
        "AuthenticationServlet registered via ServletRegistrationBean alongside Spring REST controllers. We perform server-side "
        "credential verification, manage user login states with HttpSession, and render the dynamic view via dashboard.jsp. "
        "Unauthenticated requests are intercepted by a servlet filter for access restriction, logout cleanly invalidates the session, "
        "and the application deploys on an embedded Tomcat server."
    )

    # =========================================================================
    # SLIDE 8 — SYSTEM WORKFLOW
    # =========================================================================
    s8 = prs.slides.add_slide(blank_layout)
    set_background(s8, SLATE_BG)
    add_header(s8, "End-to-End System Workflow", "Process Workflow", "08 / 10")

    # Top explanatory banner
    c8_banner = add_card(s8, Inches(0.8), Inches(1.35), Inches(11.7), Inches(0.85), WHITE, BORDER_COLOR)
    tb_b8 = s8.shapes.add_textbox(Inches(1.0), Inches(1.42), Inches(11.3), Inches(0.7))
    tf_b8 = tb_b8.text_frame
    tf_b8.word_wrap = True
    p = tf_b8.paragraphs[0]
    p.text = "THE COMPLETE PORT-CALL & BERTH ALLOCATION LIFECYCLE"
    p.font.bold = True
    p.font.size = Pt(11)
    p.font.color.rgb = BLUE_ACCENT
    p = tf_b8.add_paragraph()
    p.text = "From vessel registration to final docking confirmation: an 8-step structured workflow ensuring zero berth scheduling collisions."
    p.font.size = Pt(10.5)
    p.font.color.rgb = TEXT_DARK

    # 8 Steps in 2 Rows (Row 1: Steps 1-4, Row 2: Steps 5-8)
    # Row 1: Steps 1 -> 2 -> 3 -> 4
    # Row 2: Steps 8 <- 7 <- 6 <- 5
    workflow_steps = [
        ("Step 1: Admin Creates Ship", "Admin registers ship record and generates login credentials for ship user."),
        ("Step 2: Ship Login", "Ship captain/agent logs in using the assigned credentials."),
        ("Step 3: Port Call Request", "Ship user selects destination port and submits ETA/ETD voyage details."),
        ("Step 4: Pending Request", "Request is saved in database and marked with status PENDING."),
        ("Step 5: Admin Review", "Port administrator views pending request queue in the dashboard."),
        ("Step 6: Berth Check", "System verifies physical berth dimensions and checks for time overlap conflicts."),
        ("Step 7: Berth Allocation", "Admin assigns an available berth or rejects request if no capacity."),
        ("Step 8: Confirmed Schedule", "Confirmed status and berth number update live on ship operator dashboard.")
    ]

    card_w = 2.6
    card_h = 1.95
    h_gap = 0.43

    # Row 1 (1 to 4)
    y_row1 = 2.4
    for i in range(4):
        x = 0.8 + i * (card_w + h_gap)
        st_title, st_desc = workflow_steps[i]
        c = add_card(s8, Inches(x), Inches(y_row1), Inches(card_w), Inches(card_h), WHITE, BLUE_ACCENT)
        tf = c.text_frame
        tf.word_wrap = True
        p = tf.paragraphs[0]
        p.text = st_title
        p.font.bold = True
        p.font.size = Pt(11)
        p.font.color.rgb = NAVY_DARK
        p.space_after = Pt(4)
        p = tf.add_paragraph()
        p.text = st_desc
        p.font.size = Pt(9.5)
        p.font.color.rgb = TEXT_MUTED

        if i < 3:
            arr = s8.shapes.add_shape(MSO_SHAPE.RIGHT_ARROW, Inches(x + card_w + 0.08), Inches(y_row1 + 0.8), Inches(0.28), Inches(0.25))
            arr.fill.solid()
            arr.fill.fore_color.rgb = BLUE_ACCENT
            arr.line.fill.background()

    # Down arrow from Step 4 to Step 5
    arr_down = s8.shapes.add_shape(MSO_SHAPE.DOWN_ARROW, Inches(0.8 + 3 * (card_w + h_gap) + 1.15), Inches(y_row1 + card_h + 0.05), Inches(0.3), Inches(0.3))
    arr_down.fill.solid()
    arr_down.fill.fore_color.rgb = BLUE_ACCENT
    arr_down.line.fill.background()

    # Row 2 (Steps 5 to 8 placed right-to-left or left-to-right clearly numbered)
    # Let's display left-to-right as Step 5, Step 6, Step 7, Step 8 with right-arrows, which is very natural to read!
    y_row2 = 4.8
    for i in range(4):
        x = 0.8 + i * (card_w + h_gap)
        st_title, st_desc = workflow_steps[4 + i]
        bg_col = ICE_BLUE if i == 3 else WHITE
        border_col = GREEN_ACCENT if i == 3 else BLUE_ACCENT
        c = add_card(s8, Inches(x), Inches(y_row2), Inches(card_w), Inches(card_h), bg_col, border_col)
        tf = c.text_frame
        tf.word_wrap = True
        p = tf.paragraphs[0]
        p.text = st_title
        p.font.bold = True
        p.font.size = Pt(11)
        p.font.color.rgb = GREEN_ACCENT if i == 3 else NAVY_DARK
        p.space_after = Pt(4)
        p = tf.add_paragraph()
        p.text = st_desc
        p.font.size = Pt(9.5)
        p.font.color.rgb = TEXT_MUTED

        if i < 3:
            arr = s8.shapes.add_shape(MSO_SHAPE.RIGHT_ARROW, Inches(x + card_w + 0.08), Inches(y_row2 + 0.8), Inches(0.28), Inches(0.25))
            arr.fill.solid()
            arr.fill.fore_color.rgb = BLUE_ACCENT
            arr.line.fill.background()

    s8.notes_slide.notes_text_frame.text = (
        "Slide 8 details the complete operational workflow of SHIPPORT. It begins when the administrator registers "
        "a ship and its login account. The ship captain logs in, selects the target port, and submits estimated arrival and departure times. "
        "The request enters a 'Pending' status. When the administrator reviews the request, the system checks berth capacity and time overlap "
        "to prevent collisions. Once the admin assigns a berth or rejects the request, the updated status and berth assignment become immediately "
        "visible on the ship user's schedule screen."
    )

    # =========================================================================
    # SLIDE 9 — SOFTWARE CONFIGURATION AND FUTURE ENHANCEMENTS
    # =========================================================================
    s9 = prs.slides.add_slide(blank_layout)
    set_background(s9, SLATE_BG)
    add_header(s9, "Software Configuration & Future Enhancements", "Tech Stack & Roadmap", "09 / 10")

    # Left Card: Current Stack Configuration
    c9_l = add_card(s9, Inches(0.8), Inches(1.35), Inches(5.6), Inches(5.6), WHITE, BORDER_COLOR)
    tb9_l = s9.shapes.add_textbox(Inches(1.05), Inches(1.45), Inches(5.1), Inches(5.3))
    tf9_l = tb9_l.text_frame
    tf9_l.word_wrap = True

    p = tf9_l.paragraphs[0]
    p.text = "ACTIVE SOFTWARE CONFIGURATION"
    p.font.name = FONT_MAIN
    p.font.size = Pt(13)
    p.font.bold = True
    p.font.color.rgb = NAVY_DARK
    p.space_after = Pt(8)

    config_items = [
        ("Programming Language: ", "Java (JDK 17 LTS)"),
        ("Backend Framework: ", "Spring Boot 3.5 (Spring Web, Spring Data JPA)"),
        ("Frontend Technologies: ", "HTML5, CSS3, JavaScript (ES6)"),
        ("Data Format: ", "JSON (RESTful APIs) & HTTP Form-Data"),
        ("Build & Dependency Tool: ", "Apache Maven (pom.xml)"),
        ("Development IDE: ", "Visual Studio Code"),
        ("Active Database: ", "H2 File Database (./data/shipport_db) in MySQL Mode / Standalone MySQL"),
        ("Application Server: ", "Embedded Apache Tomcat (Port 8080)")
    ]
    for cfg_k, cfg_v in config_items:
        p = tf9_l.add_paragraph()
        p.space_after = Pt(6)
        r1 = p.add_run()
        r1.text = "• " + cfg_k
        r1.font.bold = True
        r1.font.size = Pt(11)
        r1.font.color.rgb = NAVY_MID
        r2 = p.add_run()
        r2.text = cfg_v
        r2.font.size = Pt(10.5)
        r2.font.color.rgb = TEXT_DARK

    # Right Card: Future Enhancements
    c9_r = add_card(s9, Inches(6.8), Inches(1.35), Inches(5.7), Inches(5.6), WHITE, BORDER_COLOR)
    tb9_r = s9.shapes.add_textbox(Inches(7.05), Inches(1.45), Inches(5.2), Inches(5.3))
    tf9_r = tb9_r.text_frame
    tf9_r.word_wrap = True

    p = tf9_r.paragraphs[0]
    p.text = "FUTURE ENHANCEMENTS (ROADMAP)"
    p.font.name = FONT_MAIN
    p.font.size = Pt(13)
    p.font.bold = True
    p.font.color.rgb = NAVY_DARK
    p.space_after = Pt(4)

    p = tf9_r.add_paragraph()
    p.text = "[ Planned Future Capabilities — Not In Current Version ]"
    p.font.size = Pt(9.5)
    p.font.bold = True
    p.font.color.rgb = AMBER_ACCENT
    p.space_after = Pt(8)

    future_items = [
        ("Live Ship GPS Tracking: ", "Integrate real-time AIS/GPS vessel positioning on interactive maps."),
        ("Automatic Berth Allocation: ", "Smart scheduling algorithm matching ship dimensions directly to available berths."),
        ("Automated Notifications: ", "SMS & email alerts for approval, gate clearance, and ETA changes."),
        ("Marine Weather Integration: ", "Real-time tidal, wind, and storm alerts for docking safety."),
        ("Native Mobile App: ", "Cross-platform mobile application for captains and harbor pilots."),
        ("Advanced Analytics: ", "Historical reports on dock utilization, demurrage, and turnaround times.")
    ]
    for ft_k, ft_v in future_items:
        p = tf9_r.add_paragraph()
        p.space_after = Pt(5)
        r1 = p.add_run()
        r1.text = "• " + ft_k
        r1.font.bold = True
        r1.font.size = Pt(11)
        r1.font.color.rgb = NAVY_MID
        r2 = p.add_run()
        r2.text = ft_v
        r2.font.size = Pt(10.5)
        r2.font.color.rgb = TEXT_DARK

    s9.notes_slide.notes_text_frame.text = (
        "Slide 9 presents our software configuration and future roadmap. Our active stack uses Java 17, "
        "Spring Boot 3, Maven, and Visual Studio Code, with an embedded H2 database configured in MySQL compatibility mode. "
        "For future versions, we have identified key practical enhancements: integrating live GPS vessel tracking on an interactive map, "
        "adding algorithmic automated berth allocation to optimize dock space, automated SMS/email alerts, live marine weather forecasts, "
        "and native mobile apps for on-dock operations."
    )

    # =========================================================================
    # SLIDE 10 — CONCLUSION
    # =========================================================================
    s10 = prs.slides.add_slide(blank_layout)
    set_background(s10, SLATE_BG)
    add_header(s10, "Conclusion & Project Summary", "Project Wrap-up", "10 / 10")

    # Top Section: 4 Summary Cards (2x2 Grid)
    summary_cards = [
        ("Simplified Port Management", "SHIPPORT makes ship, port, berth, and schedule coordination easier by replacing manual paperwork with automated digital management."),
        ("Role-Based Access Control", "Provides clean, secure, and segregated access for administrators (port authority) and ship users (vessel operators)."),
        ("End-to-End Docking Control", "Supports port-call requests, conflict-free berth allocation, and real-time arrival/departure schedules."),
        ("Complete Syllabus Demonstration", "Demonstrates mastery of all four practical phases: Core Java OOP, packages & exceptions, web client interface, and server-side integration.")
    ]

    card10_w = 5.6
    card10_h = 1.65

    positions = [
        (0.8, 1.4),   # top left
        (6.8, 1.4),   # top right
        (0.8, 3.25),  # bottom left
        (6.8, 3.25)   # bottom right
    ]

    for idx, (pos_x, pos_y) in enumerate(positions):
        s_title, s_desc = summary_cards[idx]
        sc = add_card(s10, Inches(pos_x), Inches(pos_y), Inches(card10_w), Inches(card10_h), WHITE, BORDER_COLOR)
        tf_sc = sc.text_frame
        tf_sc.word_wrap = True
        p = tf_sc.paragraphs[0]
        p.text = f"✔ {s_title}"
        p.font.bold = True
        p.font.size = Pt(12)
        p.font.color.rgb = NAVY_DARK
        p.space_after = Pt(4)
        p = tf_sc.add_paragraph()
        p.text = s_desc
        p.font.size = Pt(10.5)
        p.font.color.rgb = TEXT_DARK

    # Bottom Callout / Thank You Banner
    c10_end = add_card(s10, Inches(0.8), Inches(5.15), Inches(11.7), Inches(1.85), NAVY_DARK, None)
    tb10_e = s10.shapes.add_textbox(Inches(1.0), Inches(5.25), Inches(11.3), Inches(1.65))
    tf10_e = tb10_e.text_frame
    tf10_e.word_wrap = True

    p = tf10_e.paragraphs[0]
    p.text = "THANK YOU!"
    p.font.name = FONT_MAIN
    p.font.size = Pt(28)
    p.font.bold = True
    p.font.color.rgb = WHITE
    p.alignment = PP_ALIGN.CENTER
    p.space_after = Pt(4)

    p = tf10_e.add_paragraph()
    p.text = "Questions & Discussion"
    p.font.name = FONT_MAIN
    p.font.size = Pt(16)
    p.font.bold = True
    p.font.color.rgb = CYAN_LIGHT
    p.alignment = PP_ALIGN.CENTER
    p.space_after = Pt(6)

    p = tf10_e.add_paragraph()
    p.text = "SHIPPORT — Ship & Port Management System  |  Josanto Shibu (26MCAA28)  |  MCA Practical Examination"
    p.font.name = FONT_MAIN
    p.font.size = Pt(11)
    p.font.color.rgb = RGBColor(190, 215, 240)
    p.alignment = PP_ALIGN.CENTER

    s10.notes_slide.notes_text_frame.text = (
        "In conclusion, on Slide 10, SHIPPORT demonstrates a complete, working solution for maritime port and berth management. "
        "It provides clear role-based access for port authorities and ship captains, automates port-call requests, and eliminates "
        "berth scheduling conflicts. Through this project, we have successfully implemented all four phases of our MCA Java practical syllabus—from "
        "Core Java object-oriented foundations and custom exceptions to responsive web forms, servlets, session tracking, and database integration. "
        "Thank you for your time and guidance. I am now open to any questions."
    )

    output_path = "SHIPPORT_Presentation.pptx"
    prs.save(output_path)
    print(f"Presentation saved successfully to {output_path}")

if __name__ == "__main__":
    create_deck()
