    package com.project.smart_ride_booking;

    import android.content.Intent;
    import android.os.Bundle;

    import androidx.appcompat.app.AppCompatActivity;

    import android.widget.Button;

    public class MainActivity extends AppCompatActivity {

        private Button  mDriver, mCustomer;
        @Override
        protected void onCreate(Bundle savedInstanceState) {
            super.onCreate(savedInstanceState);
            setContentView(R.layout.activity_main);

            mDriver = findViewById(R.id.driver);
            mCustomer = findViewById(R.id.customer);

            //
            mDriver.setOnClickListener(view -> {
                Intent intent = new Intent(MainActivity.this, DriverLoginActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
                finish(); // Optional: remove if you want to keep MainActivity in back stack

            });

            mCustomer.setOnClickListener(view -> {
                Intent intent = new Intent(MainActivity.this, CustomerLoginActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
                finish(); // Optional: remove if you want to keep MainActivity in back stack
            });
            }
        }
