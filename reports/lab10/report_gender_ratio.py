"""
Lab 10 — Male / Female ratio.

Counts gender values in `customer_details.gender` and computes the
male:female ratio (other / null are reported alongside but not part of
the ratio).

Output: lab10/output/gender_ratio.csv
"""

import sys
from pathlib import Path

import pandas as pd

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE.parent))

from db_config import get_connection  # noqa: E402


def main() -> None:
    query = """
        SELECT COALESCE(gender, 'UNKNOWN') AS gender, COUNT(*) AS count
        FROM customer_details
        GROUP BY COALESCE(gender, 'UNKNOWN')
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

    counts = dict(zip(df["gender"], df["count"]))
    male = counts.get("MALE", 0)
    female = counts.get("FEMALE", 0)
    other = counts.get("OTHER", 0)
    unknown = counts.get("UNKNOWN", 0)
    total = male + female + other + unknown

    # Male:Female ratio in two forms.
    if female == 0:
        ratio_str = "n/a (no female customers)"
        ratio_value = None
    else:
        ratio_value = round(male / female, 4)
        ratio_str = f"{ratio_value}:1"

    # Build a tidy CSV: one row per gender + one summary row.
    out_rows = [
        {"metric": "MALE",          "value": male,    "percent_of_total": pct(male,   total)},
        {"metric": "FEMALE",        "value": female,  "percent_of_total": pct(female, total)},
        {"metric": "OTHER",         "value": other,   "percent_of_total": pct(other,  total)},
        {"metric": "UNKNOWN",       "value": unknown, "percent_of_total": pct(unknown, total)},
        {"metric": "TOTAL",         "value": total,   "percent_of_total": 100.0 if total else 0.0},
        {"metric": "MALE_FEMALE_RATIO", "value": ratio_value, "percent_of_total": None},
    ]
    out_df = pd.DataFrame(out_rows)

    out_dir = HERE / "output"
    out_dir.mkdir(parents=True, exist_ok=True)
    out_path = out_dir / "gender_ratio.csv"
    out_df.to_csv(out_path, index=False)

    print(f"OK — male={male}, female={female}, other={other}, unknown={unknown}, "
          f"male:female={ratio_str}")
    print(f"     wrote {out_path}")


def pct(part: int, total: int) -> float:
    return round(100.0 * part / total, 2) if total else 0.0


if __name__ == "__main__":
    main()
