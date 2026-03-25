"""
user_routes.py — Register & Login endpoints (SQLite version).

Endpoints:
  POST /api/users/register  → create a new user
  POST /api/users/login     → authenticate and return user info
"""

from flask import Blueprint, request, jsonify
from db_config import get_connection

# TODO: Add bcrypt password hashing
# import bcrypt

user_bp = Blueprint("users", __name__)


# ── POST Register ──────────────────────────────────────────────
@user_bp.route("/register", methods=["POST"])
def register():
    data = request.get_json()

    required = ["name", "email", "password"]
    for field in required:
        if field not in data:
            return jsonify({"error": f"Missing field: {field}"}), 400

    # TODO: Hash the password with bcrypt before storing
    plain_password = data["password"]  # ⚠️ plaintext — add hashing!

    conn = get_connection()
    try:
        cursor = conn.execute(
            "INSERT INTO users (name, email, password) VALUES (?, ?, ?)",
            (data["name"], data["email"], plain_password)
        )
        conn.commit()
        new_id = cursor.lastrowid
    except Exception as e:
        conn.rollback()
        conn.close()
        if "UNIQUE" in str(e):
            return jsonify({"error": "Email already registered"}), 409
        return jsonify({"error": str(e)}), 500

    conn.close()
    return jsonify({
        "message": "Registration successful",
        "user_id": new_id
    }), 201


# ── POST Login ─────────────────────────────────────────────────
@user_bp.route("/login", methods=["POST"])
def login():
    data = request.get_json()

    if "email" not in data or "password" not in data:
        return jsonify({"error": "Email and password are required"}), 400

    conn = get_connection()
    row = conn.execute(
        "SELECT * FROM users WHERE email = ?",
        (data["email"],)
    ).fetchone()
    conn.close()

    if not row:
        return jsonify({"error": "User not found"}), 404

    user = dict(row)

    # TODO: Compare with bcrypt
    if data["password"] != user["password"]:
        return jsonify({"error": "Invalid password"}), 401

    # TODO: Return a JWT token instead of user data
    return jsonify({
        "message": "Login successful",
        "user": {
            "id":    user["id"],
            "name":  user["name"],
            "email": user["email"]
        }
    }), 200
