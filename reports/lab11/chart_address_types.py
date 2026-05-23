"""
Lab 11 — Most common address types.

Bar chart of `customer_address.address_component_type` frequencies.
Output: lab11/output/address_types.png
"""

import sys
from pathlib import Path

import matplotlib
matplotlib.use("Agg")  # headless-safe — works without a display
import matplotlib.pyplot as plt
import pandas as pd

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE.parent))

from db_config import get_connection  # noqa: E402


# Saturated neon-on-light palette matching the Angular frontend.
BAR_COLOR = "#00b8d4"   # accent cyan
EDGE_COLOR = "#7c3aed"  # accent purple
TEXT_COLOR = "#1a1f36"
GRID_COLOR = "#e6e9f2"


def main() -> None:
    query = """
        SELECT address_component_type AS type, COUNT(*) AS count
        FROM customer_address
        GROUP BY address_component_type
        ORDER BY count DESC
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
        print("No data in customer_address — run the generator first. Nothing written.")
        return

    df = pd.DataFrame(rows)
    df["count"] = df["count"].astype(int)

    # --- Plot ----------------------------------------------------------------
    fig, ax = plt.subplots(figsize=(9, 5.5), dpi=120)
    bars = ax.bar(
        df["type"], df["count"],
        color=BAR_COLOR, edgecolor=EDGE_COLOR, linewidth=1.2, zorder=3,
    )

    # Value labels above each bar.
    for rect in bars:
        height = rect.get_height()
        ax.text(
            rect.get_x() + rect.get_width() / 2,
            height,
            f"{int(height)}",
            ha="center", va="bottom",
            fontsize=10, fontweight="bold", color=TEXT_COLOR,
        )

    ax.set_title("Most Common Address Component Types", fontsize=14,
                 fontweight="bold", color=TEXT_COLOR, pad=14)
    ax.set_xlabel("Address Component Type", fontsize=11, color=TEXT_COLOR)
    ax.set_ylabel("Number of Rows", fontsize=11, color=TEXT_COLOR)
    ax.grid(axis="y", color=GRID_COLOR, linestyle="--", linewidth=0.8, zorder=0)
    ax.set_axisbelow(True)
    ax.spines["top"].set_visible(False)
    ax.spines["right"].set_visible(False)
    ax.tick_params(colors=TEXT_COLOR)
    plt.xticks(rotation=15, ha="right")

    fig.tight_layout()

    out_dir = HERE / "output"
    out_dir.mkdir(parents=True, exist_ok=True)
    out_path = out_dir / "address_types.png"
    fig.savefig(out_path, bbox_inches="tight")
    plt.close(fig)

    print(f"OK — wrote chart with {len(df)} bars to {out_path}")


if __name__ == "__main__":
    main()
