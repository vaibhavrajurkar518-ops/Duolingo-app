package com.cscorner.duolingo2;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class CheckInternetActivity extends AppCompatActivity {

    private Button btnRetry;
    private TextView tvNoInternet;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.layout_no_internet);

        btnRetry = findViewById(R.id.btnRetry);
        tvNoInternet = findViewById(R.id.tvNoInternet);

        btnRetry.setOnClickListener(v -> {
            if (NetworkDetails.isNetworkAvailable(CheckInternetActivity.this)) {

                Intent intent = new Intent(CheckInternetActivity.this, HomeActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
                finish();
            } else {

                tvNoInternet.setText("Still no internet connection. Try again!");
            }
        });
    }

    @Override
    public void onBackPressed() {

        if (NetworkDetails.isNetworkAvailable(this)) {
            super.onBackPressed();
        } else {
            tvNoInternet.setText("No internet, cannot go back!");
        }
    }
}
