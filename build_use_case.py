"""Use case diagram for InsurePro — drawn in the same visual style as
diagrams/er-diagram.png (blue #0B5FA5 headers, teal #0E9F6E accents)."""
import matplotlib
matplotlib.use("Agg")
import matplotlib.pyplot as plt
from matplotlib.patches import Ellipse, FancyBboxPatch, Circle
import os

BASE = os.path.dirname(os.path.abspath(__file__))
BLUE = "#0B5FA5"
TEAL = "#0E9F6E"
DARK = "#1F3864"
GREY = "#5A6B7B"

fig, ax = plt.subplots(figsize=(15, 9.5))
ax.set_xlim(0, 14)
ax.set_ylim(0, 10)
ax.axis("off")
fig.patch.set_facecolor("white")
ax.set_facecolor("white")

ax.text(7, 9.65, "InsurePro \u2014 Insurance Policy and Claims Administration System",
        ha="center", va="center", fontsize=19, fontweight="bold", color=BLUE)
ax.text(7, 9.2, "Use Case Diagram  \u2022  Actors and their use cases",
        ha="center", va="center", fontsize=13, color=GREY)

# ---- system boundary -------------------------------------------------
box = FancyBboxPatch((3.6, 2.3), 6.8, 6.3,
                     boxstyle="round,pad=0.12,rounding_size=0.25",
                     facecolor="#F2F8FC", edgecolor=BLUE, linewidth=2.2)
ax.add_patch(box)
ax.text(7.0, 8.35, "InsurePro System", ha="center", va="center",
        fontsize=14, fontweight="bold", color=BLUE)

# ---- use cases (ellipses) --------------------------------------------
# (x, y, lines of text) — columns staggered so ellipses never touch
use_cases = {
    "login":        (5.5, 7.75, ["Login"]),
    "customers":    (5.5, 6.55, ["Manage", "Customers"]),
    "products":     (5.5, 5.35, ["Manage Insurance", "Products"]),
    "policy":       (5.5, 4.15, ["Issue / Renew", "Policy"]),
    "policy_view":  (5.5, 2.95, ["View Policy", "Details"]),
    "claim":        (8.5, 7.15, ["Register", "Claim"]),
    "claim_status": (8.5, 5.95, ["Update Claim", "Status"]),
    "documents":    (8.5, 4.75, ["Manage Claim", "Documents"]),
    "dashboard":    (8.5, 3.55, ["View Operations", "Dashboard"]),
}
for key, (x, y, lines) in use_cases.items():
    ax.add_patch(Ellipse((x, y), 2.65, 0.9, facecolor="white",
                         edgecolor=BLUE, linewidth=1.8, zorder=3))
    ax.text(x, y, "\n".join(lines), ha="center", va="center",
            fontsize=11.5, color=DARK, zorder=4)

# ---- actors (stick figures) -------------------------------------------
def actor(x, y, label):
    ax.add_patch(Circle((x, y + 0.55), 0.28, facecolor="white",
                        edgecolor=DARK, linewidth=2, zorder=4))
    ax.plot([x, x], [y + 0.27, y - 0.55], color=DARK, lw=2, zorder=4)
    ax.plot([x - 0.45, x + 0.45], [y + 0.05, y + 0.05], color=DARK, lw=2, zorder=4)
    ax.plot([x, x - 0.4], [y - 0.55, y - 1.25], color=DARK, lw=2, zorder=4)
    ax.plot([x, x + 0.4], [y - 0.55, y - 1.25], color=DARK, lw=2, zorder=4)
    ax.text(x, y - 1.55, label, ha="center", va="top", fontsize=12,
            fontweight="bold", color=DARK, zorder=4)

actor(1.5, 7.3, "Policy Admin\nExecutive")
actor(1.5, 3.9, "Claims\nOfficer")
actor(12.5, 7.3, "Operations\nSupervisor")
actor(12.5, 3.9, "Customer /\nPolicy Holder")

# ---- associations ------------------------------------------------------
def link(ax_, x1, y1, x2, y2):
    ax_.plot([x1, x2], [y1, y2], color=GREY, lw=1.4, zorder=2)

# Policy Admin Executive (left, top) -> login, customers, products, policy, policy_view, dashboard
for k in ("login", "customers", "products", "policy", "policy_view", "dashboard"):
    x, y, _ = use_cases[k]
    link(ax, 2.0, 7.3, x - 1.35, y)
# Claims Officer (left, bottom) -> login, claim, claim_status, documents, policy_view, dashboard
for k in ("login", "claim", "claim_status", "documents", "policy_view", "dashboard"):
    x, y, _ = use_cases[k]
    link(ax, 2.0, 3.9, x - 1.35, y)
# Operations Supervisor (right, top) -> login, dashboard, policy_view
for k in ("login", "dashboard", "policy_view"):
    x, y, _ = use_cases[k]
    link(ax, 12.0, 7.3, x + 1.35, y)
# Customer / Policy Holder (right, bottom) -> view policy details (own policy / claim status)
x, y, _ = use_cases["policy_view"]
link(ax, 12.0, 3.9, x + 1.35, y)

ax.text(7, 0.9, "The Customer / Policy Holder actor views their own policy and claim status; "
                 "all other use cases are performed by operations staff.",
        ha="center", va="center", fontsize=10.5, style="italic", color=GREY)

plt.tight_layout()
out_png = os.path.join(BASE, "diagrams", "use-case-diagram.png")
out_pdf = os.path.join(BASE, "diagrams", "use-case-diagram.pdf")
plt.savefig(out_png, dpi=200, bbox_inches="tight")
plt.savefig(out_pdf, bbox_inches="tight")
print("saved", out_png, "and", out_pdf)
