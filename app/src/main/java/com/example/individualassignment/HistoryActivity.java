package com.example.individualassignment;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;

public class HistoryActivity extends AppCompatActivity {

    private ListView listViewBills;
    private com.example.individualassignment.DatabaseHelper dbHelper;
    private ArrayList<String> displayList;
    private ArrayList<String> idList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);
        setTitle("Saved Calculations");

        listViewBills = findViewById(R.id.listViewBills);
        dbHelper = new com.example.individualassignment.DatabaseHelper(this);

        loadData();

        listViewBills.setOnItemClickListener((parent, view, position, id) -> {
            String selectedId = idList.get(position);
            Intent intent = new Intent(HistoryActivity.this, DetailActivity.class);
            intent.putExtra("RECORD_ID", selectedId);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadData(); // Refresh list if coming back from update/delete steps
    }

    private void loadData() {
        displayList = new ArrayList<>();
        idList = new ArrayList<>();
        Cursor cursor = dbHelper.getAllData();

        if (cursor.getCount() == 0) {
            displayList.add("No calculations found in history.");
        } else {
            while (cursor.moveToNext()) {
                idList.add(cursor.getString(0)); // ID column
                String month = cursor.getString(1);
                double finalCost = cursor.getDouble(5);
                displayList.add("Month: " + month + " | Cost: RM " + String.format("%.2f", finalCost));
            }
        }
        cursor.close();

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, displayList);
        listViewBills.setAdapter(adapter);
    }
}