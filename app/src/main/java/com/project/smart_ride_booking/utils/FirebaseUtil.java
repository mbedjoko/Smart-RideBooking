package com.project.smart_ride_booking.utils;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class FirebaseUtil {
    public static String currentUserId() {
        return FirebaseAuth.getInstance().getUid();
    }

    public static DatabaseReference currentUserDetails() {
        return FirebaseDatabase.getInstance()
                .getReference("users")
                .child(currentUserId());
    }
}
