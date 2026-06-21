"""
TransitX — Professional PPT Generator
Creates a 7-slide widescreen presentation with images and transitions.
Run: python make_ppt.py
"""

from pptx import Presentation
from pptx.util import Inches, Pt
from pptx.dml.color import RGBColor
from pptx.enum.text import PP_ALIGN
from pptx.oxml import parse_xml
import requests, io, os

# ── Presentation setup ──────────────────────────────────────────
prs = Presentation()
prs.slide_width  = Inches(13.33)
prs.slide_height = Inches(7.5)
OUT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "TransitX_Presentation.pptx")

# ── Color palette ───────────────────────────────────────────────
def rgb(r,g,b): return RGBColor(r,g,b)
DARK   = rgb(0x0F,0x17,0x2A)
NAVY   = rgb(0x1E,0x3A,0x8A)
BLUE   = rgb(0x25,0x63,0xEB)
TEAL   = rgb(0x06,0xB6,0xD4)
GREEN  = rgb(0x16,0xA3,0x4A)
WHITE  = rgb(0xFF,0xFF,0xFF)
GRAY   = rgb(0x94,0xA3,0xB8)
YELLOW = rgb(0xFB,0xBF,0x24)
ORANGE = rgb(0xEA,0x58,0x0C)
CARD   = rgb(0x1E,0x29,0x4E)
CARD2  = rgb(0x0D,0x1B,0x3E)
PURPLE = rgb(0x7C,0x3A,0xED)

# ── Helpers ─────────────────────────────────────────────────────

def slide():
    return prs.slides.add_slide(prs.slide_layouts[6])  # blank

def bg(s, color):
    f = s.background.fill; f.solid(); f.fore_color.rgb = color

def box(s, l, t, w, h, color, round_=False):
    typ = 9 if round_ else 1
    sh = s.shapes.add_shape(typ, Inches(l), Inches(t), Inches(w), Inches(h))
    sh.fill.solid(); sh.fill.fore_color.rgb = color
    sh.line.fill.background()
    return sh

def txt(s, text, l, t, w, h, size, color, bold=False, align=PP_ALIGN.LEFT, italic=False):
    tb = s.shapes.add_textbox(Inches(l), Inches(t), Inches(w), Inches(h))
    tf = tb.text_frame; tf.word_wrap = True
    p = tf.paragraphs[0]; p.alignment = align
    r = p.add_run(); r.text = text
    r.font.size = Pt(size); r.font.color.rgb = color
    r.font.bold = bold; r.font.italic = italic; r.font.name = "Calibri"
    tb.line.fill.background()
    return tb

def mtxt(s, lines, l, t, w, h):
    """lines = list of (text, size, color, bold, align, space_before_pt)"""
    tb = s.shapes.add_textbox(Inches(l), Inches(t), Inches(w), Inches(h))
    tf = tb.text_frame; tf.word_wrap = True
    for i, item in enumerate(lines):
        text, size, color, bold, align = item[:5]
        sp = item[5] if len(item) > 5 else 0
        p = tf.paragraphs[0] if i == 0 else tf.add_paragraph()
        p.alignment = align
        if sp: p.space_before = Pt(sp)
        if not text: continue
        r = p.add_run(); r.text = text
        r.font.size = Pt(size); r.font.color.rgb = color
        r.font.bold = bold; r.font.name = "Calibri"
    tb.line.fill.background()

def badge(s, text, l, t, w, h, bg_color):
    box(s, l, t, w, h, bg_color, round_=True)
    txt(s, text, l, t, w, h+0.02, 13, WHITE, bold=True, align=PP_ALIGN.CENTER)

def card(s, l, t, w, h, title, bullets, t_col=None, bg_col=None):
    tc = t_col or TEAL; bc = bg_col or CARD
    box(s, l, t, w, h, bc, round_=True)
    box(s, l, t, 0.07, h, tc)                                    # left accent bar
    txt(s, title, l+0.18, t+0.12, w-0.28, 0.35, 13, tc, bold=True)
    for j, b in enumerate(bullets):
        txt(s, "• "+b, l+0.18, t+0.5+j*0.3, w-0.28, 0.3, 10.5, WHITE)

