package com.cscorner.duolingo2;

import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.android.material.button.MaterialButton;

public class MyProfileActivity extends AppCompatActivity {

    private ImageView ivProfilePic;
    private ImageButton btnChangePhoto, btnEditProfile, btnDeleteProfile;
    private TextView tvFullName, tvUsername, tvEmail, tvMobile;
    private MaterialButton btnLogout;

    private SharedPreferences sharedPreferences;
    private DBHelper dbHelper;

    private static final int EDIT_PROFILE_REQUEST_CODE = 100;
    private static final int STORAGE_PERMISSION_CODE = 200;

    private ActivityResultLauncher<Intent> galleryLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_profile);

        // Bind views
        ivProfilePic = findViewById(R.id.ivProfilePic);
        btnChangePhoto = findViewById(R.id.btnChangePhoto);
        btnEditProfile = findViewById(R.id.btnEditProfile);
        btnDeleteProfile = findViewById(R.id.btnDeleteProfile);
        tvFullName = findViewById(R.id.tvFullName);
        tvUsername = findViewById(R.id.tvUsername);
        tvEmail = findViewById(R.id.tvEmail);
        tvMobile = findViewById(R.id.tvMobile);
        btnLogout = findViewById(R.id.btnLogout);

        sharedPreferences = getSharedPreferences("UserSession", MODE_PRIVATE);
        dbHelper = new DBHelper(this);

        // Load and display user data
        loadUserData();

        // ✅ Launcher to get gallery result
        galleryLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        Uri selectedImage = result.getData().getData();
                        if (selectedImage != null) {
                            ivProfilePic.setImageURI(selectedImage);

                            // Save image URI to SharedPreferences so it persists
                            SharedPreferences.Editor editor = sharedPreferences.edit();
                            editor.putString("profilePicUri", selectedImage.toString());
                            editor.apply();
                        }
                    }
                }
        );

        btnChangePhoto.setOnClickListener(v -> checkPermissionAndOpenGallery());

        btnEditProfile.setOnClickListener(v -> {
            String username = sharedPreferences.getString("username", null);
            if (username != null) {
                Intent intent = new Intent(MyProfileActivity.this, EditProfileActivity.class);
                intent.putExtra("usernameOrEmail", username);
                startActivityForResult(intent, EDIT_PROFILE_REQUEST_CODE);
            } else {
                Toast.makeText(this, "Username not found", Toast.LENGTH_SHORT).show();
            }
        });

        btnDeleteProfile.setOnClickListener(v -> showDeleteConfirmationDialog());
        btnLogout.setOnClickListener(v -> showLogoutConfirmationDialog());
    }

    // ✅ Ask permission & open gallery
    private void checkPermissionAndOpenGallery() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_MEDIA_IMAGES)
                    == android.content.pm.PackageManager.PERMISSION_GRANTED) {
                openGallery();
            } else {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.READ_MEDIA_IMAGES},
                        STORAGE_PERMISSION_CODE);
            }
        } else {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
                    == android.content.pm.PackageManager.PERMISSION_GRANTED) {
                openGallery();
            } else {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.READ_EXTERNAL_STORAGE},
                        STORAGE_PERMISSION_CODE);
            }
        }
    }

    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        galleryLauncher.launch(intent);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == STORAGE_PERMISSION_CODE) {
            if (grantResults.length > 0 && grantResults[0] == android.content.pm.PackageManager.PERMISSION_GRANTED) {
                openGallery();
            } else {
                Toast.makeText(this, "Permission denied!", Toast.LENGTH_SHORT).show();
            }
        }
    }

    // ---------------- Existing Code ---------------- //

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == EDIT_PROFILE_REQUEST_CODE && resultCode == RESULT_OK) {
            loadUserData();  // reload data after edit
            Toast.makeText(this, "Profile updated", Toast.LENGTH_SHORT).show();
        }
    }

    private void loadUserData() {
        String usernameOrEmail = sharedPreferences.getString("username", null);

        if (usernameOrEmail != null) {
            Cursor cursor = dbHelper.getUserDetails(usernameOrEmail);
            if (cursor != null && cursor.moveToFirst()) {
                String fullName = cursor.getString(cursor.getColumnIndexOrThrow(DBHelper.COLUMN_FULLNAME));
                String username = cursor.getString(cursor.getColumnIndexOrThrow(DBHelper.COLUMN_USERNAME));
                String email = cursor.getString(cursor.getColumnIndexOrThrow(DBHelper.COLUMN_EMAIL));
                String mobile = cursor.getString(cursor.getColumnIndexOrThrow(DBHelper.COLUMN_MOBILE));
                cursor.close();

                tvFullName.setText(fullName);
                tvUsername.setText(username);
                tvEmail.setText(email);
                tvMobile.setText(mobile);

                SharedPreferences.Editor editor = sharedPreferences.edit();
                editor.putString("fullName", fullName);
                editor.putString("username", username);
                editor.putString("email", email);
                editor.putString("mobile", mobile);
                editor.apply();
            }
        } else {
            // fallback from prefs
            tvFullName.setText(sharedPreferences.getString("fullName", "John Doe"));
            tvUsername.setText(sharedPreferences.getString("username", "johndoe"));
            tvEmail.setText(sharedPreferences.getString("email", "johndoe@example.com"));
            tvMobile.setText(sharedPreferences.getString("mobile", "+91 9876543210"));
        }

        // ✅ Always load profile picture LAST
        String profilePicUri = sharedPreferences.getString("profilePicUri", null);
        if (profilePicUri != null) {
            ivProfilePic.setImageURI(Uri.parse(profilePicUri));
        } else {
            ivProfilePic.setImageResource(R.drawable.duolingo);
        }
    }

    private void showDeleteConfirmationDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Delete Profile")
                .setMessage("Are you sure you want to delete your profile? This cannot be undone.")
                .setPositiveButton("Delete", (dialog, which) -> {
                    String username = sharedPreferences.getString("username", null);
                    if (username != null && dbHelper.deleteUser(username)) {
                        Toast.makeText(this, "Profile deleted", Toast.LENGTH_SHORT).show();
                        clearUserDataAndLogout();
                    } else {
                        Toast.makeText(this, "Error deleting profile", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showLogoutConfirmationDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Do you really want to logout?")
                .setPositiveButton("Logout", (dialog, which) -> clearUserDataAndLogout())
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void clearUserDataAndLogout() {
        SharedPreferences.Editor editor = sharedPreferences.edit();

        // ✅ Keep profilePicUri safe
        String savedPic = sharedPreferences.getString("profilePicUri", null);

        editor.clear(); // clear all first
        if (savedPic != null) {
            editor.putString("profilePicUri", savedPic); // restore picture
        }

        editor.putBoolean("islogin", false);
        editor.apply();

        Toast.makeText(this, "Logged out", Toast.LENGTH_SHORT).show();

        Intent intent = new Intent(MyProfileActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
