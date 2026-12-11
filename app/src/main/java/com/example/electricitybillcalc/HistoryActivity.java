package com.example.electricitybillcalc;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class HistoryActivity extends AppCompatActivity {

    private ListView listViewBills;
    private BillDatabaseHelper dbHelper;
    private List<BillDatabaseHelper.BillRecord> billsList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        dbHelper = new BillDatabaseHelper(this);

        Button btnBack = findViewById(R.id.btnBackHistory);
        listViewBills = findViewById(R.id.listViewBills);

        btnBack.setOnClickListener(v -> finish());

        listViewBills.setOnItemClickListener((parent, view, position, id) -> {
            BillDatabaseHelper.BillRecord selected = billsList.get(position);
            Intent intent = new Intent(HistoryActivity.this, DetailActivity.class);
            intent.putExtra("bill_id", selected.id);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadBills();
    }

    private void loadBills() {
        billsList = dbHelper.getAllBills();
        List<String> items = new ArrayList<>();
        for (BillDatabaseHelper.BillRecord bill : billsList) {
            items.add(String.format(Locale.US, "%s  -  RM %.2f", bill.month, bill.finalCost));
        }
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                items
        );
        listViewBills.setAdapter(adapter);
    }
}