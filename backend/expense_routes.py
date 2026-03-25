"""
expense_routes.py — Full CRUD for expenses (SQLite version).

Endpoints:
  GET    /api/expenses/<user_id>          → list all expenses for a user
  POST   /api/expenses/add                → add a new expense
  PUT    /api/expenses/update/<id>        → update an expense
  DELETE /api/expenses/delete/<id>        → delete an expense
  GET    /api/expenses/summary/<user_id>  → spending summary
"""

from flask import Blueprint, request, jsonify
from db_config import get_connection

expense_bp = Blueprint("expenses", __name__)


# ── GET all expenses for a user ────────────────────────────────
@expense_bp.route("/<int:user_id>", methods=["GET"])
def get_expenses(user_id):
    conn = get_connection()
    cursor = conn.execute(
        "SELECT * FROM expenses WHERE user_id = ? ORDER BY date DESC",
        (user_id,)
    )
    rows = [dict(row) for row in cursor.fetchall()]
    conn.close()
    return jsonify(rows), 200


# ── POST add a new expense ─────────────────────────────────────
@expense_bp.route("/add", methods=["POST"])
def add_expense():
    data = request.get_json()

    required = ["user_id", "title", "amount"]
    for field in required:
        if field not in data:
            return jsonify({"error": f"Missing field: {field}"}), 400

    conn = get_connection()
    cursor = conn.execute(
        """INSERT INTO expenses (user_id, title, amount, category, date, note)
           VALUES (?, ?, ?, ?, ?, ?)""",
        (
            data["user_id"],
            data["title"],
            data["amount"],
            data.get("category", "Other"),
            data.get("date"),
            data.get("note", "")
        )
    )
    conn.commit()
    new_id = cursor.lastrowid
    conn.close()
    return jsonify({"message": "Expense added", "id": new_id}), 201


# ── PUT update an expense ──────────────────────────────────────
@expense_bp.route("/update/<int:expense_id>", methods=["PUT"])
def update_expense(expense_id):
    data = request.get_json()

    conn = get_connection()
    cursor = conn.execute(
        """UPDATE expenses
           SET title    = ?,
               amount   = ?,
               category = ?,
               date     = ?,
               note     = ?
           WHERE id = ?""",
        (
            data.get("title"),
            data.get("amount"),
            data.get("category"),
            data.get("date"),
            data.get("note"),
            expense_id
        )
    )
    conn.commit()
    affected = cursor.rowcount
    conn.close()

    if affected == 0:
        return jsonify({"error": "Expense not found"}), 404
    return jsonify({"message": "Expense updated"}), 200


# ── DELETE an expense ──────────────────────────────────────────
@expense_bp.route("/delete/<int:expense_id>", methods=["DELETE"])
def delete_expense(expense_id):
    conn = get_connection()
    cursor = conn.execute("DELETE FROM expenses WHERE id = ?", (expense_id,))
    conn.commit()
    affected = cursor.rowcount
    conn.close()

    if affected == 0:
        return jsonify({"error": "Expense not found"}), 404
    return jsonify({"message": "Expense deleted"}), 200


# ── GET spending summary ───────────────────────────────────────
@expense_bp.route("/summary/<int:user_id>", methods=["GET"])
def get_summary(user_id):
    conn = get_connection()

    # Total spending
    row = conn.execute(
        "SELECT COALESCE(SUM(amount), 0) AS total FROM expenses WHERE user_id = ?",
        (user_id,)
    ).fetchone()
    total = row["total"]

    # Per-category breakdown
    rows = conn.execute(
        """SELECT category, SUM(amount) AS total
           FROM expenses
           WHERE user_id = ?
           GROUP BY category
           ORDER BY total DESC""",
        (user_id,)
    ).fetchall()
    by_category = [dict(r) for r in rows]

    conn.close()
    return jsonify({
        "user_id":     user_id,
        "total":       float(total),
        "by_category": by_category
    }), 200
