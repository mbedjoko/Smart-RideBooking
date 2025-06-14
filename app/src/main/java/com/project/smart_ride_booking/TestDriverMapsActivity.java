package com.project.smart_ride_booking;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.fragment.app.FragmentActivity;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.PolylineOptions;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;
import com.project.smart_ride_booking.routes.FetchURL;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.net.RouteInfo;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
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
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class   TestDriverMapsActivity extends FragmentActivity implements OnMapReadyCallback {

    private static final String TAG = "TestDriverMapsActivity";

    private GoogleMap mMap;
    private FusedLocationProviderClient fusedLocationClient;
    private LocationRequest locationRequest;
    private LocationCallback locationCallback;

    private static final int LOCATION_PERMISSION_REQUEST_CODE = 1000;

    private String userId; // user id received from DriverLoginActivity
    private Marker userMarker; // Marker for current location
    private Marker pickupMarker;
    private LatLng pickupLatLng;

    // Bottom Sheet components
    private BottomSheetBehavior<View> bottomSheetBehavior;
    private RecyclerView menuRecyclerView;

    private double currentLatitude = 0.0;
    private double currentLongitude = 0.0;


    private Location lastLocation; // 🔹 Track last updated location

    private static final float MIN_DISTANCE_CHANGE_FOR_UPDATE = 10.0f; // 10 meters

    // Markers for cars
    private List<Marker> carMarkers = new ArrayList<>();

    // Handler for animations
    private final Handler handler = new Handler();
    private final int animationInterval = 2000; // 2 seconds

    // Car positions - list of LatLng arrays representing paths
    private final List<LatLng[]> carPaths = new ArrayList<>();

    // Current animation index for each car
    private final List<Integer> carPositionIndices = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_driver_maps);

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
        FloatingActionButton btnCenterMap = findViewById(R.id.btn_center_map);

        btnCenterMap.setOnClickListener(v -> {
            LatLng bonaberi = new LatLng(4.0668, 9.6907);
            mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(bonaberi, 10));
        });


        Button requestRideButton = findViewById(R.id.fab_request_ride);
        Spinner spinnerCarSelector = findViewById(R.id.spinner_car_selector);

        String[] carNames = {"Car 1: Buea", "Car 2: Limbe", "Car 3: Kumba"};

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, carNames);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCarSelector.setAdapter(adapter);

        requestRideButton.setOnClickListener(v -> {
            int selectedCarIndex = spinnerCarSelector.getSelectedItemPosition();

            LatLng bonaberi = new LatLng(4.0668, 9.6907);
            LatLng buea = new LatLng(4.1530, 9.2433);
            LatLng limbe = new LatLng(4.0277, 9.2136);
            LatLng kumba = new LatLng(5.6667, 9.5000);

            Map<Integer, LatLng[]> carRoutes = new HashMap<>();
            carRoutes.put(0, new LatLng[]{bonaberi, buea});
            carRoutes.put(1, new LatLng[]{bonaberi, limbe});
            carRoutes.put(2, new LatLng[]{bonaberi, kumba});

            if (!carRoutes.containsKey(selectedCarIndex)) {
                Toast.makeText(this, "Invalid car route selected", Toast.LENGTH_SHORT).show();
                return;
            }

            LatLng[] path = carRoutes.get(selectedCarIndex);

            // Clear map
            mMap.clear();

            // Draw polyline
            PolylineOptions polylineOptions = new PolylineOptions()
                    .add(path)
                    .width(12)
                    .color(Color.BLUE);

            mMap.addPolyline(polylineOptions);

            // Add markers
            mMap.addMarker(new MarkerOptions()
                    .position(path[0])
                    .title("Departure: Bonaberi"));

            mMap.addMarker(new MarkerOptions()
                    .position(path[path.length - 1])
                    .title("Destination"));


        });



        Intent intent = getIntent();
        userId = intent.getStringExtra("USER_ID");

        if (userId == null) {
            Toast.makeText(this, "User ID not found, cannot update location", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);
        mapFragment.getMapAsync(this);

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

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

        DatabaseReference pickupRef = FirebaseDatabase.getInstance().getReference()
                .child("RideRequests")
                .child(userId);

        pickupRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists() && snapshot.hasChild("pickupLatitude") && snapshot.hasChild("pickupLongitude")) {
                    Double lat = snapshot.child("pickupLatitude").getValue(Double.class);
                    Double lng = snapshot.child("pickupLongitude").getValue(Double.class);

                    if (lat != null && lng != null) {
                        pickupLatLng = new LatLng(lat, lng);

                        // Show pickup marker
                        if (pickupMarker == null) {
                            pickupMarker = mMap.addMarker(new MarkerOptions()
                                    .position(pickupLatLng)
                                    .title("Pickup Location"));
                        } else {
                            pickupMarker.setPosition(pickupLatLng);
                        }

                        // Draw route from driver to pickup
                        if (lastLocation != null) {
                            LatLng driverLatLng = new LatLng(lastLocation.getLatitude(), lastLocation.getLongitude());
                            drawRoute(driverLatLng, pickupLatLng);
                        }
                    }
                } else {
                    if (pickupMarker != null) {
                        pickupMarker.remove();
                        pickupMarker = null;
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.e(TAG, "Failed to read pickup location", error.toException());
            }
        });


        locationCallback = new LocationCallback() {
            @Override
            public void onLocationResult(@NonNull LocationResult locationResult) {
                if (locationResult == null || mMap == null) {
                    return;
                }

                Location location = locationResult.getLastLocation();
                if (location != null) {
                    LatLng latLng = new LatLng(location.getLatitude(), location.getLongitude());

                    // Move or add marker
                    if (userMarker == null) {
                        userMarker = mMap.addMarker(new MarkerOptions().position(latLng).title("You are here"));
                    } else {
                        userMarker.setPosition(latLng);
                    }

                    /*mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(latLng, 15));*/

                    // ✅ Only update Firebase if moved > 10 meters
                    if (lastLocation == null || location.distanceTo(lastLocation) > MIN_DISTANCE_CHANGE_FOR_UPDATE) {
                        lastLocation = location; // Update reference
                        saveLocationToFirebase(location.getLatitude(), location.getLongitude());

                        String locationText = "Lat: " + location.getLatitude() + ", Lng: " + location.getLongitude();
                        Log.d(TAG, "Location updated: " + locationText);
                        Toast.makeText(TestDriverMapsActivity.this, "Location updated: " + locationText, Toast.LENGTH_SHORT).show();
                    }
                }
            }
        };


        carPaths.add(new LatLng[]{
                // Start Bonaberi
                new LatLng(4.0877, 9.6735),  // Bonaberi starting area
                new LatLng(4.0830, 9.6750),  // Road out of Bonaberi
                new LatLng(4.0700, 9.6800),  // Approaching Limbe road junction
                new LatLng(4.0600, 9.6900),  // Towards Molyko
                new LatLng(4.1400, 9.2650),  // Molyko Buea
                new LatLng(4.1300, 9.2720)   // Buea Town center
        });

        carPaths.add(new LatLng[]{
                new LatLng(4.0865, 9.6725),  // Bonaberi start
                new LatLng(4.0800, 9.6800),  // On Limbe road
                new LatLng(4.0700, 9.6900),  // Closer to Limbe
                new LatLng(4.0400, 9.7200),  // Approaching Limbe outskirts
                new LatLng(4.0290, 9.7220),  // Limbe center
                new LatLng(4.0200, 9.7300)   // Limbe main area
        });


        carPaths.add(new LatLng[]{
                new LatLng(4.0880, 9.6720),  // Bonaberi start
                new LatLng(4.0900, 9.6600),  // Road towards Kumba
                new LatLng(4.1000, 9.6400),  // On Kumba highway
                new LatLng(4.1500, 9.6000),  // Near Muyuka
                new LatLng(4.6400, 9.4100),  // Kumba outskirts
                new LatLng(4.6400, 9.4200)   // Kumba center
        });


        // Initialize current position indexes at 0
        for (int i = 0; i < carPaths.size(); i++) {
            carPositionIndices.add(0);
        }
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

        LatLng center = new LatLng(4.0877517, 9.6735267);

        // Add car markers at initial positions
        for (int i = 0; i < carPaths.size(); i++) {
            LatLng[] path = carPaths.get(i);

            // Example data — ideally this comes from Firebase or a data list
            HashMap<String, String> driverInfo = new HashMap<>();
            driverInfo.put("name", "Driver " + (i + 1));
            driverInfo.put("phone", "+237 6XX XXX XXX");
            driverInfo.put("carType", "Toyota Corolla");
            driverInfo.put("rating", "4.5");

            Marker marker = mMap.addMarker(new MarkerOptions()
                    .position(path[0])
                    .icon(BitmapDescriptorFactory.fromResource(R.drawable.car_icon))
                    .title("Car " + (i + 1)));

            marker.setTag(driverInfo); // Attach driver info to marker
            carMarkers.add(marker);


        }

        mMap.setOnMarkerClickListener(new GoogleMap.OnMarkerClickListener() {
            @Override
            public boolean onMarkerClick(@NonNull Marker marker) {
                if (carMarkers.contains(marker)) {
                    Object tag = marker.getTag();
                    if (tag instanceof HashMap) {
                        @SuppressWarnings("unchecked")
                        HashMap<String, String> driverInfo = (HashMap<String, String>) tag;

                        // Pass data to your UI
                        showDriverInfo(driverInfo);
                    }
                    return true;
                }
                return false;
            }
        });

    }

    private void showDriverInfo(HashMap<String, String> driverInfo) {
        // Update TextViews in your bottom sheet
        TextView nameText = findViewById(R.id.driver_name);
        TextView phoneText = findViewById(R.id.driver_phone);
        TextView carTypeText = findViewById(R.id.driver_car_type);
        TextView ratingText = findViewById(R.id.driver_rating);

        nameText.setText(driverInfo.get("name"));
        phoneText.setText(driverInfo.get("phone"));
        carTypeText.setText(driverInfo.get("carType"));
        ratingText.setText(driverInfo.get("rating"));

        bottomSheetBehavior.setState(BottomSheetBehavior.STATE_EXPANDED);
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
                           /* LatLng latLng = new LatLng(currentLatitude, currentLongitude);
                            mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(latLng, 15)); */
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
            fusedLocationClient.requestLocationUpdates(locationRequest, locationCallback, null);
        }
    }

    private void stopLocationUpdates() {
        fusedLocationClient.removeLocationUpdates(locationCallback);
    }

    private void saveLocationToFirebase(double latitude, double longitude) {
        DatabaseReference userLocationRef = FirebaseDatabase.getInstance().getReference()
                .child("driversAvailable")
                .child(userId);

        HashMap<String, Object> locationMap = new HashMap<>();
        locationMap.put("driverId", userId);
        locationMap.put("latitude", latitude);
        locationMap.put("longitude", longitude);

        userLocationRef.setValue(locationMap).addOnCompleteListener(task -> {
            if (!task.isSuccessful()) {
                Toast.makeText(TestDriverMapsActivity.this, "Failed to update location", Toast.LENGTH_SHORT).show();
                Log.e(TAG, "Failed to update location in Firebase", task.getException());
            }
        });
    }

    private void drawRoute(LatLng origin, LatLng destination) {
        String url = "https://maps.googleapis.com/maps/api/directions/json?origin=" +
                origin.latitude + "," + origin.longitude +
                "&destination=" + destination.latitude + "," + destination.longitude +
                "&key=AIzaSyAcbChk737cnpkYwKtopczh2bqw8AfU8bs"; // Replace with your actual API key

        new FetchURL(new FetchURL.DirectionsCallback() {
            @Override
            public void onDirectionsResult(com.project.smart_ride_booking.routes.RouteInfo routeInfo) {

            }

            public void onDirectionsResult(List<LatLng> polylinePoints) {
                if (polylinePoints != null) {
                    mMap.addPolyline(new com.google.android.gms.maps.model.PolylineOptions()
                            .addAll(polylinePoints)
                            .color(android.graphics.Color.BLUE)
                            .width(10f));
                }
            }
        }).execute(url);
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
                if (mMap != null) {
                    if (checkLocationPermission()) {
                        mMap.setMyLocationEnabled(true);
                        startLocationUpdates();
                    }
                }
            } else {
                Toast.makeText(this, "Location permission denied", Toast.LENGTH_SHORT).show();
            }
        }
    }


}