def img(s, src, l, t, w, h):
    if src:
        try: s.shapes.add_picture(src, Inches(l), Inches(t), Inches(w), Inches(h))
        except: pass

def transition(s, kind="fade"):
    xml = ('<p:transition xmlns:p="http://schemas.openxmlformats.org/'
           'presentationml/2006/main" spd="med">'
           '<p:fade/></p:transition>')
    elem = parse_xml(xml)
    s._element.append(elem)

def dl(url):
    try:
        r = requests.get(url, timeout=10, headers={"User-Agent":"Mozilla/5.0"})
        if r.status_code == 200: return io.BytesIO(r.content)
    except: pass
    return None

# ── Download images ─────────────────────────────────────────────
print("Downloading images...")
IMG = {
    "bus":  dl("https://images.unsplash.com/photo-1544620347-c4fd4a3d5957?w=700&q=80"),
    "city": dl("https://images.unsplash.com/photo-1449824913935-59a10b8d2000?w=700&q=80"),
    "code": dl("https://images.unsplash.com/photo-1461749280684-dccba630e2f6?w=700&q=80"),
    "db":   dl("https://images.unsplash.com/photo-1558494949-ef010cbdcc31?w=700&q=80"),
    "team": dl("https://images.unsplash.com/photo-1529156069898-49953e39b3ac?w=700&q=80"),
}
for k,v in IMG.items(): print(f"  {k}: {'OK' if v else 'skipped'}")

# ════════════════════════════════════════════════════════════════
# SLIDE 1 — TITLE
# ════════════════════════════════════════════════════════════════
s1 = slide(); bg(s1, DARK); transition(s1)

# Right: bus image panel
if IMG["bus"]: img(s1, IMG["bus"], 5.5, 0, 7.83, 7.5)
box(s1, 5.5, 0, 7.83, 7.5, DARK)                  # dark overlay
r_ov = s1.shapes[-1]; r_ov.fill.fore_color.rgb = DARK
from pptx.util import Pt as xPt
from lxml import etree
sp_el = r_ov._element
sp_el.attrib.pop('id', None)
r_ov.fill.solid(); r_ov.fill.fore_color.rgb = DARK
import ctypes

# Left panel
box(s1, 0, 0, 5.7, 7.5, DARK)
box(s1, 0, 0, 0.18, 7.5, TEAL)                    # teal left edge
box(s1, 0.18, 6.8, 5.52, 0.18, BLUE)              # blue bottom bar

# Logo badge
box(s1, 0.5, 0.45, 1.2, 1.2, BLUE, round_=True)
txt(s1, "TX", 0.5, 0.58, 1.2, 0.95, 28, WHITE, bold=True, align=PP_ALIGN.CENTER)

# Title
txt(s1, "TransitX", 0.45, 1.9, 5.0, 1.1, 52, WHITE, bold=True)
box(s1, 0.45, 2.98, 3.6, 0.08, TEAL)             # underline
txt(s1, "Bus Management System", 0.45, 3.15, 5.0, 0.55, 20, TEAL, bold=True)

txt(s1, "Object-Oriented Programming  |  Final Project",
    0.45, 3.88, 5.0, 0.38, 12.5, GRAY)
txt(s1, "2nd Semester  |  BS Computer Science  |  Riphah International University",
    0.45, 4.28, 5.0, 0.38, 12, GRAY)

# Student info
box(s1, 0.4, 4.9, 5.0, 1.65, CARD, round_=True)
txt(s1, "Student Name:", 0.62, 5.05, 2.0, 0.38, 12, GRAY)
txt(s1, "________________________", 0.62, 5.42, 4.5, 0.38, 12, WHITE)
txt(s1, "Roll No.:", 0.62, 5.78, 2.0, 0.38, 12, GRAY)
txt(s1, "________________________", 0.62, 6.15, 4.5, 0.38, 12, WHITE)

