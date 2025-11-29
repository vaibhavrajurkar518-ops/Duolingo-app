package com.cscorner.duolingo2;

import android.app.Activity;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.google.zxing.BarcodeFormat;
import com.journeyapps.barcodescanner.BarcodeEncoder;

public class QRCodeGeneratorActivity extends Activity {

    ImageView ivMyQRCode;
    TextView tvMyQRCode;

    SharedPreferences preferences;
    SharedPreferences.Editor editor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_qrcode_generator);

        ivMyQRCode = findViewById(R.id.ivMyQRCode);

        // Initialize SharedPreferences
        preferences = getSharedPreferences("MyPrefs", MODE_PRIVATE);
        editor = preferences.edit();

        // Get username from preferences
        String username = preferences.getString("Username", "Welcome to Education App ");

        try {
            // Generate QR code
            BarcodeEncoder barcodeEncoder = new BarcodeEncoder();
            Bitmap bitmap = barcodeEncoder.encodeBitmap(username, BarcodeFormat.QR_CODE, 400, 400);

            // Display QR code and text
            ivMyQRCode.setImageBitmap(bitmap);
            tvMyQRCode.setText("Username: " + username);

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Username: " + e.toString(), Toast.LENGTH_SHORT).show();
        }
    }
}
