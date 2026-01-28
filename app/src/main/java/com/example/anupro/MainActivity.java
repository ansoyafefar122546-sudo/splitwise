package com.example.anupro;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    // Data structures to store friends, expenses, and balances
    private List<Person> friends;
    private List<Expense> expenses;

    // UI elements
    private LinearLayout linearLayoutFriends;
    private LinearLayout linearLayoutExpenses;
    private LinearLayout linearLayoutBalances;
    private TextView tvFriendCount;
    private TextView tvNoBalances;

    private Button btnAddFriend;
    private Button btnAddExpense;
    private Button btnGoToPrediction;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize data structures
        friends = new ArrayList<>();
        expenses = new ArrayList<>();

        // Get UI references
        linearLayoutFriends = findViewById(R.id.linearLayoutFriends);
        linearLayoutExpenses = findViewById(R.id.linearLayoutExpenses);
        linearLayoutBalances = findViewById(R.id.linearLayoutBalances);
        tvFriendCount = findViewById(R.id.tvFriendCount);
        tvNoBalances = findViewById(R.id.tvNoBalances);
        btnAddFriend = findViewById(R.id.btnAddFriend);
        btnAddExpense = findViewById(R.id.btnAddExpense);
        btnGoToPrediction = findViewById(R.id.btnGoToPrediction);

        // Set click listeners
        btnAddFriend.setOnClickListener(v -> showAddFriendDialog());
        btnAddExpense.setOnClickListener(v -> showAddExpenseDialog());
        btnGoToPrediction.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, PredictionActivity.class);
            startActivity(intent);
        });

        updateFriendCount();
    }

    /**
     * Shows a dialog to add a new friend
     */
    private void showAddFriendDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Add Friend");

        final EditText input = new EditText(this);
        input.setHint("Enter friend's name");
        input.setInputType(InputType.TYPE_CLASS_TEXT);
        builder.setView(input);

        builder.setPositiveButton("Add", (dialog, which) -> {
            String friendName = input.getText().toString().trim();
            if (!friendName.isEmpty()) {
                addFriend(friendName);
            } else {
                Toast.makeText(this, "Please enter a name", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.cancel());
        builder.show();
    }

    /**
     * Adds a new friend to the list
     */
    private void addFriend(String name) {
        // Check if friend already exists
        for (Person friend : friends) {
            if (friend.getName().equalsIgnoreCase(name)) {
                Toast.makeText(this, "Friend already exists!", Toast.LENGTH_SHORT).show();
                return;
            }
        }

        Person newFriend = new Person(name);
        friends.add(newFriend);
        updateFriendList();
        updateFriendCount();
        Toast.makeText(this, "Friend added successfully!", Toast.LENGTH_SHORT).show();
    }

    /**
     * Updates the friend list display
     */
    private void updateFriendList() {
        linearLayoutFriends.removeAllViews();

        for (Person friend : friends) {
            // Create a LinearLayout for each friend
            LinearLayout friendLayout = new LinearLayout(this);
            friendLayout.setOrientation(LinearLayout.HORIZONTAL);
            friendLayout.setPadding(16, 16, 16, 16);
            friendLayout.setLayoutParams(new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));

            // Add background color to distinguish items
            friendLayout.setBackgroundColor(getResources().getColor(android.R.color.white));
            friendLayout.setPadding(24, 16, 24, 16);
            
            // Set margin for separation
            LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) friendLayout.getLayoutParams();
            params.setMargins(0, 0, 0, 8);
            friendLayout.setLayoutParams(params);

            // Friend name TextView
            TextView tvName = new TextView(this);
            tvName.setText(friend.getName());
            tvName.setTextSize(16);
            tvName.setLayoutParams(new LinearLayout.LayoutParams(
                    0,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    1.0f));
            tvName.setTextColor(getResources().getColor(android.R.color.black));

            // Friend balance TextView
            TextView tvBalance = new TextView(this);
            DecimalFormat df = new DecimalFormat("#0.00");
            double balance = friend.getBalance();
            if (balance > 0) {
                tvBalance.setText("Owes: ₹" + df.format(balance));
                tvBalance.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
            } else if (balance < 0) {
                tvBalance.setText("Gets: ₹" + df.format(Math.abs(balance)));
                tvBalance.setTextColor(getResources().getColor(android.R.color.holo_green_dark));
            } else {
                tvBalance.setText("Settled");
                tvBalance.setTextColor(getResources().getColor(android.R.color.darker_gray));
            }
            tvBalance.setTextSize(16);
            tvBalance.setLayoutParams(new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));

            friendLayout.addView(tvName);
            friendLayout.addView(tvBalance);
            linearLayoutFriends.addView(friendLayout);
        }
    }

    /**
     * Updates the friend count display
     */
    private void updateFriendCount() {
        int count = friends.size();
        tvFriendCount.setText(count + " friend" + (count != 1 ? "s" : ""));
    }

    /**
     * Shows a dialog to add a new expense
     */
    private void showAddExpenseDialog() {
        if (friends.isEmpty()) {
            Toast.makeText(this, "Please add friends first!", Toast.LENGTH_SHORT).show();
            return;
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Add Expense");

        // Create a vertical LinearLayout for the dialog
        LinearLayout dialogLayout = new LinearLayout(this);
        dialogLayout.setOrientation(LinearLayout.VERTICAL);
        dialogLayout.setPadding(32, 16, 32, 16);

        // Description input
        final EditText etDescription = new EditText(this);
        etDescription.setHint("Description (e.g., Dinner)");
        etDescription.setInputType(InputType.TYPE_CLASS_TEXT);
        dialogLayout.addView(etDescription);

        // Amount input
        final EditText etAmount = new EditText(this);
        etAmount.setHint("Amount (₹)");
        etAmount.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        etAmount.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        etAmount.setPadding(0, 16, 0, 0);
        dialogLayout.addView(etAmount);

        // Paid by dropdown
        final EditText etPaidBy = new EditText(this);
        etPaidBy.setHint("Paid by (friend's name)");
        etPaidBy.setInputType(InputType.TYPE_CLASS_TEXT);
        etPaidBy.setPadding(0, 16, 0, 0);
        dialogLayout.addView(etPaidBy);

        // Shared by checkboxes
        TextView tvSharedBy = new TextView(this);
        tvSharedBy.setText("Shared by (check all):");
        tvSharedBy.setTextSize(16);
        tvSharedBy.setPadding(0, 16, 0, 8);
        dialogLayout.addView(tvSharedBy);

        final List<CheckBox> checkBoxes = new ArrayList<>();
        for (Person friend : friends) {
            CheckBox checkBox = new CheckBox(this);
            checkBox.setText(friend.getName());
            checkBox.setChecked(true); // Default to checked
            checkBox.setPadding(0, 4, 0, 4);
            checkBoxes.add(checkBox);
            dialogLayout.addView(checkBox);
        }

        builder.setView(dialogLayout);

        builder.setPositiveButton("Add", (dialog, which) -> {
            String description = etDescription.getText().toString().trim();
            String amountStr = etAmount.getText().toString().trim();
            String paidBy = etPaidBy.getText().toString().trim();

            if (description.isEmpty() || amountStr.isEmpty() || paidBy.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                double amount = Double.parseDouble(amountStr);
                if (amount <= 0) {
                    Toast.makeText(this, "Amount must be positive", Toast.LENGTH_SHORT).show();
                    return;
                }

                // Get selected friends
                List<String> sharedBy = new ArrayList<>();
                for (CheckBox checkBox : checkBoxes) {
                    if (checkBox.isChecked()) {
                        sharedBy.add(checkBox.getText().toString());
                    }
                }

                if (sharedBy.isEmpty()) {
                    Toast.makeText(this, "Please select at least one person", Toast.LENGTH_SHORT).show();
                    return;
                }

                // Check if paidBy exists
                boolean paidByExists = false;
                for (Person friend : friends) {
                    if (friend.getName().equalsIgnoreCase(paidBy)) {
                        paidByExists = true;
                        break;
                    }
                }

                if (!paidByExists) {
                    Toast.makeText(this, "Paid by person not found in friends list", Toast.LENGTH_SHORT).show();
                    return;
                }

                addExpense(description, amount, paidBy, sharedBy);
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Invalid amount", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.cancel());
        builder.show();
    }

    /**
     * Adds a new expense and updates balances
     */
    private void addExpense(String description, double amount, String paidBy, List<String> sharedBy) {
        Expense expense = new Expense(description, amount, paidBy, sharedBy);
        expenses.add(expense);

        // Calculate split amount per person
        double splitAmount = amount / sharedBy.size();

        // Update balances
        for (Person friend : friends) {
            String friendName = friend.getName();
            
            if (friendName.equalsIgnoreCase(paidBy)) {
                // Person who paid gets money back from others
                friend.addBalance(-amount + splitAmount);
            } else if (sharedBy.contains(friendName)) {
                // Other sharers owe their share
                friend.addBalance(splitAmount);
            }
        }

        updateFriendList();
        updateExpenseList();
        updateBalances();
        Toast.makeText(this, "Expense added successfully!", Toast.LENGTH_SHORT).show();
    }

    /**
     * Updates the expense list display
     */
    private void updateExpenseList() {
        linearLayoutExpenses.removeAllViews();

        for (Expense expense : expenses) {
            // Create a LinearLayout for each expense
            LinearLayout expenseLayout = new LinearLayout(this);
            expenseLayout.setOrientation(LinearLayout.VERTICAL);
            expenseLayout.setPadding(24, 16, 24, 16);
            expenseLayout.setLayoutParams(new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));

            // Add background color
            expenseLayout.setBackgroundColor(getResources().getColor(android.R.color.white));
            
            // Set margin
            LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) expenseLayout.getLayoutParams();
            params.setMargins(0, 0, 0, 8);
            expenseLayout.setLayoutParams(params);

            // Description
            TextView tvDescription = new TextView(this);
            tvDescription.setText(expense.getDescription());
            tvDescription.setTextSize(18);
            tvDescription.setTypeface(null, android.graphics.Typeface.BOLD);
            tvDescription.setTextColor(getResources().getColor(android.R.color.black));
            expenseLayout.addView(tvDescription);

            // Amount and paid by in horizontal layout
            LinearLayout amountLayout = new LinearLayout(this);
            amountLayout.setOrientation(LinearLayout.HORIZONTAL);
            amountLayout.setLayoutParams(new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));

            TextView tvAmount = new TextView(this);
            DecimalFormat df = new DecimalFormat("#0.00");
            tvAmount.setText("₹" + df.format(expense.getAmount()));
            tvAmount.setTextSize(16);
            tvAmount.setTextColor(getResources().getColor(android.R.color.holo_green_dark));
            tvAmount.setLayoutParams(new LinearLayout.LayoutParams(
                    0,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    1.0f));
            amountLayout.addView(tvAmount);

            TextView tvPaidBy = new TextView(this);
            tvPaidBy.setText("Paid by: " + expense.getPaidBy());
            tvPaidBy.setTextSize(14);
            tvPaidBy.setTextColor(getResources().getColor(android.R.color.darker_gray));
            amountLayout.addView(tvPaidBy);

            expenseLayout.addView(amountLayout);

            // Shared by
            TextView tvSharedBy = new TextView(this);
            tvSharedBy.setText("Shared by: " + String.join(", ", expense.getSharedBy()));
            tvSharedBy.setTextSize(12);
            tvSharedBy.setTextColor(getResources().getColor(android.R.color.darker_gray));
            tvSharedBy.setPadding(0, 4, 0, 0);
            expenseLayout.addView(tvSharedBy);

            linearLayoutExpenses.addView(expenseLayout);
        }
    }

    /**
     * Updates the balances display (who owes whom)
     */
    private void updateBalances() {
        linearLayoutBalances.removeAllViews();
        
        boolean hasBalances = false;
        DecimalFormat df = new DecimalFormat("#0.00");

        // Show balances for each friend
        for (Person friend : friends) {
            double balance = friend.getBalance();
            if (Math.abs(balance) > 0.01) { // More than 1 paisa
                hasBalances = true;
                if (balance > 0) {
                    // This person owes money
                    createBalanceItem(friend.getName() + " owes ₹" + df.format(balance), 
                                     android.R.color.holo_red_dark);
                } else {
                    // This person should get money
                    createBalanceItem(friend.getName() + " gets ₹" + df.format(Math.abs(balance)), 
                                     android.R.color.holo_green_dark);
                }
            }
        }

        if (hasBalances) {
            tvNoBalances.setVisibility(View.GONE);
            linearLayoutBalances.setVisibility(View.VISIBLE);
        } else {
            tvNoBalances.setVisibility(View.VISIBLE);
            linearLayoutBalances.setVisibility(View.GONE);
        }
    }

    /**
     * Creates a balance item showing who owes whom
     */
    private void createBalanceItem(String balanceText, int textColor) {
        LinearLayout balanceLayout = new LinearLayout(this);
        balanceLayout.setOrientation(LinearLayout.HORIZONTAL);
        balanceLayout.setPadding(24, 16, 24, 16);
        balanceLayout.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        balanceLayout.setBackgroundColor(getResources().getColor(android.R.color.white));
        
        LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) balanceLayout.getLayoutParams();
        params.setMargins(0, 0, 0, 8);
        balanceLayout.setLayoutParams(params);

        TextView tvBalance = new TextView(this);
        tvBalance.setText(balanceText);
        tvBalance.setTextSize(16);
        tvBalance.setTextColor(getResources().getColor(textColor));
        balanceLayout.addView(tvBalance);

        linearLayoutBalances.addView(balanceLayout);
    }
}
