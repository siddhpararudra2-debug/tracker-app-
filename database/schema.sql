-- ============================================================
-- schema.sql — Expense Tracker Database
-- Run this in MySQL Workbench before starting the Flask server.
-- ============================================================

CREATE DATABASE IF NOT EXISTS expense_tracker_db;
USE expense_tracker_db;

-- ── Users table ──────────────────────────────────────────────

CREATE TABLE IF NOT EXISTS users (
    id       INT AUTO_INCREMENT PRIMARY KEY,
    name     VARCHAR(100)  NOT NULL,
    email    VARCHAR(150)  NOT NULL UNIQUE,
    password VARCHAR(255)  NOT NULL
);

-- ── Categories table ─────────────────────────────────────────

CREATE TABLE IF NOT EXISTS categories (
    id   INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE
);

-- ── Expenses table ───────────────────────────────────────────

CREATE TABLE IF NOT EXISTS expenses (
    id        INT AUTO_INCREMENT PRIMARY KEY,
    user_id   INT            NOT NULL,
    title     VARCHAR(200)   NOT NULL,
    amount    DECIMAL(10,2)  NOT NULL,
    category  VARCHAR(50),
    date      DATE,
    note      TEXT,
    FOREIGN KEY (user_id) REFERENCES users(id)
        ON DELETE CASCADE
);

-- ── Sample data ──────────────────────────────────────────────

INSERT INTO categories (name) VALUES
    ('Food'),
    ('Transport'),
    ('Shopping'),
    ('Entertainment'),
    ('Bills'),
    ('Health'),
    ('Education'),
    ('Other');

-- ⚠️ Plaintext password — use bcrypt in production!
INSERT INTO users (name, email, password) VALUES
    ('Test User', 'test@example.com', 'password123');

INSERT INTO expenses (user_id, title, amount, category, date, note) VALUES
    (1, 'Grocery shopping',   850.00, 'Food',      '2026-03-20', 'Weekly groceries from BigBasket'),
    (1, 'Uber to office',     250.00, 'Transport',  '2026-03-21', 'Morning commute'),
    (1, 'Netflix subscription', 649.00, 'Entertainment', '2026-03-01', 'Monthly plan'),
    (1, 'Electricity bill',  1200.00, 'Bills',      '2026-03-15', 'March bill'),
    (1, 'Pharmacy',           320.00, 'Health',     '2026-03-18', 'Cold medicine');
