package com.example.anupro;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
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
import java.util.List;

/**
 * FriendsActivity - Manage friends list
 */
public class FriendsActivity extends AppCompatActivity {

    private LinearLayout linearLayoutFriends;
    private Button btnAddFriend;
    private Button btnBack;
    private DataManager dataManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_friends);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        dataManager = DataManager.getInstance();

        linearLayoutFriends = findViewById(R.id.linearLayoutFriends);
        btnAddFriend = findViewById(R.id.btnAddFriend);
        btnBack = findViewById(R.id.btnBack);

        btnAddFriend.setOnClickListener(v -> showAddFriendDialog());
        btnBack.setOnClickListener(v -> {
            Intent intent = new Intent(FriendsActivity.this, DashboardActivity.class);
            startActivity(intent);
            finish();
        });

        updateFriendsList();
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateFriendsList();
    }

    /**
     * Shows dialog to add a new friend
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
     * Adds a new friend
     */
    private void addFriend(String name) {
        // Check if friend already exists
        if (dataManager.getFriendByName(name) != null) {
            Toast.makeText(this, "Friend already exists!", Toast.LENGTH_SHORT).show();
            return;
        }

        Person newFriend = new Person(name);
        dataManager.addFriend(newFriend);
        updateFriendsList();
        Toast.makeText(this, "Friend added successfully!", Toast.LENGTH_SHORT).show();
    }

    /**
     * Updates the friends list display
     */
    private void updateFriendsList() {
        linearLayoutFriends.removeAllViews();

        List<Person> friends = dataManager.getFriends();
        if (friends.isEmpty()) {
            TextView emptyText = new TextView(this);
            emptyText.setText("No friends yet. Add friends to get started!");
            emptyText.setTextSize(16);
            emptyText.setPadding(24, 24, 24, 24);
            emptyText.setGravity(android.view.Gravity.CENTER);
            emptyText.setTextColor(getResources().getColor(android.R.color.darker_gray));
            linearLayoutFriends.addView(emptyText);
            return;
        }

        for (Person friend : friends) {
            createFriendItem(friend);
        }
    }

    /**
     * Creates a friend item view
     */
    private void createFriendItem(Person friend) {
        // Main container
        LinearLayout friendLayout = new LinearLayout(this);
        friendLayout.setOrientation(LinearLayout.HORIZONTAL);
        friendLayout.setPadding(24, 20, 24, 20);
        friendLayout.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        friendLayout.setBackgroundColor(getResources().getColor(android.R.color.white));

        // Set margin for separation
        LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) friendLayout.getLayoutParams();
        params.setMargins(0, 0, 0, 12);
        friendLayout.setLayoutParams(params);

        // Friend info container
        LinearLayout infoLayout = new LinearLayout(this);
        infoLayout.setOrientation(LinearLayout.VERTICAL);
        infoLayout.setLayoutParams(new LinearLayout.LayoutParams(
                0,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                1.0f));

        // Friend name
        TextView tvName = new TextView(this);
        tvName.setText(friend.getName());
        tvName.setTextSize(18);
        tvName.setTypeface(null, android.graphics.Typeface.BOLD);
        tvName.setTextColor(getResources().getColor(android.R.color.black));
        tvName.setPadding(0, 0, 0, 8);
        infoLayout.addView(tvName);

        // Friend balance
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
        tvBalance.setTextSize(14);
        infoLayout.addView(tvBalance);

        friendLayout.addView(infoLayout);

        // Delete button
        Button btnDelete = new Button(this);
        btnDelete.setText("Delete");
        btnDelete.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        btnDelete.setOnClickListener(v -> showDeleteConfirmation(friend));

        friendLayout.addView(btnDelete);
        linearLayoutFriends.addView(friendLayout);
    }

    /**
     * Shows confirmation dialog before deleting friend
     */
    private void showDeleteConfirmation(Person friend) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Friend")
                .setMessage("Are you sure you want to delete " + friend.getName() + "?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    dataManager.removeFriend(friend);
                    updateFriendsList();
                    Toast.makeText(this, "Friend deleted", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}

