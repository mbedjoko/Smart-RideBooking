package com.project.smart_ride_booking;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.fragment.app.FragmentActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class TestCustomerMapsActivity extends FragmentActivity implements OnMapReadyCallback {

    private static final String TAG = "TestCustomerMapsActivity";

    private Button btnRequestRide;
    private double currentLatitude = 0.0;
    private double currentLongitude = 0.0;

    private GoogleMap mMap;
    private FusedLocationProviderClient fusedLocationClient;
    private LocationRequest locationRequest;
    private LocationCallback locationCallback;

    private static final int LOCATION_PERMISSION_REQUEST_CODE = 1000;

    private String userId; // user id received from DriverLoginActivity

    private Marker pickupMarker;
    private Marker currentLocationMarker;
    private DatabaseReference customerRequestRef;

    // Bottom Sheet components
    private BottomSheetBehavior<View> bottomSheetBehavior;
    private RecyclerView menuRecyclerView;


        @Override
        protected void onCreate(Bundle savedInstanceState) {
            super.onCreate(savedInstanceState);
            setContentView(R.layout.activity_customer_map);

            // Initialize UI components
            btnRequestRide = findViewById(R.id.btn_request_ride);

            // Initialize Bottom Sheet
            View bottomSheet = findViewById(R.id.bottom_sheet);
            bottomSheetBehavior = BottomSheetBehavior.from(bottomSheet);


            // Setup Bottom Sheet Behavior
            bottomSheetBehavior.setPeekHeight(200); // Set your desired peek height
            bottomSheetBehavior.setState(BottomSheetBehavior.STATE_COLLAPSED);
            bottomSheetBehavior.addBottomSheetCallback(new BottomSheetBehavior.BottomSheetCallback() {
                @Override
                public void onStateChanged(@NonNull View bottomSheet, int newState) {
                    // Handle state changes
                    switch (newState) {
                        case BottomSheetBehavior.STATE_EXPANDED:
                            // Fully expanded
                            break;
                        case BottomSheetBehavior.STATE_COLLAPSED:
                            // Only peek height visible
                            break;
                        case BottomSheetBehavior.STATE_DRAGGING:
                        case BottomSheetBehavior.STATE_SETTLING:
                            // Transition states
                            break;
                        case BottomSheetBehavior.STATE_HIDDEN:
                            // Completely hidden
                            break;
                    }
                }

                @Override
                public void onSlide(@NonNull View bottomSheet, float slideOffset) {
                    // Handle slide events
                }
            });
            // Get userId from intent
            Intent intent = getIntent();
            userId = intent.getStringExtra("USER_ID");

            if (userId == null) {
                Toast.makeText(this, "User ID not found, cannot update location", Toast.LENGTH_LONG).show();
                finish();
                return;
            }

            // Initialize Firebase references
            customerRequestRef = FirebaseDatabase.getInstance().getReference()
                    .child("RideRequests")
                    .child(userId);

            // Initialize map
            SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                    .findFragmentById(R.id.map);
            if (mapFragment != null) {
                mapFragment.getMapAsync(this);
            }

            // Initialize location services
            fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

            // Configure location request
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                locationRequest = new LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 1000)
                        .setMinUpdateIntervalMillis(1000)
                        .build();
            } else {
                locationRequest = LocationRequest.create();
                locationRequest.setPriority(LocationRequest.PRIORITY_HIGH_ACCURACY);
                locationRequest.setInterval(1000);
                locationRequest.setFastestInterval(1000);
            }

            // Initialize location callback
            locationCallback = new LocationCallback() {
                @Override
                public void onLocationResult(@NonNull LocationResult locationResult) {
                    if (locationResult == null || mMap == null) {
                        return;
                    }
                    Location location = locationResult.getLastLocation();
                    if (location != null) {
                        currentLatitude = location.getLatitude();
                        currentLongitude = location.getLongitude();

                        LatLng latLng = new LatLng(currentLatitude, currentLongitude);

                        // Update current location marker
                        if (currentLocationMarker == null) {
                            currentLocationMarker = mMap.addMarker(new MarkerOptions()
                                    .position(latLng)
                                    .title("Your Location"));
                        } else {
                            currentLocationMarker.setPosition(latLng);
                        }

                        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(latLng, 15));
                        saveLocationToFirebase(currentLatitude, currentLongitude);
                    }
                }
            };

            // Set up ride request button
            btnRequestRide.setOnClickListener(v -> {
                if (currentLatitude == 0.0 && currentLongitude == 0.0) {
                    Toast.makeText(TestCustomerMapsActivity.this,
                            "Waiting for location update...", Toast.LENGTH_SHORT).show();
                    return;
                }
                sendRideRequest(currentLatitude, currentLongitude);
            });

            // Set up Firebase listener for pickup location updates
            customerRequestRef.addValueEventListener(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    if (snapshot.exists() && snapshot.hasChild("pickupLatitude") && snapshot.hasChild("pickupLongitude")) {
                        Double pickupLat = snapshot.child("pickupLatitude").getValue(Double.class);
                        Double pickupLng = snapshot.child("pickupLongitude").getValue(Double.class);

                        if (pickupLat != null && pickupLng != null) {
                            LatLng pickupLocation = new LatLng(pickupLat, pickupLng);

                            // Add or update pickup marker
                            if (pickupMarker == null) {
                                pickupMarker = mMap.addMarker(new MarkerOptions()
                                        .position(pickupLocation)
                                        .title("Your Pickup Point"));
                            } else {
                                pickupMarker.setPosition(pickupLocation);
                            }

                            Log.d(TAG, "Pickup marker updated at: " + pickupLat + ", " + pickupLng);
                        }
                    } else {
                        if (pickupMarker != null) {
                            pickupMarker.remove();
                            pickupMarker = null;
                            Log.d(TAG, "Pickup marker removed.");
                        }
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    Log.e(TAG, "Failed to listen to customerRequest", error.toException());
                }
            });
        }

        @Override
        public void onMapReady(GoogleMap googleMap) {
            mMap = googleMap;

            // Enable location layer if permission is granted
            if (checkLocationPermission()) {
                enableMyLocation();
            } else {
                requestLocationPermission();
            }
        }

        private void enableMyLocation() {
            if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                    || ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                mMap.setMyLocationEnabled(true);
                startLocationUpdates();
                // Get last known location
                fusedLocationClient.getLastLocation()
                        .addOnSuccessListener(this, location -> {
                            if (location != null) {
                                currentLatitude = location.getLatitude();
                                currentLongitude = location.getLongitude();
                                LatLng latLng = new LatLng(currentLatitude, currentLongitude);
                                mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(latLng, 15));
                                saveLocationToFirebase(currentLatitude, currentLongitude);
                            }
                        });
            }
        }

        private boolean checkLocationPermission() {
            return ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                    || ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED;
        }

        private void requestLocationPermission() {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION},
                    LOCATION_PERMISSION_REQUEST_CODE);
        }

        private void startLocationUpdates() {
            if (checkLocationPermission()) {
                try {
                    fusedLocationClient.requestLocationUpdates(locationRequest, locationCallback, null);
                } catch (SecurityException e) {
                    Log.e(TAG, "Lost location permission. Could not request updates.", e);
                }
            }
        }

        private void stopLocationUpdates() {
            fusedLocationClient.removeLocationUpdates(locationCallback);
        }

        private void saveLocationToFirebase(double latitude, double longitude) {
            DatabaseReference userLocationRef = FirebaseDatabase.getInstance().getReference()
                    .child("Users")
                    .child("Customers")
                    .child(userId)
                    .child("location");

            HashMap<String, Object> locationMap = new HashMap<>();
            locationMap.put("latitude", latitude);
            locationMap.put("longitude", longitude);

            userLocationRef.setValue(locationMap).addOnCompleteListener(task -> {
                if (!task.isSuccessful()) {
                    Toast.makeText(TestCustomerMapsActivity.this,
                            "Failed to update location", Toast.LENGTH_SHORT).show();
                    Log.e(TAG, "Failed to update location in Firebase", task.getException());
                }
            });
        }

        private void sendRideRequest(double latitude, double longitude) {
            DatabaseReference requestsRef = FirebaseDatabase.getInstance().getReference()
                    .child("RideRequests")
                    .child(userId);

            HashMap<String, Object> requestMap = new HashMap<>();
            requestMap.put("customerId", userId);
            requestMap.put("latitude", latitude);
            requestMap.put("longitude", longitude);
            requestMap.put("status", "pending");
            requestMap.put("pickupLatitude", latitude);
            requestMap.put("pickupLongitude", longitude);

            requestsRef.setValue(requestMap).addOnCompleteListener(task -> {
                if (task.isSuccessful()) {
                    Toast.makeText(TestCustomerMapsActivity.this,
                            "Ride request sent!", Toast.LENGTH_SHORT).show();
                    btnRequestRide.setEnabled(false);
                    findNearestDriver(latitude, longitude);
                } else {
                    Toast.makeText(TestCustomerMapsActivity.this,
                            "Failed to send request", Toast.LENGTH_SHORT).show();
                }
            });
        }

        private void findNearestDriver(double customerLat, double customerLng) {
            DatabaseReference driversRef = FirebaseDatabase.getInstance().getReference("driversAvailable");

            driversRef.get().addOnSuccessListener(snapshot -> {
                double minDistance = Double.MAX_VALUE;
                String nearestDriverId = null;

                for (DataSnapshot driverSnapshot : snapshot.getChildren()) {
                    Double lat = driverSnapshot.child("latitude").getValue(Double.class);
                    Double lng = driverSnapshot.child("longitude").getValue(Double.class);
                    String status = driverSnapshot.child("status").getValue(String.class);

                    if (lat != null && lng != null && "available".equals(status)) {
                        float[] results = new float[1];
                        Location.distanceBetween(customerLat, customerLng, lat, lng, results);
                        float distanceInMeters = results[0];

                        if (distanceInMeters < minDistance) {
                            minDistance = distanceInMeters;
                            nearestDriverId = driverSnapshot.getKey();
                        }
                    }
                }

                if (nearestDriverId != null) {
                    assignDriverToRequest(nearestDriverId);
                } else {
                    Toast.makeText(TestCustomerMapsActivity.this,
                            "No available drivers nearby", Toast.LENGTH_SHORT).show();
                    btnRequestRide.setEnabled(true);
                }
            }).addOnFailureListener(e -> {
                Toast.makeText(TestCustomerMapsActivity.this,
                        "Failed to search for drivers", Toast.LENGTH_SHORT).show();
                Log.e(TAG, "Error finding driver", e);
                btnRequestRide.setEnabled(true);
            });
        }

        private void assignDriverToRequest(String driverId) {
            DatabaseReference requestRef = FirebaseDatabase.getInstance().getReference("RideRequests").child(userId);
            HashMap<String, Object> updates = new HashMap<>();
            updates.put("driverId", driverId);
            updates.put("status", "assigned");

            requestRef.updateChildren(updates).addOnCompleteListener(task -> {
                if (task.isSuccessful()) {
                    DatabaseReference driverRef = FirebaseDatabase.getInstance().getReference("driversAvailable").child(driverId);
                    driverRef.child("status").setValue("assigned");
                    Toast.makeText(this, "Driver assigned: " + driverId, Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "Failed to assign driver", Toast.LENGTH_SHORT).show();
                    btnRequestRide.setEnabled(true);
                }
            });
        }

        @Override
        protected void onResume() {
            super.onResume();
            if (mMap != null && checkLocationPermission()) {
                startLocationUpdates();
            }
        }

        @Override
        protected void onPause() {
            super.onPause();
            stopLocationUpdates();
        }


        @Override
        public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                               @NonNull int[] grantResults) {
            super.onRequestPermissionsResult(requestCode, permissions, grantResults);

            if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
                if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    // Permission granted, enable location
                    enableMyLocation();
                } else {
                    // Permission denied
                    Toast.makeText(this, "Location permission is required to use this feature", Toast.LENGTH_SHORT).show();
                }
            }
        }

    }