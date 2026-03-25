package com.expensetracker;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.expensetracker.adapter.ExpenseAdapter;
import com.expensetracker.model.Expense;
import com.expensetracker.network.ApiClient;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/**
 * Main screen — displays a RecyclerView of expenses fetched from the Flask API.
 * Tap an item → edit it (AddExpenseActivity).
 * FAB  → add a new expense.
 */
public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MainActivity";
    private static final int USER_ID = 1;  // TODO: replace with real auth

    private RecyclerView recyclerView;
    private ExpenseAdapter adapter;
    private FloatingActionButton fabAdd;

    // ── Lifecycle ─────────────────────────────────────────────

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        recyclerView = findViewById(R.id.recyclerExpenses);
        fabAdd       = findViewById(R.id.fabAddExpense);

        // Setup RecyclerView
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ExpenseAdapter();

        adapter.setOnItemClickListener(expense -> {
            Intent intent = new Intent(MainActivity.this, AddExpenseActivity.class);
            intent.putExtra("expense_id", expense.getId());
            intent.putExtra("title",      expense.getTitle());
            intent.putExtra("amount",     expense.getAmount());
            intent.putExtra("category",   expense.getCategory());
            intent.putExtra("date",       expense.getDate());
            intent.putExtra("note",       expense.getNote());
            startActivity(intent);
        });

        adapter.setOnDeleteClickListener((expense, position) -> {
            new AlertDialog.Builder(this)
                    .setTitle("Delete Expense")
                    .setMessage("Are you sure you want to delete \"" + expense.getTitle() + "\"?")
                    .setPositiveButton("Delete", (dialog, which) -> deleteExpense(expense.getId()))
                    .setNegativeButton("Cancel", null)
                    .show();
        });

        recyclerView.setAdapter(adapter);

        // FAB → open Add screen
        fabAdd.setOnClickListener(v -> {
            startActivity(new Intent(this, AddExpenseActivity.class));
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadExpenses();
    }

    // ── API calls ─────────────────────────────────────────────

    private void loadExpenses() {
        ApiClient.getExpenses(USER_ID, new ApiClient.ApiCallback() {
            @Override
            public void onSuccess(String responseBody) {
                try {
                    // TODO: Parse JSON and update adapter
                    JSONArray jsonArray = new JSONArray(responseBody);
                    List<Expense> list = new ArrayList<>();
                    for (int i = 0; i < jsonArray.length(); i++) {
                        JSONObject obj = jsonArray.getJSONObject(i);
                        Expense e = new Expense();
                        e.setId(obj.getInt("id"));
                        e.setUserId(obj.optInt("user_id", USER_ID));
                        e.setTitle(obj.getString("title"));
                        e.setAmount(obj.getDouble("amount"));
                        e.setCategory(obj.optString("category", ""));
                        e.setDate(obj.optString("date", ""));
                        e.setNote(obj.optString("note", ""));
                        list.add(e);
                    }
                    runOnUiThread(() -> adapter.updateList(list));
                } catch (Exception e) {
                    Log.e(TAG, "JSON parse error", e);
                }
            }

            @Override
            public void onError(String errorMessage) {
                Log.e(TAG, "loadExpenses failed: " + errorMessage);
                runOnUiThread(() ->
                        Toast.makeText(MainActivity.this,
                                "Failed to load expenses", Toast.LENGTH_SHORT).show());
            }
        });
    }

    private void deleteExpense(int expenseId) {
        ApiClient.deleteExpense(expenseId, new ApiClient.ApiCallback() {
            @Override
            public void onSuccess(String responseBody) {
                runOnUiThread(() -> {
                    Toast.makeText(MainActivity.this,
                            "Expense deleted", Toast.LENGTH_SHORT).show();
                    loadExpenses();  // refresh
                });
            }

            @Override
            public void onError(String errorMessage) {
                Log.e(TAG, "deleteExpense failed: " + errorMessage);
                runOnUiThread(() ->
                        Toast.makeText(MainActivity.this,
                                "Delete failed", Toast.LENGTH_SHORT).show());
            }
        });
    }
}
