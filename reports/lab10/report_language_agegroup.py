"""
Lab 10 — Language × Age-group distribution.

Reads `customer_details` and groups customers by their
`preferred_language` and a 5-bucket age range computed from `dob`.

Output: lab10/output/language_agegroup.csv
"""

import os
import sys
from datetime import date
from pathlib import Path

import pandas as pd

# Make `from db_config import get_connection` work when run from anywhere.
HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE.parent))

from db_config import get_connection  # noqa: E402


# ---- Age bucketing -----------------------------------------------------------
AGE_BUCKETS = ["18-25", "26-35", "36-50", "51-65", "65+"]


def bucket_age(age: int | None) -> str:
    """Return the bucket label for an integer age, or 'Unknown' for None."""
    if age is None:
        return "Unknown"
    if age < 18:
        return "Under 18"
    if age <= 25:
        return "18-25"
    if age <= 35:
        return "26-35"
    if age <= 50:
        return "36-50"
    if age <= 65:
        return "51-65"
    return "65+"


def years_between(birth: date | None, today: date) -> int | None:
    if birth is None:
        return None
    # Standard age calc: subtract 1 if birthday hasn't happened yet this year.
    return today.year - birth.year - ((today.month, today.day) < (birth.month, birth.day))


# ---- Main --------------------------------------------------------------------
def main() -> None:
    query = """
        SELECT preferred_language, dob
        FROM customer_details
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
        print("No data in customer_details — run the generator first "
              "(POST /api/detailed/generate?count=500). Nothing written.")
        return

    df = pd.DataFrame(rows)
    today = date.today()

    # Compute age and bucket.
    df["age"] = df["dob"].apply(lambda d: years_between(d, today))
    df["age_group"] = df["age"].apply(bucket_age)

    # Replace NULL languages with a clear label so they don't get dropped.
    df["preferred_language"] = df["preferred_language"].fillna("Unknown")

    # Count per (language, age_group).
    grouped = (
        df.groupby(["preferred_language", "age_group"])
          .size()
          .reset_index(name="count")
    )

    # Sort: languages alphabetically, then age groups in canonical order.
    canonical_order = ["Under 18"] + AGE_BUCKETS + ["Unknown"]
    grouped["age_group"] = pd.Categorical(
        grouped["age_group"], categories=canonical_order, ordered=True
    )
    grouped = grouped.sort_values(["preferred_language", "age_group"]).reset_index(drop=True)

    # Write the CSV.
    out_dir = HERE / "output"
    out_dir.mkdir(parents=True, exist_ok=True)
    out_path = out_dir / "language_agegroup.csv"
    grouped.to_csv(out_path, index=False)

    print(f"OK — wrote {len(grouped)} rows to {out_path}")


if __name__ == "__main__":
    main()
