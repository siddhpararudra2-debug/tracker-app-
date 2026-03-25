/* ═══════════════════════════════════════════════════════════
   EXPENSE TRACKER — Frontend Logic
   ═══════════════════════════════════════════════════════════ */

const API = 'http://localhost:5000/api';
const USER_ID = 1;

let allExpenses = [];

// ── Category config ─────────────────────────────────────────
const CATEGORY_CONFIG = {
    Food:          { color: '#10b981', icon: '🍕', cls: 'cat-food' },
    Transport:     { color: '#3b82f6', icon: '🚗', cls: 'cat-transport' },
    Shopping:      { color: '#ec4899', icon: '🛍️', cls: 'cat-shopping' },
    Entertainment: { color: '#8b5cf6', icon: '🎬', cls: 'cat-entertainment' },
    Bills:         { color: '#f59e0b', icon: '📄', cls: 'cat-bills' },
    Health:        { color: '#ef4444', icon: '💊', cls: 'cat-health' },
    Education:     { color: '#06b6d4', icon: '📚', cls: 'cat-education' },
    Other:         { color: '#6366f1', icon: '📦', cls: 'cat-other' },
};

// ═══════════════════════════════════════════════════════════
//  DOM REFERENCES
// ═══════════════════════════════════════════════════════════
const $ = id => document.getElementById(id);

const sidebar       = $('sidebar');
const menuToggle    = $('menuToggle');
const pageTitle     = $('pageTitle');

// Stats
const statTotal     = $('statTotal');
const statCount     = $('statCount');
const statTopCat    = $('statTopCat');
const statAvg       = $('statAvg');

// Dashboard
const categoryBars  = $('categoryBars');
const recentList    = $('recentList');

// Expenses table
const expensesBody  = $('expensesBody');
const searchInput   = $('searchInput');
const filterCategory= $('filterCategory');
const emptyState    = $('emptyState');

// Modal
const modalOverlay  = $('modalOverlay');
const modalTitle    = $('modalTitle');
const expenseForm   = $('expenseForm');
const formExpenseId = $('formExpenseId');
const formTitle     = $('formTitle');
const formAmount    = $('formAmount');
const formCategory  = $('formCategory');
const formDate      = $('formDate');
const formNote      = $('formNote');
const btnSubmit     = $('btnSubmit');

// ═══════════════════════════════════════════════════════════
//  NAVIGATION
// ═══════════════════════════════════════════════════════════
document.querySelectorAll('.nav-item').forEach(item => {
    item.addEventListener('click', e => {
        e.preventDefault();
        const view = item.dataset.view;

        // Update nav active state
        document.querySelectorAll('.nav-item').forEach(n => n.classList.remove('active'));
        item.classList.add('active');

        // Switch view
        document.querySelectorAll('.view').forEach(v => v.classList.remove('active'));
        $(view + 'View').classList.add('active');

        pageTitle.textContent = view === 'dashboard' ? 'Dashboard' : 'Expenses';

        // Close mobile sidebar
        sidebar.classList.remove('open');
    });
});

// Mobile menu toggle
menuToggle.addEventListener('click', () => sidebar.classList.toggle('open'));

// ═══════════════════════════════════════════════════════════
//  MODAL
// ═══════════════════════════════════════════════════════════
function openModal(expense = null) {
    if (expense) {
        modalTitle.textContent = 'Edit Expense';
        btnSubmit.textContent  = 'Update';
        formExpenseId.value    = expense.id;
        formTitle.value        = expense.title;
        formAmount.value       = expense.amount;
        formCategory.value     = expense.category || 'Other';
        formDate.value         = expense.date || '';
        formNote.value         = expense.note || '';
    } else {
        modalTitle.textContent = 'Add Expense';
        btnSubmit.textContent  = 'Save Expense';
        expenseForm.reset();
        formExpenseId.value    = '';
        formDate.value         = new Date().toISOString().split('T')[0];
    }
    modalOverlay.classList.add('open');
    setTimeout(() => formTitle.focus(), 200);
}

function closeModal() {
    modalOverlay.classList.remove('open');
}

