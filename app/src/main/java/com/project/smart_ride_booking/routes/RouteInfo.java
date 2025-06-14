package com.project.smart_ride_booking.routes;

import com.google.android.gms.maps.model.LatLng;
import java.util.List;

public class RouteInfo {
    private final List<LatLng> points;
    private final String distanceText;
    private final String durationText;

    public RouteInfo(List<LatLng> points, String distanceText, String durationText) {
        this.points = points;
        this.distanceText = distanceText;
        this.durationText = durationText;
    }

    public List<LatLng> getPoints() {
        return points;
    }

    public String getDistanceText() {
        return distanceText;
    }

    public String getDurationText() {
        return durationText;
    }
}
