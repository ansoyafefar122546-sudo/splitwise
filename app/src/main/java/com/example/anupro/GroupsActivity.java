package com.example.anupro;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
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

/**
 * GroupsActivity - Manage groups and view group expenses
 */
public class GroupsActivity extends AppCompatActivity {

    private LinearLayout linearLayoutGroups;
    private Button btnAddGroup;
    private Button btnBack;
    private DataManager dataManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_groups);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        dataManager = DataManager.getInstance();

        linearLayoutGroups = findViewById(R.id.linearLayoutGroups);
        btnAddGroup = findViewById(R.id.btnAddGroup);
        btnBack = findViewById(R.id.btnBack);

        btnAddGroup.setOnClickListener(v -> showAddGroupDialog());
        btnBack.setOnClickListener(v -> {
            Intent intent = new Intent(GroupsActivity.this, DashboardActivity.class);
            startActivity(intent);
            finish();
        });

        updateGroupsList();
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateGroupsList();
    }

    /**
     * Shows dialog to add a new group
     */
    private void showAddGroupDialog() {
        if (dataManager.getFriends().isEmpty()) {
            Toast.makeText(this, "Please add friends first!", Toast.LENGTH_SHORT).show();
            return;
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Create New Group");

        // Create a vertical LinearLayout for the dialog
        LinearLayout dialogLayout = new LinearLayout(this);
        dialogLayout.setOrientation(LinearLayout.VERTICAL);
        dialogLayout.setPadding(32, 16, 32, 16);

        // Group name input
        final EditText etGroupName = new EditText(this);
        etGroupName.setHint("Group Name (e.g., Roommates)");
        etGroupName.setInputType(InputType.TYPE_CLASS_TEXT);
        dialogLayout.addView(etGroupName);

        // Group description input
        final EditText etDescription = new EditText(this);
        etDescription.setHint("Description (optional)");
        etDescription.setInputType(InputType.TYPE_CLASS_TEXT);
        etDescription.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        etDescription.setPadding(0, 16, 0, 0);
        dialogLayout.addView(etDescription);

        // Members selection
        TextView tvMembers = new TextView(this);
        tvMembers.setText("Select Members:");
        tvMembers.setTextSize(16);
        tvMembers.setPadding(0, 16, 0, 8);
        dialogLayout.addView(tvMembers);

        final List<CheckBox> checkBoxes = new ArrayList<>();
        for (Person friend : dataManager.getFriends()) {
            CheckBox checkBox = new CheckBox(this);
            checkBox.setText(friend.getName());
            checkBox.setChecked(true); // Default to checked
            checkBox.setPadding(0, 4, 0, 4);
            checkBoxes.add(checkBox);
            dialogLayout.addView(checkBox);
        }

        builder.setView(dialogLayout);

        builder.setPositiveButton("Create", (dialog, which) -> {
            String groupName = etGroupName.getText().toString().trim();
            String description = etDescription.getText().toString().trim();

            if (groupName.isEmpty()) {
                Toast.makeText(this, "Please enter group name", Toast.LENGTH_SHORT).show();
                return;
            }

            // Check if group already exists
            if (dataManager.getGroupByName(groupName) != null) {
                Toast.makeText(this, "Group already exists!", Toast.LENGTH_SHORT).show();
                return;
            }

            // Get selected members
            List<String> members = new ArrayList<>();
            for (CheckBox checkBox : checkBoxes) {
                if (checkBox.isChecked()) {
                    members.add(checkBox.getText().toString());
                }
            }

            if (members.isEmpty()) {
                Toast.makeText(this, "Please select at least one member", Toast.LENGTH_SHORT).show();
                return;
            }

            Group newGroup = new Group(groupName, description);
            newGroup.setMembers(members);
            dataManager.addGroup(newGroup);

            updateGroupsList();
            Toast.makeText(this, "Group created successfully!", Toast.LENGTH_SHORT).show();
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.cancel());
        builder.show();
    }

    /**
     * Updates the groups list display
     */
    private void updateGroupsList() {
        linearLayoutGroups.removeAllViews();

        List<Group> groups = dataManager.getGroups();
        if (groups.isEmpty()) {
            TextView emptyText = new TextView(this);
            emptyText.setText("No groups yet. Create a group to organize expenses!");
            emptyText.setTextSize(16);
            emptyText.setPadding(24, 24, 24, 24);
            emptyText.setGravity(android.view.Gravity.CENTER);
            emptyText.setTextColor(getResources().getColor(android.R.color.darker_gray));
            linearLayoutGroups.addView(emptyText);
            return;
        }

        for (Group group : groups) {
            createGroupItem(group);
        }
    }

    /**
     * Creates a group item view
     */
    private void createGroupItem(Group group) {
        // Main container
        LinearLayout groupLayout = new LinearLayout(this);
        groupLayout.setOrientation(LinearLayout.VERTICAL);
        groupLayout.setPadding(24, 20, 24, 20);
        groupLayout.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        groupLayout.setBackgroundColor(getResources().getColor(android.R.color.white));

        // Set margin for separation
        LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) groupLayout.getLayoutParams();
        params.setMargins(0, 0, 0, 12);
        groupLayout.setLayoutParams(params);

        // Group name row
        LinearLayout nameRow = new LinearLayout(this);
        nameRow.setOrientation(LinearLayout.HORIZONTAL);
        nameRow.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView tvName = new TextView(this);
        tvName.setText(group.getName());
        tvName.setTextSize(20);
        tvName.setTypeface(null, android.graphics.Typeface.BOLD);
        tvName.setTextColor(getResources().getColor(android.R.color.holo_green_dark));
        tvName.setLayoutParams(new LinearLayout.LayoutParams(
                0,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                1.0f));
        nameRow.addView(tvName);

        // View expenses button
        Button btnViewExpenses = new Button(this);
        btnViewExpenses.setText("View Expenses");
        btnViewExpenses.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        btnViewExpenses.setOnClickListener(v -> viewGroupExpenses(group));
        nameRow.addView(btnViewExpenses);

        groupLayout.addView(nameRow);

        // Description
        if (group.getDescription() != null && !group.getDescription().isEmpty()) {
            TextView tvDescription = new TextView(this);
            tvDescription.setText(group.getDescription());
            tvDescription.setTextSize(14);
            tvDescription.setTextColor(getResources().getColor(android.R.color.darker_gray));
            tvDescription.setPadding(0, 8, 0, 8);
            groupLayout.addView(tvDescription);
        }

        // Members
        TextView tvMembers = new TextView(this);
        tvMembers.setText("Members: " + String.join(", ", group.getMembers()));
        tvMembers.setTextSize(14);
        tvMembers.setTextColor(getResources().getColor(android.R.color.darker_gray));
        tvMembers.setPadding(0, 4, 0, 8);
        groupLayout.addView(tvMembers);

        // Group summary
        List<Expense> groupExpenses = dataManager.getExpensesByGroup(group.getName());
        double totalAmount = 0;
        for (Expense expense : groupExpenses) {
            totalAmount += expense.getAmount();
        }

        DecimalFormat df = new DecimalFormat("#0.00");
        TextView tvSummary = new TextView(this);
        tvSummary.setText("Total Expenses: ₹" + df.format(totalAmount) + " (" + groupExpenses.size() + " expense(s))");
        tvSummary.setTextSize(14);
        tvSummary.setTypeface(null, android.graphics.Typeface.BOLD);
        tvSummary.setTextColor(getResources().getColor(android.R.color.black));
        tvSummary.setPadding(0, 8, 0, 8);
        groupLayout.addView(tvSummary);

        // Delete button
        Button btnDelete = new Button(this);
        btnDelete.setText("Delete Group");
        btnDelete.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        btnDelete.setOnClickListener(v -> showDeleteConfirmation(group));

        LinearLayout buttonLayout = new LinearLayout(this);
        buttonLayout.setOrientation(LinearLayout.HORIZONTAL);
        buttonLayout.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        buttonLayout.setGravity(android.view.Gravity.END);
        buttonLayout.setPadding(0, 8, 0, 0);
        buttonLayout.addView(btnDelete);

        groupLayout.addView(buttonLayout);
        linearLayoutGroups.addView(groupLayout);
    }

    /**
     * Shows group expenses in a dialog
     */
    private void viewGroupExpenses(Group group) {
        List<Expense> expenses = dataManager.getExpensesByGroup(group.getName());

        if (expenses.isEmpty()) {
            Toast.makeText(this, "No expenses in this group yet", Toast.LENGTH_SHORT).show();
            return;
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Expenses in " + group.getName());

        LinearLayout dialogLayout = new LinearLayout(this);
        dialogLayout.setOrientation(LinearLayout.VERTICAL);
        dialogLayout.setPadding(16, 16, 16, 16);

        DecimalFormat df = new DecimalFormat("#0.00");
        for (Expense expense : expenses) {
            TextView tvExpense = new TextView(this);
            tvExpense.setText(expense.getDescription() + " - ₹" + df.format(expense.getAmount()));
            tvExpense.setTextSize(16);
            tvExpense.setPadding(0, 8, 0, 8);
            dialogLayout.addView(tvExpense);
        }

        builder.setView(dialogLayout);
        builder.setPositiveButton("OK", null);
        builder.show();
    }

    /**
     * Shows confirmation dialog before deleting group
     */
    private void showDeleteConfirmation(Group group) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Group")
                .setMessage("Are you sure you want to delete " + group.getName() + "? All expenses in this group will also be deleted.")
                .setPositiveButton("Delete", (dialog, which) -> {
                    dataManager.removeGroup(group);
                    updateGroupsList();
                    Toast.makeText(this, "Group deleted", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}


