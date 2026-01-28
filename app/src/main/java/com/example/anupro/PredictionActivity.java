package com.example.anupro;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class PredictionActivity extends AppCompatActivity {

    private EditText etArea;
    private EditText etBedrooms;
    private Button btnPredict;
    private TextView tvPrediction;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_prediction);

        etArea = findViewById(R.id.etArea);
        etBedrooms = findViewById(R.id.etBedrooms);
        btnPredict = findViewById(R.id.btnPredict);
        tvPrediction = findViewById(R.id.tvPrediction);

        btnPredict.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                predictHousePrice();
            }
        });
    }

    private void predictHousePrice() {
        String areaStr = etArea.getText().toString();
        String bedroomsStr = etBedrooms.getText().toString();

        if (areaStr.isEmpty() || bedroomsStr.isEmpty()) {
            tvPrediction.setText("Please enter all fields.");
            return;
        }

        try {
            double area = Double.parseDouble(areaStr);
            int bedrooms = Integer.parseInt(bedroomsStr);

            // This is a placeholder for your actual prediction model
            double predictedPrice = area * 1500 + bedrooms * 50000;

            tvPrediction.setText(String.format("Predicted Price: $%.2f", predictedPrice));

        } catch (NumberFormatException e) {
            tvPrediction.setText("Invalid input.");
        }
    }
}