$('btnAddExpense').addEventListener('click', () => openModal());
$('modalClose').addEventListener('click', closeModal);
$('btnCancel').addEventListener('click', closeModal);
modalOverlay.addEventListener('click', e => {
    if (e.target === modalOverlay) closeModal();
});
document.addEventListener('keydown', e => {
    if (e.key === 'Escape') closeModal();
});

// ═══════════════════════════════════════════════════════════
//  FORM SUBMIT
// ═══════════════════════════════════════════════════════════
expenseForm.addEventListener('submit', async e => {
    e.preventDefault();

    const body = {
        user_id:  USER_ID,
        title:    formTitle.value.trim(),
        amount:   parseFloat(formAmount.value),
        category: formCategory.value,
        date:     formDate.value,
        note:     formNote.value.trim(),
    };

    const id = formExpenseId.value;

    try {
        if (id) {
            await fetch(`${API}/expenses/update/${id}`, {
                method: 'PUT',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(body),
            });
            showToast('Expense updated!', 'success');
        } else {
            await fetch(`${API}/expenses/add`, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(body),
            });
            showToast('Expense added!', 'success');
        }
        closeModal();
        loadAll();
    } catch (err) {
        showToast('Failed to save expense', 'error');
        console.error(err);
    }
});

// ═══════════════════════════════════════════════════════════
//  DELETE
// ═══════════════════════════════════════════════════════════
async function deleteExpense(id, title) {
    if (!confirm(`Delete "${title}"?`)) return;

    try {
        await fetch(`${API}/expenses/delete/${id}`, { method: 'DELETE' });
        showToast('Expense deleted', 'success');
        loadAll();
    } catch (err) {
        showToast('Failed to delete', 'error');
    }
}

// ═══════════════════════════════════════════════════════════
//  DATA LOADING
// ═══════════════════════════════════════════════════════════
async function loadAll() {
    try {
        const [expRes, sumRes] = await Promise.all([
            fetch(`${API}/expenses/${USER_ID}`),
            fetch(`${API}/expenses/summary/${USER_ID}`),
        ]);
        allExpenses     = await expRes.json();
        const summary   = await sumRes.json();

        renderStats(summary, allExpenses);
        renderCategoryBars(summary.by_category, summary.total);
        renderRecentList(allExpenses.slice(0, 5));
        renderExpensesTable(allExpenses);
    } catch (err) {
        showToast('Failed to load data', 'error');
        console.error(err);
    }
}

// ═══════════════════════════════════════════════════════════
//  RENDER FUNCTIONS
// ═══════════════════════════════════════════════════════════

// ── Stats ────────────────────────────────────────────────
function renderStats(summary, expenses) {
    statTotal.textContent = formatCurrency(summary.total);
    statCount.textContent = expenses.length;

    if (summary.by_category.length > 0) {
        statTopCat.textContent = summary.by_category[0].category || '—';
    } else {
        statTopCat.textContent = '—';
    }

    const avg = expenses.length > 0 ? summary.total / expenses.length : 0;
    statAvg.textContent = formatCurrency(avg);
}

// ── Category Bars ────────────────────────────────────────
function renderCategoryBars(byCategory, total) {
    if (!byCategory || byCategory.length === 0) {
        categoryBars.innerHTML = '<p style="color:var(--text-muted);font-size:0.9rem;">No data yet</p>';
        return;
    }

    categoryBars.innerHTML = byCategory.map(cat => {
        const cfg = CATEGORY_CONFIG[cat.category] || CATEGORY_CONFIG.Other;
        const pct = total > 0 ? (cat.total / total * 100) : 0;
        return `
            <div class="cat-item">
                <div class="cat-header">
                    <span class="cat-name">
                        <span class="cat-dot" style="background:${cfg.color}"></span>
                        ${cat.category || 'Other'}
                    </span>
                    <span class="cat-amount">${formatCurrency(cat.total)}</span>
                </div>
                <div class="cat-bar-track">
                    <div class="cat-bar-fill" style="width:${pct}%;background:${cfg.color}"></div>
                </div>
            </div>
        `;
    }).join('');

    // Animate bars
    setTimeout(() => {
        categoryBars.querySelectorAll('.cat-bar-fill').forEach(bar => {
            bar.style.width = bar.style.width; // trigger reflow
        });
    }, 50);
}

