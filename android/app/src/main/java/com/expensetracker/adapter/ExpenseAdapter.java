package com.expensetracker.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.expensetracker.R;
import com.expensetracker.model.Expense;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * RecyclerView adapter for displaying expenses in a list.
 * Provides {@code onItemClick} and {@code onDeleteClick} callbacks.
 */
public class ExpenseAdapter extends RecyclerView.Adapter<ExpenseAdapter.ViewHolder> {

    // ── Listener interfaces ───────────────────────────────────

    public interface OnItemClickListener {
        void onItemClick(Expense expense);
    }

    public interface OnDeleteClickListener {
        void onDeleteClick(Expense expense, int position);
    }

    // ── Fields ────────────────────────────────────────────────

    private List<Expense> expenses = new ArrayList<>();
    private OnItemClickListener itemClickListener;
    private OnDeleteClickListener deleteClickListener;

    // ── Public setters ────────────────────────────────────────

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.itemClickListener = listener;
    }

    public void setOnDeleteClickListener(OnDeleteClickListener listener) {
        this.deleteClickListener = listener;
    }

    /** Replace current data and refresh the list. */
    public void updateList(List<Expense> newExpenses) {
        this.expenses = newExpenses != null ? newExpenses : new ArrayList<>();
        notifyDataSetChanged();
    }

    // ── Adapter overrides ─────────────────────────────────────

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_expense, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Expense expense = expenses.get(position);

        holder.tvTitle.setText(expense.getTitle());
        holder.tvAmount.setText(String.format(Locale.getDefault(), "₹%.2f", expense.getAmount()));
        holder.tvCategory.setText(expense.getCategory());
        holder.tvDate.setText(expense.getDate());

        // Item click → open edit screen
        holder.itemView.setOnClickListener(v -> {
            if (itemClickListener != null) itemClickListener.onItemClick(expense);
        });

        // Delete button
        holder.btnDelete.setOnClickListener(v -> {
            if (deleteClickListener != null) deleteClickListener.onDeleteClick(expense, position);
        });
    }

    @Override
    public int getItemCount() {
        return expenses.size();
    }

    // ── ViewHolder ────────────────────────────────────────────

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvAmount, tvCategory, tvDate;
        ImageButton btnDelete;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle    = itemView.findViewById(R.id.tvExpenseTitle);
            tvAmount   = itemView.findViewById(R.id.tvExpenseAmount);
            tvCategory = itemView.findViewById(R.id.tvExpenseCategory);
            tvDate     = itemView.findViewById(R.id.tvExpenseDate);
            btnDelete  = itemView.findViewById(R.id.btnDeleteExpense);
        }
    }
}
