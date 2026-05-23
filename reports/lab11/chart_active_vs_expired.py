"""
Lab 11 — Active vs Expired contact records.

A contact in `customer_contact_information` is:
  * EXPIRED when end_date IS NOT NULL AND end_date < CURDATE()
  * ACTIVE  otherwise (end_date NULL, in the future, or the 9999-12-31 lifetime sentinel)

Output: lab11/output/active_vs_expired.png
"""

import sys
from pathlib import Path

import matplotlib
matplotlib.use("Agg")
import matplotlib.pyplot as plt
import pandas as pd

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE.parent))

from db_config import get_connection  # noqa: E402


ACTIVE_COLOR = "#00c896"   # mint
EXPIRED_COLOR = "#e53c5a"  # red
EDGE_COLOR = "#7c3aed"
TEXT_COLOR = "#1a1f36"
GRID_COLOR = "#e6e9f2"


def main() -> None:
    # The status bucketing happens directly in SQL so we don't drag the whole
    # contact table across the wire just to compare dates.
    query = """
        SELECT
            CASE
                WHEN end_date IS NULL THEN 'ACTIVE'
                WHEN end_date < CURDATE() THEN 'EXPIRED'
                ELSE 'ACTIVE'
            END AS status,
            COUNT(*) AS count
        FROM customer_contact_information
        GROUP BY status
    """

    conn = get_connection()
    try:
        cursor = conn.cursor(dictionary=True)
        cursor.execute(query)
        rows = cursor.fetchall()
        cursor.close()
    finally:
        conn.close()

    if not rows:
        print("No data in customer_contact_information — run the generator first. Nothing written.")
        return

    counts = {row["status"]: int(row["count"]) for row in rows}
    active = counts.get("ACTIVE", 0)
    expired = counts.get("EXPIRED", 0)
    total = active + expired

    if total == 0:
        print("Zero contact records — nothing to chart.")
        return

    active_pct = round(100.0 * active / total, 1) if total else 0.0
    expired_pct = round(100.0 * expired / total, 1) if total else 0.0

    # --- Plot ----------------------------------------------------------------
    fig, ax = plt.subplots(figsize=(7.5, 5.5), dpi=120)
    labels = ["Active", "Expired"]
    values = [active, expired]
    colors = [ACTIVE_COLOR, EXPIRED_COLOR]

    bars = ax.bar(labels, values, color=colors, edgecolor=EDGE_COLOR, linewidth=1.2, zorder=3)

    for rect, value, percentage in zip(bars, values, [active_pct, expired_pct]):
        height = rect.get_height()
        ax.text(
            rect.get_x() + rect.get_width() / 2,
            height,
            f"{int(value)}\n({percentage}%)",
            ha="center", va="bottom",
            fontsize=11, fontweight="bold", color=TEXT_COLOR,
        )

    ax.set_title("Customer Contact Records — Active vs Expired",
                 fontsize=14, fontweight="bold", color=TEXT_COLOR, pad=14)
    ax.set_ylabel("Number of Contact Records", fontsize=11, color=TEXT_COLOR)
    ax.grid(axis="y", color=GRID_COLOR, linestyle="--", linewidth=0.8, zorder=0)
    ax.set_axisbelow(True)
    ax.spines["top"].set_visible(False)
    ax.spines["right"].set_visible(False)
    ax.tick_params(colors=TEXT_COLOR)
    ax.set_ylim(0, max(values) * 1.18 if max(values) > 0 else 1)

    fig.tight_layout()

    out_dir = HERE / "output"
    out_dir.mkdir(parents=True, exist_ok=True)
    out_path = out_dir / "active_vs_expired.png"
    fig.savefig(out_path, bbox_inches="tight")
    plt.close(fig)

    print(f"OK — active={active} ({active_pct}%), expired={expired} ({expired_pct}%)")
    print(f"     wrote chart to {out_path}")


if __name__ == "__main__":
    main()
