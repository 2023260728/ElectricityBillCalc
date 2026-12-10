package com.example.electricitybillcalc;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class CalculatorActivity extends AppCompatActivity {

    private Spinner spinnerMonth;
    private EditText etUnits;
    private SeekBar seekBarRebate;
    private TextView tvRebateLabel, tvTotalCharges, tvFinalCost;
    private BillDatabaseHelper dbHelper;

    private final String[] months = {
            "Jan", "Feb", "Mar", "Apr", "May", "Jun",
            "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_calculator);

        dbHelper = new BillDatabaseHelper(this);

        Button btnBack = findViewById(R.id.btnBackCalc);
        spinnerMonth = findViewById(R.id.spinnerMonth);
        etUnits = findViewById(R.id.etUnits);
        seekBarRebate = findViewById(R.id.seekBarRebate);
        tvRebateLabel = findViewById(R.id.tvRebateLabel);
        Button btnComputeSave = findViewById(R.id.btnComputeSave);
        tvTotalCharges = findViewById(R.id.tvTotalCharges);
        tvFinalCost = findViewById(R.id.tvFinalCost);

        btnBack.setOnClickListener(v -> finish());

        ArrayAdapter<String> monthAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, months);
        monthAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerMonth.setAdapter(monthAdapter);

        seekBarRebate.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                tvRebateLabel.setText(String.format(Locale.US,
                        getString(R.string.label_rebate_format), progress));
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) { }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) { }
        });

        btnComputeSave.setOnClickListener(v -> calculateAndSave());
    }

    private void calculateAndSave() {
        String unitStr = etUnits.getText().toString().trim();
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

        String selectedMonth = (String) spinnerMonth.getSelectedItem();
        int rebate = seekBarRebate.getProgress();

        double totalCharges = BillCalculator.calculateTotalCharges(units);
        double finalCost = BillCalculator.calculateFinalCost(totalCharges, rebate);

        tvTotalCharges.setText(String.format(Locale.US,
                getString(R.string.total_charges_format), totalCharges));
        tvFinalCost.setText(String.format(Locale.US,
                getString(R.string.final_cost_rebate_format), finalCost));

        long rowId = dbHelper.insertBill(selectedMonth, units, rebate, totalCharges, finalCost);
        if (rowId != -1) {
            Toast.makeText(this, "Saved bill for " + selectedMonth, Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Error saving bill", Toast.LENGTH_SHORT).show();
        }
    }
}