# Tech badges (bottom right area)
for i, (tech, col) in enumerate([("Java",BLUE),("Swing",TEAL),("MySQL",ORANGE),("JDBC",GREEN)]):
    badge(s1, tech, 5.7+i*1.95, 6.35, 1.65, 0.55, col)

print("Slide 1 done")

# ════════════════════════════════════════════════════════════════
# SLIDE 2 — PROJECT OVERVIEW
# ════════════════════════════════════════════════════════════════
s2 = slide(); bg(s2, DARK); transition(s2)

# Header bar
box(s2, 0, 0, 13.33, 1.1, NAVY)
box(s2, 0, 1.08, 13.33, 0.05, TEAL)
txt(s2,"Project Overview",0.4,0.2,8,0.7,30,WHITE,bold=True)
box(s2,0,0,0.18,1.1,TEAL)

# Problem card — left
box(s2, 0.35, 1.35, 5.9, 5.7, CARD, round_=True)
box(s2, 0.35, 1.35, 0.08, 5.7, ORANGE)
txt(s2,"The Problem",0.6,1.5,5.4,0.45,16,ORANGE,bold=True)
mtxt(s2,[
    ("Managing buses, routes and", 12.5, WHITE, False, PP_ALIGN.LEFT, 6),
    ("ticket bookings manually is:", 12.5, WHITE, False, PP_ALIGN.LEFT),
    ("", 0, WHITE, False, PP_ALIGN.LEFT, 4),
    ("  ✘  Slow and time-consuming", 12.5, rgb(0xFC,0xA5,0xA5), False, PP_ALIGN.LEFT, 2),
    ("  ✘  Error-prone (wrong entries)", 12.5, rgb(0xFC,0xA5,0xA5), False, PP_ALIGN.LEFT, 4),
    ("  ✘  No record keeping", 12.5, rgb(0xFC,0xA5,0xA5), False, PP_ALIGN.LEFT, 4),
    ("  ✘  Passengers cannot check trips", 12.5, rgb(0xFC,0xA5,0xA5), False, PP_ALIGN.LEFT, 4),
    ("", 0, WHITE, False, PP_ALIGN.LEFT, 8),
    ("The Solution", 16, TEAL, True, PP_ALIGN.LEFT, 6),
    ("A role-based desktop application", 12.5, WHITE, False, PP_ALIGN.LEFT, 6),
    ("that digitizes the entire bus", 12.5, WHITE, False, PP_ALIGN.LEFT),
    ("management process.", 12.5, WHITE, False, PP_ALIGN.LEFT),
], 0.55, 2.05, 5.5, 4.8)

# 3 role cards — right
roles = [
    ("ADMIN", YELLOW,   ["View all users", "Monitor the system"]),
    ("DISPATCHER", TEAL,["Add / delete buses", "Add routes & schedules"]),
    ("PASSENGER", GREEN,["Search trips", "Book a ticket", "Cancel booking"]),
]
for i,(role,col,bullets) in enumerate(roles):
    card(s2, 6.6, 1.35+i*2.05, 6.35, 1.9, role, bullets, t_col=col)

print("Slide 2 done")

# ════════════════════════════════════════════════════════════════
# SLIDE 3 — OOP CONCEPTS
# ════════════════════════════════════════════════════════════════
s3 = slide(); bg(s3, DARK); transition(s3)

box(s3, 0, 0, 13.33, 1.1, NAVY)
box(s3, 0, 1.08, 13.33, 0.05, TEAL)
box(s3, 0, 0, 0.18, 1.1, TEAL)
txt(s3,"OOP Concepts Applied",0.4,0.2,10,0.7,30,WHITE,bold=True)
txt(s3,"8 Core Concepts Demonstrated",9.0,0.35,4.0,0.45,13,GRAY,align=PP_ALIGN.RIGHT)

