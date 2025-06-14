package com.project.smart_ride_booking;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.google.android.gms.common.api.Status;
import com.google.android.libraries.places.api.Places;
import com.google.android.libraries.places.api.model.Place;
import com.google.android.libraries.places.widget.AutocompleteSupportFragment;
import com.google.android.libraries.places.widget.listener.PlaceSelectionListener;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.project.smart_ride_booking.databinding.ActivityHomeScreenBinding;

import java.util.Arrays;

public class Home_screen_Customer extends AppCompatActivity {

    ActivityHomeScreenBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityHomeScreenBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // ✅ Get current Firebase user ID
        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();

        // Initialize Google Places API
        if (!Places.isInitialized()) {
            Places.initialize(getApplicationContext(), "AIzaSyA8e5jKvVO5YQJ2sT37hjWvtO1KfRFj1RM");
        }

        // Find the AutocompleteSupportFragment
        AutocompleteSupportFragment autocompleteFragment = (AutocompleteSupportFragment)
                getSupportFragmentManager().findFragmentById(R.id.autoCompleteFragment);

        if (autocompleteFragment != null) {
            autocompleteFragment.setPlaceFields(Arrays.asList(Place.Field.ID, Place.Field.NAME, Place.Field.LAT_LNG));

            // Set a listener when a place is selected
            autocompleteFragment.setOnPlaceSelectedListener(new PlaceSelectionListener() {
                @Override
                public void onPlaceSelected(@NonNull Place place) {
                    Log.i("PlaceSelected", "Place: " + place.getName() + ", ID: " + place.getId());

                    // ✅ Redirect to DriverMapActivity with selected location and userId
                    Intent intent = new Intent(Home_screen_Customer.this, TestCustomerMapsActivity.class);
                    intent.putExtra("place_lat_lng", place.getLatLng());
                    intent.putExtra("USER_ID", userId);  // ✅ Pass user ID
                    startActivity(intent);
                }

                @Override
                public void onError(@NonNull Status status) {
                    Log.e("PlaceError", "An error occurred: " + status);
                }
            });
        }

        // Set the default fragment
        replaceFragment(new HomeFragment());

        // Bottom Navigation
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottomNavigationView);
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.home) {
                replaceFragment(new HomeFragment());
            } else if (itemId == R.id.services) {
                Intent servicesIntent = new Intent(Home_screen_Customer.this, activity_test_services.class);
                startActivity(servicesIntent);
            } else if (itemId == R.id.activity) {
                Intent accountIntent = new Intent(Home_screen_Customer.this, activity_test_activities.class);
                startActivity(accountIntent);
            } else if (itemId == R.id.account) {
                Intent accountIntent = new Intent(Home_screen_Customer.this, activity_profile.class);
                startActivity(accountIntent);
            }
            return true;
        });

        // ✅ Handle click on search bar container to go directly to map
        binding.autoCompleteFragment.setOnClickListener(view -> {
            Intent intent = new Intent(Home_screen_Customer.this, TestCustomerMapsActivity.class);
            intent.putExtra("USER_ID", userId);  // ✅ Pass user ID
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        /*
        SharedPreferences prefs = getSharedPreferences("smart_ride_prefs", MODE_PRIVATE);
        prefs.edit().putString("last_screen", this.getClass().getSimpleName()).apply();
    */
    }



    private void replaceFragment(Fragment fragment) {
        FragmentManager fragmentManager = getSupportFragmentManager();
        FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
        fragmentTransaction.setCustomAnimations(android.R.anim.fade_in, android.R.anim.fade_out);
        fragmentTransaction.replace(R.id.frame_layout, fragment);
        fragmentTransaction.commit();
    }
}
