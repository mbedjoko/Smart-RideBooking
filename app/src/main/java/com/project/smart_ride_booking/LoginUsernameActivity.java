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

import com.project.smart_ride_booking.model.UserModel;
import com.project.smart_ride_booking.utils.FirebaseUtil;

public class LoginUsernameActivity extends AppCompatActivity {

    private EditText usernameInput;
    private ProgressBar progressBar;
    private Button letMeInBtn;
    private String phoneNumber;
    private UserModel userModel;
    private final FirebaseAuth mAuth = FirebaseAuth.getInstance();



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login_username);

        usernameInput = findViewById(R.id.login_username);
        progressBar = findViewById(R.id.login_progress_bar);
        letMeInBtn = findViewById(R.id.login_let_me_in_btn);

        phoneNumber = getIntent().getStringExtra("phone");
        getUsername();

        letMeInBtn.setOnClickListener((v ->{
            setUsername();
        }));
    }

    void setUsername() {
        String username = usernameInput.getText().toString().trim();
        if (username.isEmpty() || username.length() < 3) {
            usernameInput.setError("Username must be at least 3 characters long");
            return;
        }

        setInProgress(true);

        if (userModel != null) {
            userModel.setUsername(username);
        } else {
            userModel = new UserModel(phoneNumber, username, System.currentTimeMillis());
        }

        // Save to Realtime Database under users/{uid}
        FirebaseUtil.currentUserDetails().setValue(userModel).addOnCompleteListener(task -> {
            setInProgress(false);
            if (task.isSuccessful()) {
                Intent intent = new Intent(LoginUsernameActivity.this, MapActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            } else {
                Toast.makeText(LoginUsernameActivity.this, "Failed to save username", Toast.LENGTH_SHORT).show();
            }
        });
    }

    void getUsername() {
        setInProgress(true);

        // Read from users/{uid}
        FirebaseUtil.currentUserDetails().get().addOnCompleteListener(task -> {
            setInProgress(false);
            if (task.isSuccessful() && task.getResult().exists()) {
                userModel = task.getResult().getValue(UserModel.class);
                if (userModel != null && userModel.getUsername() != null) {
                    usernameInput.setText(userModel.getUsername());
                }
            }
        });
    }


    private void setInProgress(boolean inProgress) {
        if(inProgress){
            progressBar.setVisibility(View.VISIBLE);
            letMeInBtn.setVisibility(View.GONE);
        }else{

        progressBar.setVisibility(inProgress ? View.VISIBLE : View.GONE);
        letMeInBtn.setVisibility(inProgress ? View.GONE : View.VISIBLE);
    }
        }
}