// ── Recent List ──────────────────────────────────────────
function renderRecentList(expenses) {
    if (expenses.length === 0) {
        recentList.innerHTML = '<p style="color:var(--text-muted);font-size:0.9rem;">No expenses yet</p>';
        return;
    }

    recentList.innerHTML = expenses.map(exp => {
        const cfg = CATEGORY_CONFIG[exp.category] || CATEGORY_CONFIG.Other;
        return `
            <div class="recent-item">
                <div class="recent-left">
                    <div class="recent-icon ${cfg.cls}">${cfg.icon}</div>
                    <div class="recent-info">
                        <span class="recent-title">${escapeHtml(exp.title)}</span>
                        <span class="recent-date">${formatDate(exp.date)}</span>
                    </div>
                </div>
                <span class="recent-amount">-${formatCurrency(exp.amount)}</span>
            </div>
        `;
    }).join('');
}

// ── Expenses Table ───────────────────────────────────────
function renderExpensesTable(expenses) {
    const query  = searchInput.value.toLowerCase();
    const catFilter = filterCategory.value;

    let filtered = expenses;
    if (query) {
        filtered = filtered.filter(e =>
            e.title.toLowerCase().includes(query) ||
            (e.note && e.note.toLowerCase().includes(query))
        );
    }
    if (catFilter) {
        filtered = filtered.filter(e => e.category === catFilter);
    }

    if (filtered.length === 0) {
        expensesBody.innerHTML = '';
        emptyState.style.display = 'block';
        $('expensesTable').style.display = 'none';
        return;
    }

    emptyState.style.display = 'none';
    $('expensesTable').style.display = 'table';

    expensesBody.innerHTML = filtered.map(exp => {
        const cfg = CATEGORY_CONFIG[exp.category] || CATEGORY_CONFIG.Other;
        return `
            <tr>
                <td><strong>${escapeHtml(exp.title)}</strong></td>
                <td class="td-amount">${formatCurrency(exp.amount)}</td>
                <td><span class="td-category ${cfg.cls}">${cfg.icon} ${exp.category || 'Other'}</span></td>
                <td>${formatDate(exp.date)}</td>
                <td class="td-note" title="${escapeHtml(exp.note || '')}">${escapeHtml(exp.note || '—')}</td>
                <td>
                    <div class="td-actions">
                        <button class="btn btn-edit btn-sm" onclick='openModal(${JSON.stringify(exp)})'>Edit</button>
                        <button class="btn btn-danger btn-sm" onclick='deleteExpense(${exp.id}, "${escapeHtml(exp.title)}")'>Delete</button>
                    </div>
                </td>
            </tr>
        `;
    }).join('');
}

// Search & filter
searchInput.addEventListener('input', () => renderExpensesTable(allExpenses));
filterCategory.addEventListener('change', () => renderExpensesTable(allExpenses));

// ═══════════════════════════════════════════════════════════
//  UTILITIES
// ═══════════════════════════════════════════════════════════
function formatCurrency(amount) {
    return '₹' + Number(amount).toLocaleString('en-IN', {
        minimumFractionDigits: 0,
        maximumFractionDigits: 0,
    });
}

function formatDate(dateStr) {
    if (!dateStr) return '—';
    const d = new Date(dateStr + 'T00:00:00');
    return d.toLocaleDateString('en-IN', { day: 'numeric', month: 'short', year: 'numeric' });
}

function escapeHtml(text) {
    const div = document.createElement('div');
    div.textContent = text;
    return div.innerHTML;
}

// ── Toast ────────────────────────────────────────────────
function showToast(message, type = 'success') {
    const container = $('toastContainer');
    const toast = document.createElement('div');
    toast.className = `toast ${type}`;
    toast.innerHTML = `${type === 'success' ? '✅' : '❌'} ${message}`;
    container.appendChild(toast);
    setTimeout(() => toast.remove(), 3000);
}

// ═══════════════════════════════════════════════════════════
//  INIT
// ═══════════════════════════════════════════════════════════
loadAll();
