package com.project.smart_ride_booking.routes;

import android.os.AsyncTask;
import android.util.Log;

import com.google.android.gms.maps.model.LatLng;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public class FetchURL extends AsyncTask<String, Void, RouteInfo> {

    public interface DirectionsCallback {
        void onDirectionsResult(RouteInfo routeInfo);
    }

    private final DirectionsCallback callback;

    public FetchURL(DirectionsCallback callback) {
        this.callback = callback;
    }

    @Override
    protected RouteInfo doInBackground(String... strings) {
        String data = "";
        try {
            URL url = new URL(strings[0]);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.connect();

            BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            StringBuilder buffer = new StringBuilder();
            String line;

            while ((line = reader.readLine()) != null) {
                buffer.append(line);
            }

            data = buffer.toString();

        } catch (Exception e) {
            Log.e("FetchURL", "Error downloading URL", e);
        }

        return parseDirections(data);
    }

    @Override
    protected void onPostExecute(RouteInfo routeInfo) {
        if (callback != null) {
            callback.onDirectionsResult(routeInfo);
        }
    }

    private RouteInfo parseDirections(String jsonData) {
        List<LatLng> pointsList = new ArrayList<>();
        String distanceText = "";
        String durationText = "";

        try {
            JSONObject jsonObject = new JSONObject(jsonData);
            JSONArray routes = jsonObject.getJSONArray("routes");
            if (routes.length() > 0) {
                JSONObject route = routes.getJSONObject(0);
                JSONArray legs = route.getJSONArray("legs");
                JSONObject leg = legs.getJSONObject(0);

                JSONObject distance = leg.getJSONObject("distance");
                JSONObject duration = leg.getJSONObject("duration");
                distanceText = distance.getString("text");
                durationText = duration.getString("text");

                JSONArray steps = leg.getJSONArray("steps");
                for (int i = 0; i < steps.length(); i++) {
                    JSONObject step = steps.getJSONObject(i);
                    JSONObject polyline = step.getJSONObject("polyline");
                    String encodedPoints = polyline.getString("points");
                    pointsList.addAll(decodePoly(encodedPoints));
                }
            }
        } catch (Exception e) {
            Log.e("FetchURL", "Parsing directions failed", e);
        }

        return new RouteInfo(pointsList, distanceText, durationText);
    }

    private List<LatLng> decodePoly(String encoded) {
        List<LatLng> poly = new ArrayList<>();
        int index = 0, len = encoded.length();
        int lat = 0, lng = 0;

        while (index < len) {
            int b, shift = 0, result = 0;

            do {
                b = encoded.charAt(index++) - 63;
                result |= (b & 0x1f) << shift;
                shift += 5;
            } while (b >= 0x20);

            int dlat = ((result & 1) != 0) ? ~(result >> 1) : (result >> 1);
            lat += dlat;

            shift = 0;
            result = 0;

            do {
                b = encoded.charAt(index++) - 63;
                result |= (b & 0x1f) << shift;
                shift += 5;
            } while (b >= 0x20);

            int dlng = ((result & 1) != 0) ? ~(result >> 1) : (result >> 1);
            lng += dlng;

            poly.add(new LatLng(lat / 1E5, lng / 1E5));
        }

        return poly;
    }
}
