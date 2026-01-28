package com.example.anupro;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.List;

/**
 * AddExpenseActivity - Add new expense
 */
public class AddExpenseActivity extends AppCompatActivity {

    private EditText etDescription;
    private EditText etAmount;
    private EditText etPaidBy;
    private EditText etGroupName;
    private LinearLayout linearLayoutSharedBy;
    private Button btnSaveExpense;
    private Button btnBack;

    private DataManager dataManager;
    private List<CheckBox> checkBoxes;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_add_expense);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        dataManager = DataManager.getInstance();

        etDescription = findViewById(R.id.etDescription);
        etAmount = findViewById(R.id.etAmount);
        etPaidBy = findViewById(R.id.etPaidBy);
        etGroupName = findViewById(R.id.etGroupName);
        linearLayoutSharedBy = findViewById(R.id.linearLayoutSharedBy);
        btnSaveExpense = findViewById(R.id.btnSaveExpense);
        btnBack = findViewById(R.id.btnBack);

        checkBoxes = new ArrayList<>();

        btnSaveExpense.setOnClickListener(v -> saveExpense());
        btnBack.setOnClickListener(v -> {
            Intent intent = new Intent(AddExpenseActivity.this, DashboardActivity.class);
            startActivity(intent);
            finish();
        });

        setupSharedByCheckBoxes();
    }

    /**
     * Sets up checkboxes for shared by
     */
    private void setupSharedByCheckBoxes() {
        linearLayoutSharedBy.removeAllViews();

        if (dataManager.getFriends().isEmpty()) {
            TextView emptyText = new TextView(this);
            emptyText.setText("No friends available. Please add friends first!");
            emptyText.setTextSize(14);
            emptyText.setPadding(16, 16, 16, 16);
            emptyText.setTextColor(getResources().getColor(android.R.color.holo_red_dark));
            linearLayoutSharedBy.addView(emptyText);
            btnSaveExpense.setEnabled(false);
            return;
        }

        btnSaveExpense.setEnabled(true);
        checkBoxes.clear();

        for (Person friend : dataManager.getFriends()) {
            CheckBox checkBox = new CheckBox(this);
            checkBox.setText(friend.getName());
            checkBox.setChecked(true); // Default to checked
            checkBox.setPadding(8, 8, 8, 8);
            checkBox.setTextSize(16);
            checkBoxes.add(checkBox);
            linearLayoutSharedBy.addView(checkBox);
        }
    }

    /**
     * Saves the expense
     */
    private void saveExpense() {
        String description = etDescription.getText().toString().trim();
        String amountStr = etAmount.getText().toString().trim();
        String paidBy = etPaidBy.getText().toString().trim();

        if (description.isEmpty()) {
            etDescription.setError("Please enter description");
            return;
        }

        if (amountStr.isEmpty()) {
            etAmount.setError("Please enter amount");
            return;
        }

        if (paidBy.isEmpty()) {
            etPaidBy.setError("Please enter who paid");
            return;
        }

        try {
            double amount = Double.parseDouble(amountStr);
            if (amount <= 0) {
                etAmount.setError("Amount must be positive");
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
            if (dataManager.getFriendByName(paidBy) == null) {
                etPaidBy.setError("Person not found in friends list");
                return;
            }

            // Check if paidBy is in sharedBy
            if (!sharedBy.contains(paidBy)) {
                Toast.makeText(this, "Person who paid must be in the shared by list", Toast.LENGTH_SHORT).show();
                return;
            }

            // Get group name (optional)
            String groupName = etGroupName.getText().toString().trim();
            
            // If group name provided, validate it exists
            if (!groupName.isEmpty()) {
                Group group = dataManager.getGroupByName(groupName);
                if (group == null) {
                    etGroupName.setError("Group not found. Please create the group first.");
                    return;
                }
            }

            Expense expense = new Expense(description, amount, paidBy, sharedBy, groupName);
            dataManager.addExpense(expense);

            Toast.makeText(this, "Expense added successfully!", Toast.LENGTH_SHORT).show();

            // Clear fields
            etDescription.setText("");
            etAmount.setText("");
            etPaidBy.setText("");
            etGroupName.setText("");

            Intent intent = new Intent(AddExpenseActivity.this, DashboardActivity.class);
            startActivity(intent);
            finish();

        } catch (NumberFormatException e) {
            etAmount.setError("Invalid amount");
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        setupSharedByCheckBoxes();
    }
}

