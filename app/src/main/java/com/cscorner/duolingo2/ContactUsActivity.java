package com.cscorner.duolingo2;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.telephony.SmsManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

public class ContactUsActivity extends AppCompatActivity {

    private EditText etName, etEmail, etMessage;
    private EditText etSmsMessage;
    private Button btnSendEmail, btnSendSMS;

    private static final int SMS_PERMISSION_REQUEST = 101;
    private static final String FIXED_PHONE_NUMBER = "9226019564";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_contact_us);


        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etMessage = findViewById(R.id.etMessage);
        btnSendEmail = findViewById(R.id.btnSendEmail);


        etSmsMessage = findViewById(R.id.etSmsMessage);
        btnSendSMS = findViewById(R.id.btnSendSMS);


        btnSendEmail.setOnClickListener(v -> sendEmail());
        btnSendSMS.setOnClickListener(v -> sendSMS());
    }


    private void sendEmail() {
        String name = etName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String message = etMessage.getText().toString().trim();

        if (name.isEmpty() || email.isEmpty() || message.isEmpty()) {
            Toast.makeText(this, "Please fill all email fields", Toast.LENGTH_SHORT).show();
            return;
        }

        String subject = "Message from " + name;
        String body = "From: " + name + "\nEmail: " + email + "\n\n" + message;

        try {
            Intent intent = new Intent(Intent.ACTION_SEND);
            intent.setType("text/plain");
            intent.putExtra(Intent.EXTRA_EMAIL, new String[]{"vaibhairajurkar518@gmail.com"});
            intent.putExtra(Intent.EXTRA_SUBJECT, subject);
            intent.putExtra(Intent.EXTRA_TEXT, body);

            intent.setPackage("com.google.android.gm");
            startActivity(intent);

        } catch (Exception e) {

            Intent chooserIntent = new Intent(Intent.ACTION_SEND);
            chooserIntent.setType("message/rfc822");
            chooserIntent.putExtra(Intent.EXTRA_EMAIL, new String[]{"vaibhairajurkar518@gmail.com"});
            chooserIntent.putExtra(Intent.EXTRA_SUBJECT, subject);
            chooserIntent.putExtra(Intent.EXTRA_TEXT, body);

            startActivity(Intent.createChooser(chooserIntent, "Send Email"));
        }
    }


    private void sendSMS() {
        String smsMessage = etSmsMessage.getText().toString().trim();

        if (smsMessage.isEmpty()) {
            Toast.makeText(this, "Please enter a message", Toast.LENGTH_SHORT).show();
            return;
        }


        if (ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.SEND_SMS}, SMS_PERMISSION_REQUEST);
        } else {
            try {
                SmsManager smsManager = SmsManager.getDefault();
                smsManager.sendTextMessage(FIXED_PHONE_NUMBER, null, smsMessage, null, null);
                Toast.makeText(this, "SMS sent to " + FIXED_PHONE_NUMBER, Toast.LENGTH_SHORT).show();
            } catch (Exception e) {
                Toast.makeText(this, "Failed to send SMS: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        }
    }


    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == SMS_PERMISSION_REQUEST) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                sendSMS();
            } else {
                Toast.makeText(this, "SMS Permission Denied", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
