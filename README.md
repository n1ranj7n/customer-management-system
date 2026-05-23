# Customer Management System

A fintech-lab Customer Management System with a Spring Boot backend, an Angular frontend, MySQL persistence, and Python reporting / visualization scripts.

**Author:** Niranjan Subash · <subash.niranjan@gmail.com>
**Course:** MIT Fintech Lab — Customer Management module

## Stack

- **Backend:** Spring Boot 3.3.x, Java 17, Maven, Spring Web, Spring Data JPA, Spring Validation, MySQL Driver, Lombok, Datafaker (`net.datafaker:datafaker`)
- **Frontend:** Angular 21 (standalone components, signals, lazy-loaded routes, reactive forms)
- **Database:** MySQL 8 — schema `customer_management_db`
- **Reporting:** Python 3.12, `mysql-connector-python`, `pandas`, `matplotlib` (Lab 10 CSVs + Lab 11 charts)

## Project Layout

```
project-root/
├── backend/        Spring Boot Maven project (com.mit.cms)
├── frontend/       Angular project
├── db/             schema.sql, schema_detailed.sql, seed.sql, seed_detailed.sql
├── reports/        Python scripts — Lab 10 CSVs + Lab 11 charts
├── docs/           Screenshots referenced from this README
├── .gitignore
└── README.md
```

## Prerequisites

- Java 17+
- Maven 3.9+
- Node.js 18+ and npm
- MySQL 8 running locally on port 3306

## 0. Configure credentials (first-time only)

Both the backend and the Python reports need your MySQL password. To keep secrets out of git:

**Backend** — copy the template and edit your password:

```powershell
cd backend\src\main\resources
copy application.properties.example application.properties
# then open application.properties and set spring.datasource.password
```

`application.properties` is git-ignored so your password never leaves your machine. Only `application.properties.example` is committed.

**Python reports** — set an environment variable (recommended) or temporarily edit `reports/db_config.py`:

```powershell
$env:CMS_DB_PASSWORD = "your_mysql_password"
```

For bash / zsh: `export CMS_DB_PASSWORD="your_mysql_password"`.

## 1. Database setup

Open a MySQL client and run the schema script (it creates the database):

```bash
mysql -u root -p < db/schema.sql
```

Optional — load ~20 sample rows as fallback:

```bash
mysql -u root -p < db/seed.sql
```

> The backend is also configured with `createDatabaseIfNotExist=true` and `spring.jpa.hibernate.ddl-auto=update`, so it will create/update the table automatically on first run.

> ⚠️ The default credentials are `root` / `root`. Edit `backend/src/main/resources/application.properties` to match your local MySQL credentials.

## 2. Run the backend

```bash
cd backend
mvn spring-boot:run
```

Runs at `http://localhost:8080`. CORS allows `http://localhost:4200` on `/api/**`.

### Endpoints

| Method | URL | Description |
| --- | --- | --- |
| GET    | `/api/customers` | Paginated + filterable list. Query: `page`, `size`, `sortBy`, `direction`, `name`, `country`, `status`, `customerType` |
| GET    | `/api/customers/{id}` | Single customer (404 if missing) |
| POST   | `/api/customers` | Create (validated, 201 on success) |
| PUT    | `/api/customers/{id}` | Update (404 if missing) |
| DELETE | `/api/customers/{id}` | Delete (204 on success) |
| POST   | `/api/customers/generate?count=500` | Bulk-create N realistic customers via Datafaker. Default 500, capped at 2000 |

Generate 500 customers from the command line:

```bash
curl -X POST "http://localhost:8080/api/customers/generate?count=500"
```

## 3. Run the frontend

```bash
cd frontend
npm install
npm start
```

Runs at `http://localhost:4200`. The UI hits the backend at `http://localhost:8080`.

## Testing the full flow

1. Start MySQL.
2. Start the backend: `cd backend && mvn spring-boot:run`.
3. Start the frontend: `cd frontend && npm start`.
4. Open `http://localhost:4200`.
5. Click **⚡ Generate 500** in the top-right of the Customers screen.
6. Try the filter bar (name / country / status / type) and the pagination at the bottom.
7. Use **+ New Customer** to create one; use the row actions (✎ / ✕) to edit or delete.

## Theming

All theme variables live in [`frontend/src/styles.css`](frontend/src/styles.css). To flip to a dark neon theme, see the comment block at the top of that file — change `--bg`, `--surface`, `--text`, and swap drop-shadows for glows. Accent vars stay the same.

## Detailed multi-table model (`/api/detailed/**`)

A second, separate customer model lives alongside the flat `customer` table. The flat table stays as the simple CRUD demo; the detailed model is what bulk generation and downstream Python reports will target.

