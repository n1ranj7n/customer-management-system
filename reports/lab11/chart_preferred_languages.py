"""
Lab 11 — Customer count per preferred language.

Horizontal bar chart over `customer_details.preferred_language`.
Output: lab11/output/preferred_languages.png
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


BAR_COLOR = "#7c3aed"   # accent purple
EDGE_COLOR = "#00b8d4"  # accent cyan
TEXT_COLOR = "#1a1f36"
GRID_COLOR = "#e6e9f2"


def main() -> None:
    query = """
        SELECT
            COALESCE(preferred_language, 'Unknown') AS preferred_language,
            COUNT(*) AS count
        FROM customer_details
        GROUP BY COALESCE(preferred_language, 'Unknown')
        ORDER BY count ASC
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
        print("No data in customer_details — run the generator first. Nothing written.")
        return

    df = pd.DataFrame(rows)
    df["count"] = df["count"].astype(int)

    # --- Plot ----------------------------------------------------------------
    fig, ax = plt.subplots(figsize=(9, max(4.5, 0.45 * len(df) + 1.5)), dpi=120)
    bars = ax.barh(
        df["preferred_language"], df["count"],
        color=BAR_COLOR, edgecolor=EDGE_COLOR, linewidth=1.2, zorder=3,
    )

    for rect in bars:
        width = rect.get_width()
        ax.text(
            width,
            rect.get_y() + rect.get_height() / 2,
            f"  {int(width)}",
            ha="left", va="center",
            fontsize=10, fontweight="bold", color=TEXT_COLOR,
        )

    ax.set_title("Customers by Preferred Language",
                 fontsize=14, fontweight="bold", color=TEXT_COLOR, pad=14)
    ax.set_xlabel("Number of Customers", fontsize=11, color=TEXT_COLOR)
    ax.set_ylabel("Preferred Language", fontsize=11, color=TEXT_COLOR)
    ax.grid(axis="x", color=GRID_COLOR, linestyle="--", linewidth=0.8, zorder=0)
    ax.set_axisbelow(True)
    ax.spines["top"].set_visible(False)
    ax.spines["right"].set_visible(False)
    ax.tick_params(colors=TEXT_COLOR)

    # Leave a little headroom on the right for the value labels.
    if not df["count"].empty:
        ax.set_xlim(0, df["count"].max() * 1.15)

    fig.tight_layout()

    out_dir = HERE / "output"
    out_dir.mkdir(parents=True, exist_ok=True)
    out_path = out_dir / "preferred_languages.png"
    fig.savefig(out_path, bbox_inches="tight")
    plt.close(fig)

    print(f"OK — wrote chart with {len(df)} languages to {out_path}")


if __name__ == "__main__":
    main()
