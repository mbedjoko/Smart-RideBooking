package com.project.smart_ride_booking;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.hbb20.CountryCodePicker;

public class LoginPhoneNumberActivity extends AppCompatActivity {

    CountryCodePicker countryCodePicker;
    EditText phoneInput;
    Button sendOtpBtn;
    ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login_phone_number);

        // Initialize UI elements
        countryCodePicker = findViewById(R.id.login_countrycode);
        phoneInput = findViewById(R.id.login_mobile_number);
        sendOtpBtn = findViewById(R.id.send_otp_btn);
        progressBar = findViewById(R.id.login_progress_bar);

        progressBar.setVisibility(View.GONE); // Hide progress bar initially
        countryCodePicker.registerCarrierNumberEditText(phoneInput);

        sendOtpBtn.setOnClickListener((v) -> {
            progressBar.setVisibility(View.VISIBLE); // Show progress bar

            if (!countryCodePicker.isValidFullNumber()) {
                phoneInput.setError("Invalid phone number");
                progressBar.setVisibility(View.GONE); // Hide progress bar on error
                return;
            }

            String fullPhoneNumber = countryCodePicker.getFullNumberWithPlus(); // Get the full phone number with "+"

            // Show a toast message for debugging
            Toast.makeText(this, "Sending OTP to: " + fullPhoneNumber, Toast.LENGTH_SHORT).show();

            // Move to OTP verification page
            Intent intent = new Intent(LoginPhoneNumberActivity.this, LoginOtpActivity.class);
            intent.putExtra("phone", fullPhoneNumber);
            startActivity(intent);
            finish(); // Prevent going back to login screen
        });
    }
}
