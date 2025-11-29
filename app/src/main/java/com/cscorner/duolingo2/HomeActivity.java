package com.cscorner.duolingo2;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.net.ConnectivityManager;
import android.os.Bundle;
import android.os.Handler;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.cscorner.duolingo2.Fragment.CourseFragment;
import com.cscorner.duolingo2.Fragment.EducationFragment;
import com.cscorner.duolingo2.Fragment.EntertainmentFragment;
import com.cscorner.duolingo2.Fragment.MaterialFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;

public class HomeActivity extends AppCompatActivity implements BottomNavigationView.OnNavigationItemSelectedListener {

    private boolean doubleTapToExit = false;
    private SharedPreferences preferences;
    private SharedPreferences.Editor editor;
    private BottomNavigationView bottomNavigationView;

    private final EducationFragment educationFragment = new EducationFragment();
    private final CourseFragment myCoursesFragment = new CourseFragment();
    private final EntertainmentFragment entertainmentFragment = new EntertainmentFragment();
    private final MaterialFragment materialFragment = new MaterialFragment();

    private NetworkChangeReceiver networkChangeReceiver;
    private int selectedItemId = R.id.homebottomnavEducation;

    // ✅ Google Sign-In client
    private GoogleSignInClient googleSignInClient;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {

        ThemeHelper.applyTheme(this);

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        preferences = getSharedPreferences("UserSession", MODE_PRIVATE);
        editor = preferences.edit();

        // ✅ Configure Google Sign In client
        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestEmail()
                .build();
        googleSignInClient = GoogleSignIn.getClient(this, gso);

        if (preferences.getBoolean("isFirstTime", true)) {
            showWelcomeDialog();
        }

        bottomNavigationView = findViewById(R.id.homeBottomNavigationview);
        bottomNavigationView.setOnNavigationItemSelectedListener(this);

        if (savedInstanceState != null) {
            selectedItemId = savedInstanceState.getInt("SELECTED_ITEM_ID", R.id.homebottomnavEducation);
        }

        bottomNavigationView.setSelectedItemId(selectedItemId);
        onNavigationItemSelected(bottomNavigationView.getMenu().findItem(selectedItemId));

        requestAppPermissions();
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt("SELECTED_ITEM_ID", selectedItemId);
    }

    private void showWelcomeDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Duolingo2")
                .setMessage("Welcome to Duolingo")
                .setPositiveButton("Thank you", (dialog, which) -> dialog.dismiss())
                .show();
        editor.putBoolean("isFirstTime", false).apply();
    }

    private void requestAppPermissions() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS) != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(
                    this,
                    new String[]{
                            Manifest.permission.CAMERA,
                            Manifest.permission.READ_EXTERNAL_STORAGE,
                            Manifest.permission.WRITE_EXTERNAL_STORAGE,
                            Manifest.permission.SEND_SMS
                    },
                    100
            );
        }
    }

    @Override
    protected void onStart() {
        super.onStart();
        networkChangeReceiver = new NetworkChangeReceiver();
        registerReceiver(networkChangeReceiver, new IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION));
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (networkChangeReceiver != null) {
            unregisterReceiver(networkChangeReceiver);
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.home_menu, menu);

        int nightMode = AppCompatDelegate.getDefaultNightMode();
        MenuItem themeItem = menu.findItem(R.id.menuThemeSwitch);

        if (nightMode == AppCompatDelegate.MODE_NIGHT_YES) {
            themeItem.setIcon(R.drawable.ic_baseline_dark_mode_24);
        } else {
            themeItem.setIcon(R.drawable.ic_baseline_light_mode_24);
        }

        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.menuMyProfile) {
            startActivity(new Intent(this, MyProfileActivity.class));
            overridePendingTransition(android.R.anim.slide_in_left, android.R.anim.slide_out_right);

        } else if (id == R.id.menuSettings) {
            Toast.makeText(this, "Settings Clicked", Toast.LENGTH_SHORT).show();

        } else if (id == R.id.menuContactUs) {
            startActivity(new Intent(this, ContactUsActivity.class));

        } else if (id == R.id.menuAboutUs) {
            Toast.makeText(this, "About Us Clicked", Toast.LENGTH_SHORT).show();

        } else if (id == R.id.menuLogout) {
            showLogoutDialog();

        } else if (id == R.id.menuScanner) {
            Toast.makeText(this, "Scan the QR", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(HomeActivity.this, QRcodeScannerActivity.class));

        } else if (id == R.id.menuThemeSwitch) {
            ThemeHelper.toggleTheme(this);
        }

        return true;
    }

    private void showLogoutDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Are you sure you want to logout?")
                .setPositiveButton("Cancel", (dialog, which) -> dialog.dismiss())
                .setNegativeButton("Logout", (dialog, which) -> {

                    // ✅ Clear session
                    editor.clear();
                    editor.putBoolean("islogin", false);
                    editor.apply();

                    // ✅ Sign out from Google
                    googleSignInClient.signOut().addOnCompleteListener(this, task -> {
                        Intent intent = new Intent(HomeActivity.this, LoginActivity.class);
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                        finish();
                    });

                })
                .show();
    }

    @Override
    public void onBackPressed() {
        if (doubleTapToExit) {
            finishAffinity();
        } else {
            Toast.makeText(this, "Press again to exit", Toast.LENGTH_SHORT).show();
            doubleTapToExit = true;
            new Handler().postDelayed(() -> doubleTapToExit = false, 2000);
        }
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem menuItem) {
        int id = menuItem.getItemId();
        selectedItemId = id;

        if (id == R.id.homebottomnavEducation) {
            getSupportFragmentManager().beginTransaction().replace(R.id.homeframelayout, educationFragment).commit();

        } else if (id == R.id.homebottomnavMycource) {
            getSupportFragmentManager().beginTransaction().replace(R.id.homeframelayout, myCoursesFragment).commit();

        } else if (id == R.id.homebottomnaventertainment) {
            getSupportFragmentManager().beginTransaction().replace(R.id.homeframelayout, entertainmentFragment).commit();

        } else if (id == R.id.homebottomnavmaterial) {
            getSupportFragmentManager().beginTransaction().replace(R.id.homeframelayout, materialFragment).commit();
        }
        return true;
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 100) {
            boolean allGranted = true;
            for (int grantResult : grantResults) {
                if (grantResult != PackageManager.PERMISSION_GRANTED) {
                    allGranted = false;
                    break;
                }
            }
            if (allGranted) {
                Toast.makeText(this, "Permissions Granted", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Permissions Denied", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
