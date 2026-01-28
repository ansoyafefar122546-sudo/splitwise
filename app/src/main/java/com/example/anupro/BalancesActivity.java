package com.example.anupro;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.text.DecimalFormat;
import java.util.List;

/**
 * BalancesActivity - View who owes whom
 */
public class BalancesActivity extends AppCompatActivity {

    private LinearLayout linearLayoutBalances;
    private TextView tvNoBalances;
    private Button btnBack;
    private DataManager dataManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_balances);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        dataManager = DataManager.getInstance();

        linearLayoutBalances = findViewById(R.id.linearLayoutBalances);
        tvNoBalances = findViewById(R.id.tvNoBalances);
        btnBack = findViewById(R.id.btnBack);

        btnBack.setOnClickListener(v -> {
            Intent intent = new Intent(BalancesActivity.this, DashboardActivity.class);
            startActivity(intent);
            finish();
        });

        updateBalances();
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateBalances();
    }

    /**
     * Updates the balances display
     */
    private void updateBalances() {
        linearLayoutBalances.removeAllViews();

        List<Person> friends = dataManager.getFriends();
        boolean hasBalances = false;

        DecimalFormat df = new DecimalFormat("#0.00");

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
     * Creates a balance item view
     */
    private void createBalanceItem(String balanceText, int textColor) {
        LinearLayout balanceLayout = new LinearLayout(this);
        balanceLayout.setOrientation(LinearLayout.HORIZONTAL);
        balanceLayout.setPadding(24, 20, 24, 20);
        balanceLayout.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        balanceLayout.setBackgroundColor(getResources().getColor(android.R.color.white));

        LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) balanceLayout.getLayoutParams();
        params.setMargins(0, 0, 0, 12);
        balanceLayout.setLayoutParams(params);

        TextView tvBalance = new TextView(this);
        tvBalance.setText(balanceText);
        tvBalance.setTextSize(18);
        tvBalance.setTypeface(null, android.graphics.Typeface.BOLD);
        tvBalance.setTextColor(getResources().getColor(textColor));
        balanceLayout.addView(tvBalance);

        linearLayoutBalances.addView(balanceLayout);
    }
}

