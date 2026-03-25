"""
db_config.py — SQLite connection helper + table initializer.
Uses SQLite so the backend runs with zero external dependencies.
"""

import sqlite3
import os

# Database file lives next to app.py
DB_PATH = os.path.join(os.path.dirname(os.path.abspath(__file__)), "expense_tracker.db")


def get_connection():
    """Return a fresh SQLite connection with row_factory for dict-like access."""
    conn = sqlite3.connect(DB_PATH)
    conn.row_factory = sqlite3.Row  # allows row["column_name"] access
    conn.execute("PRAGMA foreign_keys = ON")
    return conn


def init_db():
    """Create tables if they don't exist and seed sample data."""
    conn = sqlite3.connect(DB_PATH)
    cursor = conn.cursor()

    cursor.execute("""
        CREATE TABLE IF NOT EXISTS users (
            id       INTEGER PRIMARY KEY AUTOINCREMENT,
            name     TEXT    NOT NULL,
            email    TEXT    NOT NULL UNIQUE,
            password TEXT    NOT NULL
        )
    """)

    cursor.execute("""
        CREATE TABLE IF NOT EXISTS categories (
            id   INTEGER PRIMARY KEY AUTOINCREMENT,
            name TEXT NOT NULL UNIQUE
        )
    """)

    cursor.execute("""
        CREATE TABLE IF NOT EXISTS expenses (
            id        INTEGER PRIMARY KEY AUTOINCREMENT,
            user_id   INTEGER NOT NULL,
            title     TEXT    NOT NULL,
            amount    REAL    NOT NULL,
            category  TEXT,
            date      TEXT,
            note      TEXT,
            FOREIGN KEY (user_id) REFERENCES users(id)
                ON DELETE CASCADE
        )
    """)

    # Seed categories if table is empty
    cursor.execute("SELECT COUNT(*) FROM categories")
    if cursor.fetchone()[0] == 0:
        categories = ['Food', 'Transport', 'Shopping', 'Entertainment',
                       'Bills', 'Health', 'Education', 'Other']
        cursor.executemany("INSERT INTO categories (name) VALUES (?)",
                           [(c,) for c in categories])

    # Seed a test user if table is empty
    cursor.execute("SELECT COUNT(*) FROM users")
    if cursor.fetchone()[0] == 0:
        cursor.execute(
            "INSERT INTO users (name, email, password) VALUES (?, ?, ?)",
            ('Test User', 'test@example.com', 'password123')
        )

    # Seed sample expenses if table is empty
    cursor.execute("SELECT COUNT(*) FROM expenses")
    if cursor.fetchone()[0] == 0:
        sample_expenses = [
            (1, 'Grocery shopping',    850.00, 'Food',          '2026-03-20', 'Weekly groceries from BigBasket'),
            (1, 'Uber to office',      250.00, 'Transport',     '2026-03-21', 'Morning commute'),
            (1, 'Netflix subscription', 649.00, 'Entertainment', '2026-03-01', 'Monthly plan'),
            (1, 'Electricity bill',   1200.00, 'Bills',         '2026-03-15', 'March bill'),
            (1, 'Pharmacy',            320.00, 'Health',        '2026-03-18', 'Cold medicine'),
        ]
        cursor.executemany(
            "INSERT INTO expenses (user_id, title, amount, category, date, note) VALUES (?, ?, ?, ?, ?, ?)",
            sample_expenses
        )

    conn.commit()
    conn.close()
    print("✓ SQLite database initialized:", DB_PATH)
