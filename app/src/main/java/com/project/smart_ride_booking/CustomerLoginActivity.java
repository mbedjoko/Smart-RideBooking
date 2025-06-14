package com.project.smart_ride_booking;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;

public class CustomerLoginActivity extends AppCompatActivity {

    private EditText mNameInput;
    private Button mLogin, mRegister;
    private ProgressBar mProgressBar;

    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_customer_login);

        mLogin = findViewById(R.id.Login);
        mRegister = findViewById(R.id.Register);
        mNameInput = findViewById(R.id.login_username);
        mProgressBar = findViewById(R.id.login_progress_bar);

        mAuth = FirebaseAuth.getInstance();

        // Login button logic
        mLogin.setOnClickListener(v -> {
            FirebaseUser currentUser = mAuth.getCurrentUser();

            if (currentUser == null) {
                Toast.makeText(CustomerLoginActivity.this,
                        "No user logged in. Please login with your phone first.",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            String uid = currentUser.getUid();

            // Reference to the 'name' field in the database for the logged-in driver
            DatabaseReference userNameRef = FirebaseDatabase.getInstance().getReference()
                    .child("Users").child("Customers").child(uid).child("name");

            mProgressBar.setVisibility(View.VISIBLE);
            userNameRef.get().addOnCompleteListener(task -> {
                mProgressBar.setVisibility(View.GONE);
                if (task.isSuccessful()) {
                    if (task.getResult().exists()) {
                        // User name exists, proceed to map activity
                        Intent intent = new Intent(CustomerLoginActivity.this, Home_screen_Customer.class);
                        intent.putExtra("USER_ID", uid);
                        startActivity(intent);
                        finish();
                    } else {
                        Toast.makeText(CustomerLoginActivity.this,
                                "No name found. Please register by entering your name first.",
                                Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(CustomerLoginActivity.this,
                            "Failed to check user information. Please try again.",
                            Toast.LENGTH_SHORT).show();
                }
            });
        });

        // Register button logic
        mRegister.setOnClickListener(v -> {
            String name = mNameInput.getText().toString().trim();

            if (name.isEmpty()) {
                Toast.makeText(CustomerLoginActivity.this,
                        "Please enter your name to register.",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            FirebaseUser currentUser = mAuth.getCurrentUser();

            if (currentUser == null) {
                Toast.makeText(CustomerLoginActivity.this,
                        "User not logged in. Please login with your phone first.",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            mProgressBar.setVisibility(View.VISIBLE);

            String userId = currentUser.getUid();
            DatabaseReference userRef = FirebaseDatabase.getInstance().getReference()
                    .child("Users").child("Customers").child(userId);

            HashMap<String, Object> userInfo = new HashMap<>();
            userInfo.put("name", name);
            userInfo.put("phone", currentUser.getPhoneNumber()); // optional field

            userRef.setValue(userInfo).addOnCompleteListener(task -> {
                mProgressBar.setVisibility(View.GONE);
                if (task.isSuccessful()) {
                    // Registration successful, go to map activity
                    Intent intent = new Intent(CustomerLoginActivity.this, Home_screen_Driver.class);
                    intent.putExtra("USER_ID", userId);
                    startActivity(intent);
                    finish();
                } else {
                    Toast.makeText(CustomerLoginActivity.this,
                            "Registration failed. Please try again.",
                            Toast.LENGTH_SHORT).show();
                }
            });
        });
    }
}
