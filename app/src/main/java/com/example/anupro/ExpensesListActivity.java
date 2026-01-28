package com.example.anupro;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.text.DecimalFormat;
import java.util.List;

/**
 * ExpensesListActivity - View all expenses
 */
public class ExpensesListActivity extends AppCompatActivity {

    private LinearLayout linearLayoutExpenses;
    private Button btnBack;
    private TextView tvTotalExpenses;
    private DataManager dataManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_expenses_list);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        dataManager = DataManager.getInstance();

        linearLayoutExpenses = findViewById(R.id.linearLayoutExpenses);
        btnBack = findViewById(R.id.btnBack);
        tvTotalExpenses = findViewById(R.id.tvTotalExpenses);

        btnBack.setOnClickListener(v -> {
            Intent intent = new Intent(ExpensesListActivity.this, DashboardActivity.class);
            startActivity(intent);
            finish();
        });

        updateExpensesList();
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateExpensesList();
    }

    /**
     * Updates the expenses list
     */
    private void updateExpensesList() {
        linearLayoutExpenses.removeAllViews();

        List<Expense> expenses = dataManager.getExpenses();

        if (expenses.isEmpty()) {
            TextView emptyText = new TextView(this);
            emptyText.setText("No expenses yet. Add expenses to see them here!");
            emptyText.setTextSize(16);
            emptyText.setPadding(24, 24, 24, 24);
            emptyText.setGravity(android.view.Gravity.CENTER);
            emptyText.setTextColor(getResources().getColor(android.R.color.darker_gray));
            linearLayoutExpenses.addView(emptyText);
            tvTotalExpenses.setText("Total: ₹0.00");
            return;
        }

        // Calculate total
        double total = 0;
        for (Expense expense : expenses) {
            total += expense.getAmount();
            createExpenseItem(expense);
        }

        DecimalFormat df = new DecimalFormat("#0.00");
        tvTotalExpenses.setText("Total: ₹" + df.format(total));
    }

    /**
     * Creates an expense item view
     */
    private void createExpenseItem(Expense expense) {
        // Main container
        LinearLayout expenseLayout = new LinearLayout(this);
        expenseLayout.setOrientation(LinearLayout.VERTICAL);
        expenseLayout.setPadding(24, 20, 24, 20);
        expenseLayout.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        expenseLayout.setBackgroundColor(getResources().getColor(android.R.color.white));

        // Set margin for separation
        LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) expenseLayout.getLayoutParams();
        params.setMargins(0, 0, 0, 12);
        expenseLayout.setLayoutParams(params);

        // Description row
        LinearLayout descRow = new LinearLayout(this);
        descRow.setOrientation(LinearLayout.HORIZONTAL);
        descRow.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView tvDescription = new TextView(this);
        tvDescription.setText(expense.getDescription());
        tvDescription.setTextSize(18);
        tvDescription.setTypeface(null, android.graphics.Typeface.BOLD);
        tvDescription.setTextColor(getResources().getColor(android.R.color.black));
        tvDescription.setLayoutParams(new LinearLayout.LayoutParams(
                0,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                1.0f));
        descRow.addView(tvDescription);

        DecimalFormat df = new DecimalFormat("#0.00");
        TextView tvAmount = new TextView(this);
        tvAmount.setText("₹" + df.format(expense.getAmount()));
        tvAmount.setTextSize(18);
        tvAmount.setTypeface(null, android.graphics.Typeface.BOLD);
        tvAmount.setTextColor(getResources().getColor(android.R.color.holo_green_dark));
        descRow.addView(tvAmount);

        expenseLayout.addView(descRow);

        // Paid by
        TextView tvPaidBy = new TextView(this);
        tvPaidBy.setText("Paid by: " + expense.getPaidBy());
        tvPaidBy.setTextSize(14);
        tvPaidBy.setTextColor(getResources().getColor(android.R.color.darker_gray));
        tvPaidBy.setPadding(0, 8, 0, 4);
        expenseLayout.addView(tvPaidBy);

        // Shared by
        TextView tvSharedBy = new TextView(this);
        tvSharedBy.setText("Shared by: " + String.join(", ", expense.getSharedBy()));
        tvSharedBy.setTextSize(14);
        tvSharedBy.setTextColor(getResources().getColor(android.R.color.darker_gray));
        tvSharedBy.setPadding(0, 4, 0, 4);
        expenseLayout.addView(tvSharedBy);

        // Group name (if assigned)
        if (expense.getGroupName() != null && !expense.getGroupName().isEmpty()) {
            TextView tvGroup = new TextView(this);
            tvGroup.setText("Group: " + expense.getGroupName());
            tvGroup.setTextSize(14);
            tvGroup.setTypeface(null, android.graphics.Typeface.BOLD);
            tvGroup.setTextColor(getResources().getColor(android.R.color.holo_blue_dark));
            tvGroup.setPadding(0, 4, 0, 0);
            expenseLayout.addView(tvGroup);
        }

        // Delete button
        Button btnDelete = new Button(this);
        btnDelete.setText("Delete");
        btnDelete.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        btnDelete.setPadding(16, 8, 16, 8);
        btnDelete.setOnClickListener(v -> showDeleteConfirmation(expense));
        
        LinearLayout buttonLayout = new LinearLayout(this);
        buttonLayout.setOrientation(LinearLayout.HORIZONTAL);
        buttonLayout.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        buttonLayout.setGravity(android.view.Gravity.END);
        buttonLayout.setPadding(0, 8, 0, 0);
        buttonLayout.addView(btnDelete);
        
        expenseLayout.addView(buttonLayout);
        linearLayoutExpenses.addView(expenseLayout);
    }

    /**
     * Shows confirmation dialog before deleting expense
     */
    private void showDeleteConfirmation(Expense expense) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Expense")
                .setMessage("Are you sure you want to delete this expense?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    dataManager.removeExpense(expense);
                    updateExpensesList();
                    Toast.makeText(this, "Expense deleted", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}