concepts = [
    ("Abstraction",    TEAL,   ["User is abstract class", "Cannot be instantiated directly"]),
    ("Inheritance",    BLUE,   ["Admin, Dispatcher, Passenger", "all extend User (IS-A)"]),
    ("Polymorphism",   PURPLE, ["getDashboardTitle() returns", "different text per role"]),
    ("Encapsulation",  GREEN,  ["All fields are private", "Access via getters/setters"]),
    ("Interface",      YELLOW, ["Reportable interface", "defines getSummary()"]),
    ("Enum",           ORANGE, ["BusStatus: ACTIVE,", "MAINTENANCE"]),
    ("Exceptions",     rgb(0xEC,0x48,0x99), ["DatabaseException","ValidationException"]),
    ("Collections",    TEAL,   ["ArrayList<Bus>", "List<Route> in DAOs"]),
]
cols = 4
for i, (name, col, pts) in enumerate(concepts):
    c_ = i % cols; r_ = i // cols
    cx = 0.3 + c_ * 3.28; cy = 1.3 + r_ * 2.95
    card(s3, cx, cy, 3.1, 2.7, name, pts, t_col=col)

print("Slide 3 done")

# ════════════════════════════════════════════════════════════════
# SLIDE 4 — SYSTEM ARCHITECTURE
# ════════════════════════════════════════════════════════════════
s4 = slide(); bg(s4, DARK); transition(s4)

box(s4, 0, 0, 13.33, 1.1, NAVY)
box(s4, 0, 1.08, 13.33, 0.05, TEAL)
box(s4, 0, 0, 0.18, 1.1, TEAL)
txt(s4,"System Architecture",0.4,0.2,10,0.7,30,WHITE,bold=True)
txt(s4,"3-Layer Design Pattern",9.5,0.38,3.5,0.4,13,GRAY,align=PP_ALIGN.RIGHT)

# Code image left side
if IMG["code"]: img(s4, IMG["code"], 0.3, 1.3, 4.0, 5.8)
box(s4, 0.3, 1.3, 4.0, 5.8, DARK)
box(s4, 0.3, 1.3, 4.0, 5.8, NAVY)

# Three architecture layers
layers = [
    ("UI Layer  (ui/)",          BLUE,   ["LoginFrame  •  RegistrationFrame","DashboardFrame  •  PassengerPanel","AdminPanel  •  BusManagementPanel"]),
    ("DAO Layer  (dao/)",        TEAL,   ["UserDAO  •  BusDAO  •  RouteDAO","TicketDAO  (schedules + tickets)","JDBC + PreparedStatement + ResultSet"]),
    ("Database  (MySQL)",        GREEN,  ["Database: transitx_simple","Tables: users, buses, routes","Tables: schedules, tickets"]),
]
for i,(lbl,col,items) in enumerate(layers):
    box(s4, 4.7, 1.35+i*2.0, 8.3, 1.75, CARD, round_=True)
    box(s4, 4.7, 1.35+i*2.0, 0.1, 1.75, col)
    txt(s4, lbl, 5.0, 1.42+i*2.0, 5.0, 0.4, 16, col, bold=True)
    for j,it in enumerate(items):
        txt(s4, "  "+it, 5.0, 1.85+i*2.0+j*0.34, 8.0, 0.34, 11.5, WHITE)

    # Arrow between layers
    if i < 2:
        box(s4, 8.3, 3.14+i*2.0, 0.12, 0.2, col)  # arrow down

# Model label
box(s4, 4.7, 7.1, 8.3, 0.2, CARD2)
txt(s4, "Model Layer (model/)  —  User · Admin · Dispatcher · Passenger · Bus · Route",
    4.85, 7.1, 8.0, 0.22, 10, GRAY)

print("Slide 4 done")

# ════════════════════════════════════════════════════════════════
# SLIDE 5 — DATABASE DESIGN
# ════════════════════════════════════════════════════════════════
s5 = slide(); bg(s5, DARK); transition(s5)

