package com.example.individualassignment;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class DetailActivity extends AppCompatActivity {

    private EditText etDetailMonth, etDetailUnits, etDetailRebate;
    private TextView tvDetailTotalCharges, tvDetailFinalCost;
    private Button btnUpdate, btnDelete;
    private com.example.individualassignment.DatabaseHelper dbHelper;
    private String recordId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);
        setTitle("Modify Entry");

        dbHelper = new com.example.individualassignment.DatabaseHelper(this);
        recordId = getIntent().getStringExtra("RECORD_ID");

        etDetailMonth = findViewById(R.id.etDetailMonth);
        etDetailUnits = findViewById(R.id.etDetailUnits);
        etDetailRebate = findViewById(R.id.etDetailRebate);
        tvDetailTotalCharges = findViewById(R.id.tvDetailTotalCharges);
        tvDetailFinalCost = findViewById(R.id.tvDetailFinalCost);
        btnUpdate = findViewById(R.id.btnUpdate);
        btnDelete = findViewById(R.id.btnDelete);

        populateDetails();

        btnUpdate.setOnClickListener(v -> updateRecord());
        btnDelete.setOnClickListener(v -> deleteRecord());
    }

    private void populateDetails() {
        Cursor cursor = dbHelper.getAllData();
        while (cursor.moveToNext()) {
            if (cursor.getString(0).equals(recordId)) {
                etDetailMonth.setText(cursor.getString(1));
                etDetailUnits.setText(String.valueOf(cursor.getDouble(2)));
                etDetailRebate.setText(String.valueOf(cursor.getDouble(3)));
                tvDetailTotalCharges.setText(String.format("Total Charges: RM %.2f", cursor.getDouble(4)));
                tvDetailFinalCost.setText(String.format("Final Cost: RM %.2f", cursor.getDouble(5)));
                break;
            }
        }
        cursor.close();
    }

    private void updateRecord() {
        String month = etDetailMonth.getText().toString().trim();
        double units = Double.parseDouble(etDetailUnits.getText().toString().trim());
        double rebate = Double.parseDouble(etDetailRebate.getText().toString().trim());

        // Perform layout re-calculation steps
        double totalChargesSen = 0;
        if (units <= 200) totalChargesSen = units * 21.8;
        else if (units <= 300) totalChargesSen = (200 * 21.8) + ((units - 200) * 33.4);
        else if (units <= 600) totalChargesSen = (200 * 21.8) + (100 * 33.4) + ((units - 300) * 51.6);
        else totalChargesSen = (200 * 21.8) + (100 * 33.4) + (300 * 51.6) + ((units - 600) * 54.6);

        double totalChargesRm = totalChargesSen / 100.0;
        double finalCostRm = totalChargesRm - (totalChargesRm * (rebate / 100.0));

        dbHelper.updateData(recordId, month, units, rebate, totalChargesRm, finalCostRm);
        Toast.makeText(this, "Updated successfully!", Toast.LENGTH_SHORT).show();
        finish();
    }

    private void deleteRecord() {
        dbHelper.deleteData(recordId);
        Toast.makeText(this, "Deleted successfully!", Toast.LENGTH_SHORT).show();
        finish();
    }
}