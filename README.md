# Expense Tracker — Full Stack Solution 💸

A premium, full-stack expense tracking application featuring an Android (Java) client, a Python Flask backend (SQLite), and a modern web dashboard.

---

## ⚡ Quick Start

### 1. Backend & Web Frontend (Flask)
The backend serves both the JSON API for Android and the modern web dashboard.

```bash
# Navigate to backend folder
cd backend

# Install dependencies
python -m pip install -r requirements.txt

# Run the server
python app.py
```
- **Web Dashboard:** [http://localhost:5000](http://localhost:5000)
- **API Base URL:** `http://localhost:5000/api`

### 2. Android App (Java)
1. Open the `/android` folder in **Android Studio**.
2. Sync Gradle.
3. Run on an emulator (standard `10.0.2.2` address is used for API communication).

### 3. Database
- **Current Integration:** Uses **SQLite** (`backend/expense_tracker.db`) for zero-install portability.
- **MySQL Option:** The original schema is available in `database/schema.sql` if you wish to swap back to MySQL.

---

## 🏗️ Architecture

- **Android Client:** Native Java app using `RecyclerView`, `ConstraintLayout`, and `HttpURLConnection` for clean, lightweight networking.
- **Flask Backend:** RESTful API with modular Blueprints for `expenses` and `users`.
- **Web Dashboard:** A high-end dark-themed UI built with Glassmorphism and CSS variables, providing real-time stats and category spending analysis.
- **Data Layer:** SQLite for immediate local testing, with logic structured for easy MySQL/PostgreSQL migration.

---

## 🔥 Features
- **Dashboard Overview:** Real-time stats for total spending, transaction count, and average spend per item.
- **Category Analysis:** Dynamic spending breakdown bars for Food, Transport, Shopping, etc.
- **Full CRUD:** Add, Edit, and Delete expenses from either the Android app or the web dashboard.
- **Search & Filter:** Find specifically what you're looking for with built-in search and category filtering.
- **Premium UI:** Smooth transitions, responsive grids, and a consistent "dark mode" aesthetic across web and mobile.

---

## 📝 Roadmap & Security Notes
- [ ] **Auth:** Implement JWT (JSON Web Tokens) for production-grade security.
- [ ] **Hashing:** Current skeleton uses plaintext passwords (marked with `TODO: bcrypt`).
- [ ] **Charts:** Add data visualization libraries (like Chart.js) for more complex analytics.

---
*Created as a full-stack skeleton by Antigravity.*