box(s5, 0, 0, 13.33, 1.1, NAVY)
box(s5, 0, 1.08, 13.33, 0.05, TEAL)
box(s5, 0, 0, 0.18, 1.1, TEAL)
txt(s5,"Database Design",0.4,0.2,8,0.7,30,WHITE,bold=True)
txt(s5,"transitx_simple  |  5 Tables  |  MySQL",7.5,0.33,5.5,0.45,13,TEAL,align=PP_ALIGN.RIGHT)

tables = [
    ("users",     BLUE,   ["user_id (PK)","full_name","email  •  password","role (ADMIN/DISPATCHER/PASSENGER)","phone"]),
    ("buses",     TEAL,   ["bus_id (PK)","plate_number  (UNIQUE)","capacity  •  bus_type","status  •  driver_name"]),
    ("routes",    GREEN,  ["route_id (PK)","source  •  destination","distance  •  fare","estimated_time"]),
    ("schedules", ORANGE, ["schedule_id (PK)","bus_id (FK → buses)","route_id (FK → routes)","departure_time  •  arrival_time","status"]),
    ("tickets",   PURPLE, ["ticket_id (PK)","passenger_id (FK → users)","schedule_id (FK → schedules)","ticket_number  •  seat_number","ticket_status"]),
]
positions = [(0.25,1.3),(2.85,1.3),(5.45,1.3),(0.85,4.3),(5.0,4.3)]
widths    = [2.35, 2.35, 2.35, 3.5, 3.5]
for i,((l,t),(name,col,fields)) in enumerate(zip(positions,tables)):
    w = widths[i]
    box(s5, l, t, w, 2.65, CARD, round_=True)
    box(s5, l, t, w, 0.42, col, round_=True)
    txt(s5, name, l+0.12, t+0.05, w-0.2, 0.35, 14, WHITE, bold=True)
    for j,f in enumerate(fields):
        txt(s5, f, l+0.12, t+0.48+j*0.4, w-0.2, 0.38, 10, GRAY if "(PK)" in f or "(FK" in f else WHITE,
            bold=("(PK)" in f or "(FK" in f))

# FK connection hint
txt(s5,"Foreign Keys connect tables — ON DELETE CASCADE ensures data integrity",
    0.3, 7.12, 12.0, 0.3, 11.5, GRAY, align=PP_ALIGN.CENTER)

print("Slide 5 done")

# ════════════════════════════════════════════════════════════════
# SLIDE 6 — KEY FEATURES
# ════════════════════════════════════════════════════════════════
s6 = slide(); bg(s6, DARK); transition(s6)

box(s6, 0, 0, 13.33, 1.1, NAVY)
box(s6, 0, 1.08, 13.33, 0.05, TEAL)
box(s6, 0, 0, 0.18, 1.1, TEAL)
txt(s6,"Key Features",0.4,0.2,8,0.7,30,WHITE,bold=True)

if IMG["team"]: img(s6, IMG["team"], 7.2, 1.2, 5.8, 5.8)
box(s6, 7.2, 1.2, 5.8, 5.8, DARK)

features = [
    (TEAL,   "Login & Registration",  ["3 roles: Admin, Dispatcher, Passenger","Sign up with form validation","Password confirmation check","Role-based dashboard on login"]),
    (GREEN,  "Passenger Features",   ["View all upcoming trips automatically","Search by city name and bus type","Book ticket with seat auto-assigned","Cancel confirmed booking anytime","Ticket number generated: TX-00001"]),
    (BLUE,   "Dispatcher Features",  ["Add & delete buses (tabbed panel)","Add & delete routes","Schedule trips with date & time","All in one tabbed panel"]),
    (YELLOW, "Admin Features",       ["View all registered users","Table with ID, name, email, role","Refresh button to reload data"]),
]
for i,(col,title,items) in enumerate(features):
    fy = 1.25 + i*1.55
    box(s6, 0.25, fy, 6.7, 1.42, CARD, round_=True)
    box(s6, 0.25, fy, 0.08, 1.42, col)
    txt(s6, title, 0.5, fy+0.08, 3.8, 0.38, 14, col, bold=True)
    line = "  •  ".join(items[:2])
    txt(s6, line, 0.5, fy+0.5, 6.0, 0.3, 10.5, WHITE)
    if len(items) > 2:
        line2 = "  •  ".join(items[2:])
        txt(s6, line2, 0.5, fy+0.82, 6.0, 0.3, 10.5, GRAY)

