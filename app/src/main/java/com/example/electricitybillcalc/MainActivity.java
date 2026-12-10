package com.example.electricitybillcalc;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Button btnCalc = findViewById(R.id.btnOpenCalculator);
        Button btnHistory = findViewById(R.id.btnOpenHistory);
        Button btnAbout = findViewById(R.id.btnOpenAbout);
        Button btnExit = findViewById(R.id.btnExitMain);

        btnCalc.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, CalculatorActivity.class)));

        btnHistory.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, HistoryActivity.class)));

        btnAbout.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, AboutActivity.class)));

        btnExit.setOnClickListener(v -> finishAffinity());
    }
}