"""
Shared MySQL connection helper for all reporting / visualization scripts.

Every script under reports/lab10 and reports/lab11 imports `get_connection`
from this module — connection details live here in one place only.

>>> Credentials are read from environment variables so this file is safe
>>> to commit. Set them before running the scripts:
>>>
>>>     PowerShell:   $env:CMS_DB_PASSWORD = "your_password"
>>>     bash:         export CMS_DB_PASSWORD="your_password"
>>>
>>> Or temporarily edit the defaults below for local-only development.
>>> These values must match backend/src/main/resources/application.properties.
"""

import os

import mysql.connector
from mysql.connector import MySQLConnection


# ---------------------------------------------------------------------------
# Pulled from environment first, falling back to localhost defaults.
# DO NOT hard-code a real password here — set CMS_DB_PASSWORD instead.
# ---------------------------------------------------------------------------
DB_CONFIG = {
    "host":     os.environ.get("CMS_DB_HOST",     "localhost"),
    "port":     int(os.environ.get("CMS_DB_PORT", "3306")),
    "user":     os.environ.get("CMS_DB_USER",     "root"),
    "password": os.environ.get("CMS_DB_PASSWORD", "root"),
    "database": os.environ.get("CMS_DB_DATABASE", "customer_management_db"),
}


def get_connection() -> MySQLConnection:
    """Open and return a fresh MySQL connection.

    Callers are expected to close the connection themselves
    (use try / finally or `with` semantics if wrapped).
    """
    return mysql.connector.connect(**DB_CONFIG)


if __name__ == "__main__":
    # Tiny smoke test — `python db_config.py` prints whether the connection works.
    try:
        conn = get_connection()
        cur = conn.cursor()
        cur.execute("SELECT DATABASE(), VERSION();")
        db_name, version = cur.fetchone()
        print(f"OK — connected to {db_name} (MySQL {version})")
        cur.close()
        conn.close()
    except Exception as ex:
        print(f"FAILED to connect: {ex}")
        print("Tip: set CMS_DB_PASSWORD (and CMS_DB_USER if not 'root') and try again.")