txt(s6,"Dispatcher Panel — 3 Tabs",7.3,6.5,5.5,0.5,13,TEAL,bold=True,align=PP_ALIGN.CENTER)
txt(s6,"Buses  |  Routes  |  Schedules",7.3,6.9,5.5,0.4,12,GRAY,align=PP_ALIGN.CENTER)

print("Slide 6 done")

# ════════════════════════════════════════════════════════════════
# SLIDE 7 — CONCLUSION
# ════════════════════════════════════════════════════════════════
s7 = slide(); bg(s7, DARK); transition(s7)

# Top gradient strip
box(s7, 0, 0, 13.33, 0.12, TEAL)
box(s7, 0, 0.12, 13.33, 0.12, BLUE)
box(s7, 0, 7.26, 13.33, 0.12, BLUE)
box(s7, 0, 7.38, 13.33, 0.12, TEAL)
box(s7, 0, 0, 0.18, 7.5, TEAL)

if IMG["city"]: img(s7, IMG["city"], 7.5, 0.35, 5.6, 7.0)
box(s7, 7.5, 0.35, 5.6, 7.0, DARK)

txt(s7,"What We Achieved",0.4,0.28,6.8,0.65,24,WHITE,bold=True)

achievements = [
    (TEAL,  "Applied all 8 OOP concepts in one real project"),
    (GREEN, "Connected Java to MySQL using JDBC & PreparedStatement"),
    (BLUE,  "Built a working desktop GUI with Java Swing"),
    (YELLOW,"Role-based login: Admin, Dispatcher, Passenger"),
    (TEAL,  "DAO pattern separates database logic from UI"),
    (GREEN, "Custom exceptions for clean error handling"),
    (BLUE,  "ArrayList & List used throughout the DAO layer"),
    (ORANGE,"Auto seat assignment & ticket number generation"),
]
for i,(col,text) in enumerate(achievements):
    box(s7, 0.4, 1.1+i*0.76, 6.9, 0.62, CARD, round_=True)
    box(s7, 0.4, 1.1+i*0.76, 0.07, 0.62, col)
    txt(s7, "✓  "+text, 0.65, 1.14+i*0.76, 6.5, 0.52, 11.5, WHITE)

# Thank You block (right side)
box(s7, 7.6, 1.0, 5.3, 4.5, CARD, round_=True)
box(s7, 7.6, 1.0, 5.3, 0.1, TEAL)
txt(s7,"Thank You", 7.6, 1.5, 5.3, 1.0, 38, WHITE, bold=True, align=PP_ALIGN.CENTER)
box(s7, 8.3, 2.55, 3.8, 0.06, TEAL)
txt(s7,"Questions?", 7.6, 2.75, 5.3, 0.6, 22, TEAL, bold=True, align=PP_ALIGN.CENTER)
txt(s7,"TransitX — Bus Management System", 7.6, 3.55, 5.3, 0.4, 12, GRAY, align=PP_ALIGN.CENTER)
txt(s7,"OOP Java Project  |  2nd Semester", 7.6, 3.95, 5.3, 0.4, 12, GRAY, align=PP_ALIGN.CENTER)
txt(s7,"Riphah International University",   7.6, 4.35, 5.3, 0.4, 12, GRAY, align=PP_ALIGN.CENTER)

# Tech badges bottom
for i,(tech,col) in enumerate([("Java",BLUE),("Swing",TEAL),("MySQL",ORANGE),("JDBC",GREEN)]):
    badge(s7, tech, 7.7+i*1.28, 5.85, 1.1, 0.48, col)

print("Slide 7 done")

# ── Save ─────────────────────────────────────────────────────
prs.save(OUT)
print(f"\nPPT saved: {OUT}")
print("Open it in PowerPoint and review all 7 slides.")
