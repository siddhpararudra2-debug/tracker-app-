package com.expensetracker;

import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.expensetracker.network.ApiClient;

import org.json.JSONObject;

/**
 * Add / Edit expense screen.
 * Uses ConstraintLayout with Material-style fields.
 *
 * If the intent carries an {@code expense_id} extra the form opens in
 * <b>edit mode</b>; otherwise it opens in <b>add mode</b>.
 */
public class AddExpenseActivity extends AppCompatActivity {

    private static final String TAG = "AddExpenseActivity";
    private static final int USER_ID = 1;  // TODO: replace with real auth

    private EditText etTitle, etAmount, etDate, etNote;
    private Spinner  spinnerCategory;
    private Button   btnSave;

    private boolean isEditMode = false;
    private int     editExpenseId = -1;

    // ── Lifecycle ─────────────────────────────────────────────

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_expense);

        // Bind views
        etTitle         = findViewById(R.id.etExpenseTitle);
        etAmount        = findViewById(R.id.etExpenseAmount);
        etDate          = findViewById(R.id.etExpenseDate);
        etNote          = findViewById(R.id.etExpenseNote);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        btnSave         = findViewById(R.id.btnSaveExpense);

        // Check if editing an existing expense
        if (getIntent().hasExtra("expense_id")) {
            isEditMode    = true;
            editExpenseId = getIntent().getIntExtra("expense_id", -1);

            etTitle.setText(getIntent().getStringExtra("title"));
            etAmount.setText(String.valueOf(getIntent().getDoubleExtra("amount", 0)));
            etDate.setText(getIntent().getStringExtra("date"));
            etNote.setText(getIntent().getStringExtra("note"));

            // TODO: Set spinner selection based on category string
            setTitle("Edit Expense");
            btnSave.setText("Update");
        } else {
            setTitle("Add Expense");
        }

        btnSave.setOnClickListener(v -> saveExpense());
    }

    // ── Validation & Save ─────────────────────────────────────

    private void saveExpense() {
        String title    = etTitle.getText().toString().trim();
        String amountStr = etAmount.getText().toString().trim();
        String date     = etDate.getText().toString().trim();
        String note     = etNote.getText().toString().trim();
        String category = spinnerCategory.getSelectedItem() != null
                ? spinnerCategory.getSelectedItem().toString()
                : "Other";

        // ── Validate ──
        if (TextUtils.isEmpty(title)) {
            etTitle.setError("Title is required");
            etTitle.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(amountStr)) {
            etAmount.setError("Amount is required");
            etAmount.requestFocus();
            return;
        }
        double amount;
        try {
            amount = Double.parseDouble(amountStr);
        } catch (NumberFormatException e) {
            etAmount.setError("Enter a valid number");
            etAmount.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(date)) {
            etDate.setError("Date is required (YYYY-MM-DD)");
            etDate.requestFocus();
            return;
        }

        // ── Build JSON body ──
        try {
            JSONObject body = new JSONObject();
            body.put("user_id",  USER_ID);
            body.put("title",    title);
            body.put("amount",   amount);
            body.put("category", category);
            body.put("date",     date);
            body.put("note",     note);

            ApiClient.ApiCallback callback = new ApiClient.ApiCallback() {
                @Override
                public void onSuccess(String responseBody) {
                    runOnUiThread(() -> {
                        Toast.makeText(AddExpenseActivity.this,
                                isEditMode ? "Updated!" : "Added!",
                                Toast.LENGTH_SHORT).show();
                        finish();  // go back to main list
                    });
                }

                @Override
                public void onError(String errorMessage) {
                    Log.e(TAG, "Save failed: " + errorMessage);
                    runOnUiThread(() ->
                            Toast.makeText(AddExpenseActivity.this,
                                    "Save failed", Toast.LENGTH_SHORT).show());
                }
            };

            if (isEditMode) {
                ApiClient.updateExpense(editExpenseId, body, callback);
            } else {
                ApiClient.addExpense(body, callback);
            }

        } catch (Exception e) {
            Log.e(TAG, "JSON build error", e);
        }
    }
}
