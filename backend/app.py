"""
app.py — Flask entry point.
Serves the web frontend + API endpoints.
"""

import os
from flask import Flask, send_from_directory
from flask_cors import CORS
from db_config import init_db
from expense_routes import expense_bp
from user_routes import user_bp

# Frontend folder is one level up from backend
FRONTEND_DIR = os.path.join(os.path.dirname(os.path.abspath(__file__)), '..', 'frontend')
STATIC_DIR   = os.path.join(FRONTEND_DIR, 'static')

app = Flask(__name__, static_folder=STATIC_DIR, static_url_path='/static')
CORS(app)

# ── Register Blueprints ────────────────────────────────────────
app.register_blueprint(expense_bp, url_prefix="/api/expenses")
app.register_blueprint(user_bp,    url_prefix="/api/users")

# ── Serve frontend ─────────────────────────────────────────────
@app.route("/")
def serve_index():
    return send_from_directory(FRONTEND_DIR, 'index.html')

# ── Startup ────────────────────────────────────────────────────
if __name__ == "__main__":
    init_db()
    print(f"✓ Serving frontend from: {os.path.abspath(FRONTEND_DIR)}")
    app.run(debug=True, host="0.0.0.0", port=5000)
