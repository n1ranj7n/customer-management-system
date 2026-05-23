"""
Lab 10 — Preferred language × Country distribution.

Counts customers grouped by `country_of_origin` and `preferred_language`,
emits both:

  * a tidy long form  → output/language_by_country.csv  (the primary deliverable)
  * a wide pivot      → output/language_by_country_pivot.csv (countries as rows,
                                                              languages as columns)
"""

import sys
from pathlib import Path

import pandas as pd

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE.parent))

from db_config import get_connection  # noqa: E402


def main() -> None:
    query = """
        SELECT
            COALESCE(country_of_origin, 'Unknown')    AS country,
            COALESCE(preferred_language, 'Unknown')   AS preferred_language,
            COUNT(*)                                   AS count
        FROM customer_details
        GROUP BY country, preferred_language
        ORDER BY country, preferred_language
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

    out_dir = HERE / "output"
    out_dir.mkdir(parents=True, exist_ok=True)

    long_path = out_dir / "language_by_country.csv"
    df.to_csv(long_path, index=False)

    # Wide pivot for spreadsheet-style inspection.
    pivot = (
        df.pivot_table(
            index="country",
            columns="preferred_language",
            values="count",
            fill_value=0,
            aggfunc="sum",
        )
        .astype(int)
    )
    pivot["TOTAL"] = pivot.sum(axis=1)
    pivot = pivot.sort_values("TOTAL", ascending=False)

    pivot_path = out_dir / "language_by_country_pivot.csv"
    pivot.to_csv(pivot_path)

    print(f"OK — wrote {len(df)} long rows to {long_path}")
    print(f"     and {len(pivot)} pivot rows to {pivot_path}")


if __name__ == "__main__":
    main()
