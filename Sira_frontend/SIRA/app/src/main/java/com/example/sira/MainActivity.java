package com.example.sira;

import android.Manifest;
import android.app.role.RoleManager;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.provider.Telephony;
import android.view.Window;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsControllerCompat;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.NavigationUI;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    private static final int SMS_ROLE_REQUEST = 100;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);



        // 🔥 STEP 1: REQUEST PERMISSIONS FIRST
        requestSmsPermissions();

        // 🔥 STEP 2: REQUEST DEFAULT SMS ROLE
        requestSmsRole();

        // UI setup
        setupNavigation();
        setupStatusBar();
    }

    // ---------------- NAVIGATION ----------------
    private void setupNavigation() {

        NavHostFragment navHostFragment =
                (NavHostFragment) getSupportFragmentManager()
                        .findFragmentById(R.id.nav_host_fragment);

        if (navHostFragment != null) {

            NavController navController = navHostFragment.getNavController();

            BottomNavigationView bottomNav = findViewById(R.id.bottom_nav);

            NavigationUI.setupWithNavController(bottomNav, navController);
        }
    }

    // ---------------- STATUS BAR ----------------
    private void setupStatusBar() {

        Window window = getWindow();
        window.setStatusBarColor(android.graphics.Color.TRANSPARENT);

        WindowInsetsControllerCompat controller =
                WindowCompat.getInsetsController(window, window.getDecorView());

        controller.setAppearanceLightStatusBars(false);
    }

    // ---------------- PERMISSIONS ----------------
    private void requestSmsPermissions() {

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECEIVE_SMS)
                != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(this,
                    new String[]{
                            Manifest.permission.RECEIVE_SMS,
                            Manifest.permission.READ_SMS,
                            Manifest.permission.SEND_SMS
                    }, 101);
        }
    }

    // ---------------- SMS ROLE (IMPORTANT FIX) ----------------
    private void requestSmsRole() {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {

            RoleManager roleManager = getSystemService(RoleManager.class);

            if (roleManager != null && roleManager.isRoleAvailable(RoleManager.ROLE_SMS)) {

                if (!roleManager.isRoleHeld(RoleManager.ROLE_SMS)) {

                    Intent intent = roleManager.createRequestRoleIntent(RoleManager.ROLE_SMS);
                    startActivityForResult(intent, SMS_ROLE_REQUEST);
                }
            }

        } else {

            if (!getPackageName().equals(Telephony.Sms.getDefaultSmsPackage(this))) {

                Intent intent = new Intent(Telephony.Sms.Intents.ACTION_CHANGE_DEFAULT);
                intent.putExtra(Telephony.Sms.Intents.EXTRA_PACKAGE_NAME, getPackageName());
                startActivity(intent);
            }
        }
    }
}