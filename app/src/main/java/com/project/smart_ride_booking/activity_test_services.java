package com.project.smart_ride_booking;


import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.content.Context;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class activity_test_services extends AppCompatActivity {

    String[] transportTitles = {"Course", "Deux-roues", "Réserver", "Location", "T. publics", "Moto", "Course groupée", "Teens"};
    int[] transportIcons = {R.drawable.car, R.drawable.bike, R.drawable.calendar, R.drawable.key, R.drawable.train,
            R.drawable.motorbike, R.drawable.group, R.drawable.teen};

    String[] deliveryTitles = {"Repas", "Courses", "Fleurs", "Santé", "Alcool", "Épicerie", "Boutique", "Gastronomique", "Hygiène", "Articles pour animaux"};
    int[] deliveryIcons = {R.drawable.food, R.drawable.shopping, R.drawable.flower, R.drawable.health, R.drawable.alcohol,
            R.drawable.grocery, R.drawable.shop, R.drawable.gourmet, R.drawable.hygiene, R.drawable.pets};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_test_services);

        GridLayout transportGrid = findViewById(R.id.grid_transport);
        GridLayout deliveryGrid = findViewById(R.id.grid_delivery);

        addServicesToGrid(this, transportGrid, transportTitles, transportIcons);
        addServicesToGrid(this, deliveryGrid, deliveryTitles, deliveryIcons);

        BottomNavigationView bottomNavigationView = findViewById(R.id.bottomNavigationView);
        bottomNavigationView.setSelectedItemId(R.id.services); // Highlight current tab

        bottomNavigationView.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            if (itemId == R.id.account) {
                return true;
            } else if (itemId == R.id.services) {
                startActivity(new Intent(this, activity_test_services.class));
                overridePendingTransition(0, 0);
                return true;
            } else if (itemId == R.id.activity) {
                startActivity(new Intent(this, activity_test_activities.class));
                overridePendingTransition(0, 0);
                return true;
            } else if (itemId == R.id.home) {
                startActivity(new Intent(this, Home_screen_Driver.class));
                overridePendingTransition(0, 0);
                return true;
            }

            return false;
        });
    }

    private void addServicesToGrid(Context context, GridLayout grid, @NonNull String[] titles, int[] icons) {
        for (int i = 0; i < titles.length; i++) {
            // Create parent layout with background and padding
            LinearLayout item = new LinearLayout(context);
            item.setOrientation(LinearLayout.VERTICAL);
            item.setPadding(24, 24, 24, 24);
            item.setGravity(Gravity.CENTER);

            // Rounded white background
            GradientDrawable background = new GradientDrawable();
            background.setColor(Color.WHITE);
            background.setCornerRadius(32f); // Rounded edges
            background.setStroke(2, Color.LTGRAY);
            item.setBackground(background);

            // Set layout params
            GridLayout.LayoutParams params = new GridLayout.LayoutParams();
            params.width = 0; // This makes it use column weight
            params.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f); // Equal width for all items
            params.setMargins(16, 16, 16, 16);
            item.setLayoutParams(params);


            // Add icon
            ImageView icon = new ImageView(context);
            icon.setImageResource(icons[i]);
            LinearLayout.LayoutParams iconParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, // full width
                    200 // height in dp, adjust as needed
            );
            icon.setLayoutParams(iconParams);
            icon.setScaleType(ImageView.ScaleType.FIT_CENTER);
            item.addView(icon);

            // Add label
            TextView label = new TextView(context);
            label.setText(titles[i]);
            label.setTextSize(12);
            label.setGravity(Gravity.CENTER);
            label.setPadding(0, 10, 0, 0);
            item.addView(label);

            // Add to grid
            grid.addView(item);
        }
    }
    @Override
    protected void onResume() {
        super.onResume();
     }


}
