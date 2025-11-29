package com.cscorner.duolingo2;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.google.zxing.integration.android.IntentIntegrator;
import com.google.zxing.integration.android.IntentResult;

public class QRcodeScannerActivity extends Activity {

    Button btnScanner;
    TextView tvScannerData;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_qrcode_scanner);

        btnScanner = findViewById(R.id.btnScan);
        tvScannerData = findViewById(R.id.tvScannerData);

        btnScanner.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                IntentIntegrator integrator = new IntentIntegrator(QRcodeScannerActivity.this);
                integrator.setPrompt("Scan QR Code");
                integrator.setBeepEnabled(true);
                integrator.setOrientationLocked(true); // lock to portrait
                integrator.setCaptureActivity(PortraitCaptureActivity.class); // optional for forcing portrait
                integrator.initiateScan();
            }
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        IntentResult intentResult = IntentIntegrator.parseActivityResult(requestCode, resultCode, data);

        if (intentResult != null) {
            if (intentResult.getContents() != null) {
                String result = intentResult.getContents();
                tvScannerData.setText(result);
                Toast.makeText(this, "Result: " + result, Toast.LENGTH_SHORT).show();
            } else {
                tvScannerData.setText("Scan Cancelled or No user");
                Toast.makeText(this, "Scan Cancelled", Toast.LENGTH_SHORT).show();
            }
        } else {
            super.onActivityResult(requestCode, resultCode, data);
        }
    }
}
