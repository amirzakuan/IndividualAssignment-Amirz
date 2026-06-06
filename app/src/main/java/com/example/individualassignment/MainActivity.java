package com.example.individualassignment;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private Spinner spinnerMonth;
    private EditText etUnits;
    private SeekBar seekBarRebate;
    private TextView tvRebateLabel, tvTotalCharges, tvFinalCost;
    private Button btnCalculate, btnViewHistory, btnAbout;

    private DatabaseHelper dbHelper;
    private int selectedRebateProgress = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        setTitle("Electricity Bill Estimator");

        dbHelper = new com.example.individualassignment.DatabaseHelper(this);

        spinnerMonth = findViewById(R.id.spinnerMonth);
        etUnits = findViewById(R.id.etUnits);
        seekBarRebate = findViewById(R.id.seekBarRebate);
        tvRebateLabel = findViewById(R.id.tvRebateLabel);
        tvTotalCharges = findViewById(R.id.tvTotalCharges);
        tvFinalCost = findViewById(R.id.tvFinalCost);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnViewHistory = findViewById(R.id.btnViewHistory);
        btnAbout = findViewById(R.id.btnAbout);

        seekBarRebate.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                selectedRebateProgress = progress;
                tvRebateLabel.setText("Rebate Percentage: " + progress + "%");
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        btnCalculate.setOnClickListener(v -> calculateAndSave());
        btnViewHistory.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, HistoryActivity.class)));
        btnAbout.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, AboutActivity.class)));
    }

    private void calculateAndSave() {
        String inputUnits = etUnits.getText().toString().trim();

        // Error message criteria handling
        if (inputUnits.isEmpty()) {
            etUnits.setError("Please enter the number of units used!");
            return;
        }

        double units = Double.parseDouble(inputUnits);
        if (units < 1 || units > 1000) {
            etUnits.setError("Units must be between 1 and 1000 kWh!");
            return;
        }

        String month = spinnerMonth.getSelectedItem().toString();
        double totalChargesSen = 0;

        // Cumulative block processing layout math logic
        if (units <= 200) {
            totalChargesSen = units * 21.8;
        } else if (units <= 300) {
            totalChargesSen = (200 * 21.8) + ((units - 200) * 33.4);
        } else if (units <= 600) {
            totalChargesSen = (200 * 21.8) + (100 * 33.4) + ((units - 300) * 51.6);
        } else {
            totalChargesSen = (200 * 21.8) + (100 * 33.4) + (300 * 51.6) + ((units - 600) * 54.6);
        }

        double totalChargesRm = totalChargesSen / 100.0;
        double rebateAmount = totalChargesRm * (selectedRebateProgress / 100.0);
        double finalCostRm = totalChargesRm - rebateAmount;

        // Set output formatting
        tvTotalCharges.setText(String.format("Total Charges: RM %.2f", totalChargesRm));
        tvFinalCost.setText(String.format("Final Cost (After Rebate): RM %.2f", finalCostRm));

        // Save into local SQL Database
        boolean isInserted = dbHelper.insertData(month, units, selectedRebateProgress, totalChargesRm, finalCostRm);
        if (isInserted) {
            Toast.makeText(this, "Calculation saved to database!", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Failed to save calculation.", Toast.LENGTH_SHORT).show();
        }
    }
}