# Reports & Visualizations — Lab 10 / Lab 11

Standalone Python scripts that read the detailed customer model from
MySQL and produce CSV reports (Lab 10) or PNG charts (Lab 11).

These scripts assume the detailed tables (`customer_details`,
`customer_name`, `customer_address`, `customer_proof_of_id`,
`customer_contact_information`, `customer_identification`,
`customer_classification`) are populated.

> Run the backend's `POST /api/detailed/generate?count=500` first
> (Pass B's generator) so the tables have realistic data before
> running these scripts.

## Layout

```
reports/
├── requirements.txt
├── db_config.py
├── README.md
├── lab10/
│   ├── report_language_agegroup.py    → output/language_agegroup.csv
│   ├── report_gender_ratio.py         → output/gender_ratio.csv
│   ├── report_language_by_country.py  → output/language_by_country.csv
│   └── output/
└── lab11/
    ├── chart_address_types.py         → output/address_types.png
    ├── chart_active_vs_expired.py     → output/active_vs_expired.png
    ├── chart_preferred_languages.py   → output/preferred_languages.png
    └── output/
```

## Setup

1. Create a virtual environment (recommended):

   ```bash
   python -m venv .venv
   # Windows
   .venv\Scripts\activate
   # macOS / Linux
   source .venv/bin/activate
   ```

2. Install dependencies:

   ```bash
   pip install -r requirements.txt
   ```

3. Edit `db_config.py` and set your MySQL credentials.
   These should mirror the values in
   `backend/src/main/resources/application.properties`.

4. Quick connection check:

   ```bash
   python db_config.py
   ```

## Running the reports

```bash
# Lab 10 — CSV reports
python lab10/report_language_agegroup.py
python lab10/report_gender_ratio.py
python lab10/report_language_by_country.py

# Lab 11 — Charts
python lab11/chart_address_types.py
python lab11/chart_active_vs_expired.py
python lab11/chart_preferred_languages.py
```

Each script prints the absolute path of the file it wrote so you can
open it directly.

## Column-name notes

The lab manual uses display names like `CustomerAddressType`,
`CustomerPreferredLanguage`, `EndDate`, etc. The actual schema uses:

| Manual wording                | Real column                          |
| ----------------------------- | ------------------------------------ |
| `CustomerAddressType`         | `customer_address.address_component_type` |
| `CustomerPreferredLanguage`   | `customer_details.preferred_language`     |
| `CustomerCountry` / `Country` | `customer_details.country_of_origin`      |
| `CustomerGender`              | `customer_details.gender`                 |
| `CustomerDOB`                 | `customer_details.dob`                    |
| `EndDate`                     | `customer_contact_information.end_date`   |

The scripts use the **real** column names.

## Age-group buckets

`report_language_agegroup.py` and any age-based reporting use:

```
18–25, 26–35, 36–50, 51–65, 65+
```

The age is computed from `dob` against today's date.