### Tables (DDL in `db/schema_detailed.sql`)

| Table | Role |
| --- | --- |
| `customer_classification` | Lookup master for all "types" (CUSTOMER_TYPE, ID_TYPE, ADDRESS_TYPE, NAME_TYPE, GENDER, …) |
| `customer_details` | Core customer record — PK `customer_number` |
| `customer_name` | Name components (FIRST_NAME / MIDDLE_NAME / LAST_NAME …) |
| `customer_identification` | Internal / external IDs |
| `customer_proof_of_id` | AADHAR / PASSPORT / DRIVING_LICENSE with validity window |
| `customer_contact_information` | EMAIL / PHONE with validity window |
| `customer_address` | Address components (FIRST_LINE / CITY / STATE / COUNTRY / PINCODE) |

All child tables FK `customer_number` → `customer_details(customer_number)` with `ON DELETE CASCADE`.

### Audit-column deviation (intentional)

This model deviates from the lab's OFSAA sample:

- Each table carries a **single `created_at`** column only.
- `host_ts`, `ws_id`, `uuid`, `acpt_ts` are **not** modelled.
- Rows are **updated/deleted in place** — there is no insert-only history and no versioning column.

This is a pragmatic simplification chosen up-front for the lab demo; the flat-table `customer` follows the same rule.

### Endpoints (under `/api/detailed`)

Each resource exposes standard CRUD; child resources additionally expose `GET /by-customer/{customerNumber}`.

| Resource | Path |
| --- | --- |
| Customer Classification | `/customer-classification` |
| Customer Details        | `/customer-details` |
| Customer Name           | `/customer-name`           (+ `/by-customer/{n}`) |
| Customer Identification | `/customer-identification` (+ `/by-customer/{n}`) |
| Customer Proof of ID    | `/customer-proof-of-id`    (+ `/by-customer/{n}`) |
| Customer Contact Info   | `/customer-contact-information` (+ `/by-customer/{n}`) |
| Customer Address        | `/customer-address`        (+ `/by-customer/{n}`) |

Apply the schema:

```bash
mysql -u root -p < db/schema_detailed.sql
```

(or just let `ddl-auto=update` create the tables on first boot — the seed rows for `customer_classification` will still need the SQL file.)

## Reports & Visualizations (Lab 10 + Lab 11)

Python scripts under `reports/` read from the populated detailed tables and emit CSVs (Lab 10) and PNG charts (Lab 11).

| Lab | Script | Output |
| --- | --- | --- |
| 10  | `reports/lab10/report_language_agegroup.py`   | `lab10/output/language_agegroup.csv` |
| 10  | `reports/lab10/report_gender_ratio.py`        | `lab10/output/gender_ratio.csv` |
| 10  | `reports/lab10/report_language_by_country.py` | `lab10/output/language_by_country.csv` (+ pivot) |
| 11  | `reports/lab11/chart_address_types.py`        | `lab11/output/address_types.png` |
| 11  | `reports/lab11/chart_active_vs_expired.py`    | `lab11/output/active_vs_expired.png` |
| 11  | `reports/lab11/chart_preferred_languages.py`  | `lab11/output/preferred_languages.png` |

Setup (one-time):

```bash
cd reports
python -m venv .venv
.venv\Scripts\activate          # Windows
# source .venv/bin/activate     # macOS / Linux
python -m pip install -r requirements.txt
python db_config.py             # smoke test the DB connection
```

Then run the six scripts. Each prints the absolute path of the file it wrote. Generated CSVs and PNGs are git-ignored — commit only the scripts.

> Run Pass B's generator first (`POST /api/detailed/generate?count=500`) so the detailed tables have realistic data before running the reports.

## Screenshots

Screenshots live in `docs/` and are referenced inline so reviewers see the working app without booting it.

| | |
| --- | --- |
| Customers list (flat) | ![flat list](docs/01-flat-list.png) |
| Detailed dashboard | ![detailed dashboard](docs/02-detailed-landing.png) |
| Detailed customer list | ![detailed list](docs/03-detailed-list.png) |
| Detailed customer detail view | ![detail view](docs/04-detailed-view.png) |
| Lab 11 — Address types chart | ![address types](docs/05-address-types.png) |
| Lab 11 — Active vs expired chart | ![active vs expired](docs/06-active-vs-expired.png) |
| Lab 11 — Preferred languages chart | ![preferred languages](docs/07-preferred-languages.png) |

If you're submitting this as lab work, drop the PNGs into `docs/` using the filenames above — the README will pick them up automatically.

## Deployment

Azure hosting is a later step and is **not configured here**.
