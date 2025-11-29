package com.cscorner.duolingo2;

import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class EditProfileActivity extends AppCompatActivity {

    EditText etFullName, etUsername, etEmail, etMobile;
    Button btnSave, btnDelete;

    DBHelper dbHelper;
    String currentUsernameOrEmail;
    String currentPassword;

    private SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);

        etFullName = findViewById(R.id.etFullName);
        etUsername = findViewById(R.id.etUsername);
        etEmail = findViewById(R.id.etEmail);
        etMobile = findViewById(R.id.etMobile);
        btnSave = findViewById(R.id.btnSave);
        btnDelete = findViewById(R.id.btnDelete);

        dbHelper = new DBHelper(this);
        sharedPreferences = PreferenceManager.getDefaultSharedPreferences(this);

        currentUsernameOrEmail = getIntent().getStringExtra("usernameOrEmail");

        loadUserDetails();

        btnSave.setOnClickListener(v -> updateProfile());

        btnDelete.setOnClickListener(v -> deleteProfile());
    }

    private void loadUserDetails() {
        Cursor cursor = dbHelper.getUserDetails(currentUsernameOrEmail);
        if (cursor != null && cursor.moveToFirst()) {
            etFullName.setText(cursor.getString(cursor.getColumnIndexOrThrow(DBHelper.COLUMN_FULLNAME)));
            etUsername.setText(cursor.getString(cursor.getColumnIndexOrThrow(DBHelper.COLUMN_USERNAME)));
            etEmail.setText(cursor.getString(cursor.getColumnIndexOrThrow(DBHelper.COLUMN_EMAIL)));
            etMobile.setText(cursor.getString(cursor.getColumnIndexOrThrow(DBHelper.COLUMN_MOBILE)));

            currentPassword = cursor.getString(cursor.getColumnIndexOrThrow(DBHelper.COLUMN_PASSWORD));

            cursor.close();
        }
    }

    private void updateProfile() {
        String fullName = etFullName.getText().toString().trim();
        String username = etUsername.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String mobile = etMobile.getText().toString().trim();

        if (fullName.isEmpty() || username.isEmpty() || email.isEmpty()) {
            Toast.makeText(this, "Please fill all required fields", Toast.LENGTH_SHORT).show();
            return;
        }

        boolean updated = dbHelper.updateUser(
                currentUsernameOrEmail,
                fullName,
                email,
                mobile,
                username,
                currentPassword
        );

        if (updated) {
            // Save updated info to SharedPreferences
            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.putString("fullName", fullName);
            editor.putString("username", username);
            editor.putString("email", email);
            editor.putString("mobile", mobile);
            editor.apply();

            Toast.makeText(this, "Profile Updated Successfully", Toast.LENGTH_SHORT).show();

            // Set result OK and finish so MyProfileActivity reloads data
            Intent intent = new Intent();
            intent.putExtra("usernameOrEmail", username);
            setResult(RESULT_OK, intent);
            finish();
        } else {
            Toast.makeText(this, "Update Failed. Username or Email might already exist.", Toast.LENGTH_LONG).show();
        }
    }

    private void deleteProfile() {
        boolean deleted = dbHelper.deleteUser(currentUsernameOrEmail);

        if (deleted) {
            Toast.makeText(this, "Profile Deleted Successfully", Toast.LENGTH_SHORT).show();

            // Clear the shared preferences to end the session
            sharedPreferences.edit().clear().apply();

            Intent intent = new Intent(EditProfileActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        } else {
            Toast.makeText(this, "Failed to Delete Profile", Toast.LENGTH_SHORT).show();
        }
    }
}
