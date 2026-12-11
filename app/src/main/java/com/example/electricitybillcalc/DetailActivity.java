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

    private Spinner spinnerMonth;
    private EditText etUnits, etRebate;
    private TextView tvTotalCharges, tvFinalCost;
    private BillDatabaseHelper dbHelper;
    private int billId = -1;

    private final String[] months = {
            "Jan", "Feb", "Mar", "Apr", "May", "Jun",
            "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        dbHelper = new BillDatabaseHelper(this);

        Button btnBack = findViewById(R.id.btnBackDetail);
        spinnerMonth = findViewById(R.id.spinnerDetailMonth);
        etUnits = findViewById(R.id.etDetailUnits);
        etRebate = findViewById(R.id.etDetailRebate);
        tvTotalCharges = findViewById(R.id.tvDetailTotalCharges);
        tvFinalCost = findViewById(R.id.tvDetailFinalCost);
        Button btnUpdate = findViewById(R.id.btnUpdateBill);
        Button btnDelete = findViewById(R.id.btnDeleteBill);

        btnBack.setOnClickListener(v -> finish());

        ArrayAdapter<String> monthAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                months
        );
        monthAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerMonth.setAdapter(monthAdapter);

        billId = getIntent().getIntExtra("bill_id", -1);
        if (billId == -1) {
            Toast.makeText(this, "Invalid bill record", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        loadBillDetails();

        btnUpdate.setOnClickListener(v -> updateRecord());
        btnDelete.setOnClickListener(v -> deleteRecord());
    }

    private void loadBillDetails() {
        BillDatabaseHelper.BillRecord record = dbHelper.getBillById(billId);
        if (record == null) {
            Toast.makeText(this, "Bill record not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        for (int i = 0; i < months.length; i++) {
            if (months[i].equals(record.month)) {
                spinnerMonth.setSelection(i);
                break;
            }
        }

        etUnits.setText(String.format(Locale.US, "%.2f", record.units));
        etRebate.setText(String.valueOf(record.rebate));
        tvTotalCharges.setText(String.format(
                Locale.US,
                getString(R.string.total_charges_format),
                record.totalCharges
        ));
        tvFinalCost.setText(String.format(
                Locale.US,
                getString(R.string.final_cost_rebate_format),
                record.finalCost
        ));
    }

    private void updateRecord() {
        String unitStr = etUnits.getText().toString().trim();
        String rebateStr = etRebate.getText().toString().trim();

        if (unitStr.isEmpty()) {
            etUnits.setError("Please enter electricity units (1 - 1000 kWh)");
            etUnits.requestFocus();
            return;
        }

        double units;
        try {
            units = Double.parseDouble(unitStr);
        } catch (NumberFormatException e) {
            etUnits.setError("Please enter a valid number");
            etUnits.requestFocus();
            return;
        }

        if (units < 1.0 || units > 1000.0) {
            etUnits.setError("Units must be between 1 and 1000 kWh");
            etUnits.requestFocus();
            return;
        }

        int rebate;
        try {
            rebate = rebateStr.isEmpty() ? 0 : Integer.parseInt(rebateStr);
        } catch (NumberFormatException e) {
            etRebate.setError("Please enter a whole number (0 - 5%)");
            etRebate.requestFocus();
            return;
        }

        if (rebate < 0 || rebate > 5) {
            etRebate.setError("Rebate must be between 0 and 5%");
            etRebate.requestFocus();
            return;
        }

        String month = (String) spinnerMonth.getSelectedItem();
        BillDatabaseHelper.BillRecord duplicateMonth = dbHelper.getBillByMonth(month);
        if (duplicateMonth != null && duplicateMonth.id != billId) {
            Toast.makeText(
                    this,
                    month + " already has a saved bill. Edit or delete that record instead.",
                    Toast.LENGTH_LONG
            ).show();
            return;
        }

        double totalCharges = BillCalculator.calculateTotalCharges(units);
        double finalCost = BillCalculator.calculateFinalCost(totalCharges, rebate);

        int rows = dbHelper.updateBill(billId, month, units, rebate, totalCharges, finalCost);
        if (rows > 0) {
            tvTotalCharges.setText(String.format(
                    Locale.US,
                    getString(R.string.total_charges_format),
                    totalCharges
            ));
            tvFinalCost.setText(String.format(
                    Locale.US,
                    getString(R.string.final_cost_rebate_format),
                    finalCost
            ));
            Toast.makeText(this, "Bill updated", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Update failed", Toast.LENGTH_SHORT).show();
        }
    }

    private void deleteRecord() {
        int rows = dbHelper.deleteBill(billId);
        if (rows > 0) {
            Toast.makeText(this, "Bill deleted", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Delete failed", Toast.LENGTH_SHORT).show();
        }
    }
}