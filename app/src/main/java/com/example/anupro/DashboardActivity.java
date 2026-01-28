package com.example.anupro;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.text.DecimalFormat;

/**
 * DashboardActivity - Main screen showing summary
 */
public class DashboardActivity extends AppCompatActivity {

    private TextView tvFriendCount;
    private TextView tvExpenseCount;
    private TextView tvTotalExpenses;
    private TextView tvSummary;
    private Button btnFriends;
    private Button btnAddExpense;
    private Button btnViewExpenses;
    private Button btnViewBalances;
    private Button btnGroups;

    private DataManager dataManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_dashboard);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        dataManager = DataManager.getInstance();

        // Initialize UI elements
        tvFriendCount = findViewById(R.id.tvFriendCount);
        tvExpenseCount = findViewById(R.id.tvExpenseCount);
        tvTotalExpenses = findViewById(R.id.tvTotalExpenses);
        tvSummary = findViewById(R.id.tvSummary);
        btnFriends = findViewById(R.id.btnFriends);
        btnAddExpense = findViewById(R.id.btnAddExpense);
        btnViewExpenses = findViewById(R.id.btnViewExpenses);
        btnViewBalances = findViewById(R.id.btnViewBalances);
        btnGroups = findViewById(R.id.btnGroups);

        // Set click listeners
        btnFriends.setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, FriendsActivity.class);
            startActivity(intent);
        });

        btnAddExpense.setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, AddExpenseActivity.class);
            startActivity(intent);
        });

        btnViewExpenses.setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, ExpensesListActivity.class);
            startActivity(intent);
        });

        btnViewBalances.setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, BalancesActivity.class);
            startActivity(intent);
        });

        btnGroups.setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, GroupsActivity.class);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateDashboard();
    }

    /**
     * Update dashboard with current data
     */
    private void updateDashboard() {
        int friendCount = dataManager.getFriendCount();
        int expenseCount = dataManager.getExpenseCount();

        tvFriendCount.setText("Friends: " + friendCount);
        tvExpenseCount.setText("Expenses: " + expenseCount);

        // Calculate total expenses
        double totalExpenses = 0;
        for (Expense expense : dataManager.getExpenses()) {
            totalExpenses += expense.getAmount();
        }

        DecimalFormat df = new DecimalFormat("#0.00");
        tvTotalExpenses.setText("Total: ₹" + df.format(totalExpenses));

        // Update summary
        updateSummary();
    }

    /**
     * Update summary text
     */
    private void updateSummary() {
        StringBuilder summary = new StringBuilder();
        boolean hasBalances = false;

        for (Person friend : dataManager.getFriends()) {
            double balance = friend.getBalance();
            if (Math.abs(balance) > 0.01) {
                hasBalances = true;
                DecimalFormat df = new DecimalFormat("#0.00");
                if (balance > 0) {
                    summary.append(friend.getName()).append(" owes ₹").append(df.format(balance)).append("\n");
                } else {
                    summary.append(friend.getName()).append(" gets ₹").append(df.format(Math.abs(balance))).append("\n");
                }
            }
        }

        if (!hasBalances) {
            tvSummary.setText("All balances are settled!");
        } else {
            tvSummary.setText(summary.toString().trim());
        }
    }
}

