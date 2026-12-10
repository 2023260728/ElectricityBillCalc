package com.example.electricitybillcalc;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class DetailActivity extends AppCompatActivity {

    private int billId;
    private Spinner spinnerMonth;
    private EditText etUnits, etRebate;
    private TextView tvTotalCharges, tvFinalCost;
    private BillDatabaseHelper dbHelper;

    private final String[] months = {
            "Jan", "Feb", "Mar", "Apr", "May", "Jun",
            "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        dbHelper = new BillDatabaseHelper(this);
        billId = getIntent().getIntExtra("bill_id", -1);

        Button btnBack = findViewById(R.id.btnBackDetail);
        spinnerMonth = findViewById(R.id.spinnerDetailMonth);
        etUnits = findViewById(R.id.etDetailUnits);
        etRebate = findViewById(R.id.etDetailRebate);
        tvTotalCharges = findViewById(R.id.tvDetailTotalCharges);
        tvFinalCost = findViewById(R.id.tvDetailFinalCost);
        Button btnUpdate = findViewById(R.id.btnUpdateBill);
        Button btnDelete = findViewById(R.id.btnDeleteBill);

        btnBack.setOnClickListener(v -> finish());

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, months);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerMonth.setAdapter(adapter);

        loadRecord();

        btnUpdate.setOnClickListener(v -> updateRecord());
        btnDelete.setOnClickListener(v -> deleteRecord());
    }

    private void loadRecord() {
        BillDatabaseHelper.BillRecord record = dbHelper.getBillById(billId);
        if (record == null) {
            finish();
            return;
        }

        for (int i = 0; i < months.length; i++) {
            if (months[i].equals(record.month)) {
                spinnerMonth.setSelection(i);
                break;
            }
        }

        etUnits.setText(String.valueOf(record.units));
        etRebate.setText(String.valueOf((int) record.rebate));
        tvTotalCharges.setText(String.format(Locale.US,
                getString(R.string.total_charges_format), record.totalCharges));
        tvFinalCost.setText(String.format(Locale.US,
                getString(R.string.final_cost_format), record.finalCost));
    }

    private void updateRecord() {
        String unitStr = etUnits.getText().toString().trim();
        String rebateStr = etRebate.getText().toString().trim();

        if (unitStr.isEmpty()) {
            etUnits.setError("Please enter units (1 - 1000)");
            return;
        }
        double units = Double.parseDouble(unitStr);
        if (units < 1.0 || units > 1000.0) {
            etUnits.setError("Units must be between 1 and 1000 kWh");
            return;
        }

        int rebate = rebateStr.isEmpty() ? 0 : Integer.parseInt(rebateStr);
        if (rebate < 0 || rebate > 5) {
            etRebate.setError("Rebate must be between 0 and 5");
            return;
        }

        String month = (String) spinnerMonth.getSelectedItem();
        double totalCharges = BillCalculator.calculateTotalCharges(units);
        double finalCost = BillCalculator.calculateFinalCost(totalCharges, rebate);

        int rows = dbHelper.updateBill(billId, month, units, rebate, totalCharges, finalCost);
        if (rows > 0) {
            tvTotalCharges.setText(String.format(Locale.US,
                    getString(R.string.total_charges_format), totalCharges));
            tvFinalCost.setText(String.format(Locale.US,
                    getString(R.string.final_cost_format), finalCost));
            Toast.makeText(this, "Bill updated", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Update failed", Toast.LENGTH_SHORT).show();
        }
    }

    private void deleteRecord() {
        int rows = dbHelper.deleteBill(billId);
        if (rows > 0) {
            Toast.makeText(this, "Bill deleted", Toast.LENGTH_SHORT).show();
        }
        finish();
    }
}