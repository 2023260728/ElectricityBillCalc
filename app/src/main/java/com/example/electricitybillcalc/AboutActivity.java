package com.example.electricitybillcalc;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class AboutActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);

        Button btnBack = findViewById(R.id.btnBackAbout);
        TextView tvGithubLink = findViewById(R.id.tvGithubLink);

        btnBack.setOnClickListener(v -> finish());

        String githubUrl = getString(R.string.github_url_value);
        tvGithubLink.setText(getString(R.string.github_link_format, githubUrl));
        tvGithubLink.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(githubUrl));
            startActivity(intent);
        });
    }
}