package com.project.smart_ride_booking;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class SplashActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_splash);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Delay before switching to MainActivity (3 seconds)


        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            Intent intent = new Intent(SplashActivity.this, LoginPhoneNumberActivity.class);
            startActivity(intent);
            finish(); // Close SplashActivity so user can't go back to it
        }, 3000); // 3000ms = 3 seconds
        /*
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            SharedPreferences prefs = getSharedPreferences("smart_ride_prefs", MODE_PRIVATE);
            boolean isLoggedIn = prefs.getBoolean("is_logged_in", false);
            String lastScreen = prefs.getString("last_screen", "");

            Intent intent;

            if (!isLoggedIn) {
                intent = new Intent(SplashActivity.this, LoginPhoneNumberActivity.class);
            } else {
                switch (lastScreen) {
                    case "Home_screen_Driver":
                        intent = new Intent(SplashActivity.this, Home_screen_Driver.class);
                        break;
                    case "Home_screen_Customer":
                        intent = new Intent(SplashActivity.this, Home_screen_Customer.class);
                        break;
                    case "TestDriverMapsActivity":
                        intent = new Intent(SplashActivity.this, TestDriverMapsActivity.class);
                        break;
                    case "TestCustomerMapsActivity":
                        intent = new Intent(SplashActivity.this, TestCustomerMapsActivity.class);
                        break;
                    // Add other screens here if needed
                    default:
                        intent = new Intent(SplashActivity.this, MainActivity.class); // fallback
                }
            }

            startActivity(intent);
            finish();
        }, 3000);
        */


    }
}
