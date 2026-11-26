package com.example.androidexample.guide;

import static android.graphics.Typeface.DEFAULT_BOLD;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.widget.Button;
import android.widget.TextView;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.example.androidexample.HomeActivity;
import com.example.androidexample.R;
import com.example.androidexample.VolleySingleton;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.MapView;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.tasks.CancellationTokenSource;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

/**
 * displays Google Maps map with interactive Guide Location map pins
 */
public class MapActivity extends AppCompatActivity  implements OnMapReadyCallback {

   private Button home;

   private TextView title;

   private TextView location_info;

    private LinearLayout background;

    private Button viewLocation;

    private TextView selectedTitle;

   private Button create_pin;
   private Button delete_pin;
   private JSONObject selectedLocation;

    private MapView mapView;
    private GoogleMap googleMap;
    private FusedLocationProviderClient locationClient;
    private static final int LOCATION_REQUEST = 1;

    private String token;

    private String mapURL = "http://coms-3090-044.class.las.iastate.edu:8080/map-pin/";

    private String guideURL = "http://coms-3090-044.class.las.iastate.edu:8080/guides";

    /**
     * creates screen and initializes UI elements
     * @param savedInstanceState
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // JWT stuff
        android.content.SharedPreferences prefs =
                getSharedPreferences("TripMate", MODE_PRIVATE);

        token = prefs.getString("jwt", null);

        locationClient =
                LocationServices.getFusedLocationProviderClient(this);

        // MAIN BACKGROUND
        background = new LinearLayout(this);
        background.setOrientation(LinearLayout.VERTICAL);
        background.setBackgroundColor(Color.rgb(150, 170, 160));

        // HEADER
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.VERTICAL);
        header.setGravity(Gravity.CENTER);
        header.setPadding(dp(10), dp(8), dp(10), dp(8));

        header.setBackgroundColor(Color.rgb(255, 247, 235));

        title = new TextView(this);
        title.setText("Trips Near You!");
        title.setTextSize(23);
        title.setTypeface(DEFAULT_BOLD);
        title.setTextColor(Color.rgb(55, 95, 79));
        title.setGravity(Gravity.CENTER);

        TextView subtitle = new TextView(this);
        subtitle.setText("Explore places shared by travelers");
        subtitle.setTextSize(12);
        subtitle.setTextColor(Color.rgb(100, 120, 108));
        subtitle.setGravity(Gravity.CENTER);

        header.addView(title);
        header.addView(subtitle);

        background.addView(header,
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        dp(75)
                ));

        // MAP CONTAINER
        FrameLayout mapContainer = new FrameLayout(this);

        mapView = new MapView(this);

        mapContainer.addView(mapView,
                new FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.MATCH_PARENT,
                        FrameLayout.LayoutParams.MATCH_PARENT
                ));

        // Small instruction on map
        TextView mapHint = new TextView(this);
        mapHint.setText("  Tap a pin to explore  ");
        mapHint.setTextSize(12);
        mapHint.setTextColor(Color.rgb(55, 95, 79));
        mapHint.setPadding(dp(10), dp(7), dp(10), dp(7));

        mapHint.setBackground(createBackground(
                Color.rgb(255, 247, 235), 20));

        FrameLayout.LayoutParams hintParams =
                new FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.WRAP_CONTENT,
                        FrameLayout.LayoutParams.WRAP_CONTENT,
                        Gravity.TOP | Gravity.START
                );

        hintParams.setMargins(dp(12), dp(12), 0, 0);

        mapContainer.addView(mapHint, hintParams);

        background.addView(mapContainer,
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        0,
                        1
                ));

        // LOCATION INFORMATION CARD
        LinearLayout locationCard = new LinearLayout(this);
        locationCard.setOrientation(LinearLayout.VERTICAL);
        locationCard.setPadding(dp(18), dp(15), dp(18), dp(15));

        locationCard.setBackground(createBackground(
                Color.rgb(255, 247, 235), 22));

        LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        cardParams.setMargins(dp(12), dp(12), dp(12), dp(5));

        // Small label
        TextView cardLabel = new TextView(this);
        cardLabel.setText("SELECTED LOCATION");
        cardLabel.setTextSize(11);
        cardLabel.setTypeface(DEFAULT_BOLD);
        cardLabel.setTextColor(Color.rgb(120, 140, 128));

        // Location title
        selectedTitle = new TextView(this);
        selectedTitle.setText("No location selected");
        selectedTitle.setTextSize(19);
        selectedTitle.setTypeface(DEFAULT_BOLD);
        selectedTitle.setTextColor(Color.rgb(55, 95, 79));
        selectedTitle.setPadding(0, dp(5), 0, dp(4));

        // Location description
        location_info = new TextView(this);
        location_info.setText("Click a pin on the map to see its details.");
        location_info.setTextSize(14);
        location_info.setTextColor(Color.rgb(75, 85, 78));

        // View location button
        viewLocation = new Button(this);
        viewLocation.setText("View Location");
        viewLocation.setTextColor(Color.WHITE);
        viewLocation.setTextSize(14);
        viewLocation.setAllCaps(false);
        viewLocation.setTypeface(DEFAULT_BOLD);

        viewLocation.setBackground(createBackground(
                Color.rgb(55, 95, 79), 30));

        viewLocation.setEnabled(false);
        viewLocation.setAlpha(0.5f);

        LinearLayout.LayoutParams buttonParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        dp(45)
                );

        buttonParams.setMargins(0, dp(12), 0, 0);

        locationCard.addView(cardLabel);
        locationCard.addView(selectedTitle);
        locationCard.addView(location_info);
        locationCard.addView(viewLocation, buttonParams);

        background.addView(locationCard, cardParams);

        // BOTTOM NAVIGATION
        LinearLayout bottom = new LinearLayout(this);
        bottom.setGravity(Gravity.CENTER);
        bottom.setPadding(dp(10), dp(5), dp(10), dp(10));

        home = new Button(this);
        home.setText("⌂   Home");
        home.setTextSize(14);
        home.setTextColor(Color.WHITE);
        home.setAllCaps(false);
        home.setTypeface(DEFAULT_BOLD);

        home.setBackground(createBackground(
                Color.rgb(55, 95, 79), 35));

        LinearLayout.LayoutParams homeParams =
                new LinearLayout.LayoutParams(
                        dp(150),
                        dp(45)
                );

        bottom.addView(home, homeParams);

        background.addView(bottom,
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        dp(60)
                ));

        // SET SCREEN
        setContentView(background);

        // INITIALIZE MAP
        mapView.onCreate(savedInstanceState);
        mapView.getMapAsync(this);

        // HOME BUTTON
        home.setOnClickListener(view -> {
            Intent intent = new Intent(this, HomeActivity.class);
            startActivity(intent);
        });

        // VIEW LOCATION BUTTON
        viewLocation.setOnClickListener(view -> {

            if (selectedLocation != null) {
                findGuidePage();
            }
        });
    }

    /**
     * initializes Google Maps map
     * @param map
     */
    @Override
    public void onMapReady(GoogleMap map) {
        googleMap = map;

        //adds all markers in database
        makeGetReq();

        // Center the camera on the phone's current location
        getPhoneLocation();

        googleMap.setOnMarkerClickListener(marker -> {

            Object locationObject = marker.getTag();

            if (locationObject != null) {

                selectedLocation = (JSONObject) locationObject;

                try {

                    String locationTitle =
                            selectedLocation.getString("title");

                    String locationDescription =
                            selectedLocation.getString("description");

                    selectedTitle.setText(locationTitle);

                    location_info.setText(locationDescription);

                    // Enable View Location button
                    viewLocation.setEnabled(true);
                    viewLocation.setAlpha(1.0f);

                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }

            return false;
        });

    }

    /**
     * finds current phone location
     * of the user
     */
    private void getPhoneLocation() {
        if (ContextCompat.checkSelfPermission(this,
                Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED
                && ContextCompat.checkSelfPermission(this,
                Manifest.permission.ACCESS_COARSE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(this,
                    new String[]{
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                    },
                    LOCATION_REQUEST);

            return;
        }

        try {
            googleMap.setMyLocationEnabled(true);

            CancellationTokenSource tokenSource =
                    new CancellationTokenSource();

            locationClient.getCurrentLocation(
                    Priority.PRIORITY_HIGH_ACCURACY,
                    tokenSource.getToken()
            ).addOnSuccessListener(location -> {
                if (location != null) {
                    LatLng phoneLocation = new LatLng(
                            location.getLatitude(),
                            location.getLongitude());

                    googleMap.animateCamera(
                            CameraUpdateFactory.newLatLngZoom(
                                    phoneLocation, 15));
                }
            });

        } catch (SecurityException e) {
            e.printStackTrace();
        }
    }

    /**
     * added for design
     * @param color
     * @param radius
     * @return
     */
    private GradientDrawable createBackground(int color, int radius) {

        GradientDrawable shape = new GradientDrawable();

        shape.setColor(color);
        shape.setCornerRadius(dp(radius));

        return shape;
    }

    /**
     * converts dp to pixels
     * @param value
     * @return
     */
    private int dp(int value) {
        return (int) (value *
                getResources().getDisplayMetrics().density + 0.5f);
    }
    /**
     * receives all map pins created from database using
     * GET request
     */
    private void makeGetReq() {
        String req_URL = mapURL + "all";
        StringRequest getRequest = new StringRequest(
                Request.Method.GET,
                req_URL,

                response -> {
                    Log.d("GET Response", response);

                    try {
                        JSONObject jsonObject = new JSONObject(response);
                        JSONArray locations = jsonObject.getJSONArray("data");

                        Log.d("MAP_PIN", "Response received: " + response);

                        for (int i = 0; i < locations.length(); i++) {
                            JSONObject locationObject = locations.getJSONObject(i);

                            double latitude = locationObject.getDouble("latitude");
                            double longitude = locationObject.getDouble("longitude");
                            String title = locationObject.getString("title");

                            LatLng location = new LatLng(latitude, longitude);

                            Marker marker = googleMap.addMarker(
                                    new MarkerOptions()
                                            .position(location)
                                            .title(title)
                                            .icon(com.google.android.gms.maps.model.BitmapDescriptorFactory
                                                    .defaultMarker(
                                                            com.google.android.gms.maps.model.BitmapDescriptorFactory.HUE_RED
                                                    )
                                            )
                                            .anchor(0.5f, 1.0f)
                                            .visible(true)
                            );


                            if (marker != null) {
                                marker.setTag(locationObject);
                                marker.setVisible(true);

                                Log.d("MAP_PIN", "Marker visible: " + marker.isVisible());
                            }

                            Log.d("MAP_PIN", "Marker created: " + marker);
                            Log.d("MAP_PIN", "Coordinates: " + latitude + ", " + longitude);

                            // Save the location's information for the marker click listener
                            if (marker != null) {
                                marker.setTag(locationObject);
                            }
                        }


                    } catch (JSONException e) {
                        Log.e("JSON Error", "Could not parse map locations", e);
                    }
                },

                error -> {
                    Log.e("GET Error", error.toString());

                    if (error.networkResponse != null) {
                        Log.e("GET Status Code",
                                String.valueOf(error.networkResponse.statusCode));

                        if (error.networkResponse.data != null) {
                            String errorBody = new String(error.networkResponse.data);
                            Log.e("GET Error Response", errorBody);
                        }
                    }
                }
        ) {
            @Override
            public Map<String, String> getHeaders() {
                return getAuthHeaders();
            }
        };

        VolleySingleton.getInstance(getApplicationContext())
                .addToRequestQueue(getRequest);
    }

    /**
     * adds JWT to authenticated REST requests
     * @return headers
     */
    private Map<String, String> getAuthHeaders() {
        Map<String, String> headers = new HashMap<>();
        headers.put("Authorization", "Bearer " + token);
        return headers;
    }

    private void deletePin(){
        //create DELETE request
        String URL = mapURL + "/" + token;
        StringRequest deleteRequest = new StringRequest(
                Request.Method.DELETE,
                URL,

                response -> {
                    location_info.setText("Pin deleted!");
                },

                error -> {

                    if (error.networkResponse != null) {

                        location_info.setText("Delete failed: " + error.networkResponse.statusCode);
                        location_info.append("\n Can only delete owned pins!");

                    }
                    else {
                        location_info.setText("Could not connect to server.");
                    }
                }
        ) {
            @Override
            public Map<String, String> getHeaders() {
                return getAuthHeaders();
            }
        };

        //send request
        VolleySingleton
                .getInstance(getApplicationContext())
                .addToRequestQueue(deleteRequest);
    }

    /**
     * requests location permissions from the user
     * @param requestCode The request code passed in {@link #requestPermissions(
     * android.app.Activity, String[], int)}
     * @param permissions The requested permissions. Never null.
     * @param grantResults The grant results for the corresponding permissions
     *     which is either {@link android.content.pm.PackageManager#PERMISSION_GRANTED}
     *     or {@link android.content.pm.PackageManager#PERMISSION_DENIED}. Never null.
     *
     */
    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(
                requestCode, permissions, grantResults);

        if (requestCode == LOCATION_REQUEST) {
            if (ContextCompat.checkSelfPermission(this,
                    Manifest.permission.ACCESS_FINE_LOCATION)
                    == PackageManager.PERMISSION_GRANTED
                    || ContextCompat.checkSelfPermission(this,
                    Manifest.permission.ACCESS_COARSE_LOCATION)
                    == PackageManager.PERMISSION_GRANTED) {
                getPhoneLocation();
            }
        }
    }

    private void findGuidePage() {

        String selectedTitle = "";

        try {
            selectedTitle = selectedLocation.getString("title").trim();
        } catch (JSONException e) {
            e.printStackTrace();
            return;
        }

        final String pinTitle = selectedTitle;

        StringRequest getRequest = new StringRequest(
                Request.Method.GET,
                guideURL,

                response -> {

                    Log.d("GUIDE SEARCH", response);

                    try {
                        JSONObject jsonObject = new JSONObject(response);
                        JSONArray guides = jsonObject.getJSONArray("data");

                        boolean found = false;

                        for (int i = 0; i < guides.length(); i++) {

                            JSONObject guide = guides.getJSONObject(i);

                            String guideTitle = guide.getString("title").trim();

                            if (pinTitle.equalsIgnoreCase(guideTitle)) {

                                int guideId = guide.getInt("id");

                                Intent intent = new Intent(
                                        this, TravellerLocationActivity.class);

                                intent.putExtra("guideId", guideId);

                                startActivity(intent);

                                found = true;
                                break;
                            }
                        }

                        if (!found) {
                            location_info.setText(
                                    "No location page has been created for this map pin yet.");
                        }

                    } catch (JSONException e) {
                        Log.e("GUIDE SEARCH", "JSON parsing error", e);
                        location_info.setText(
                                "Could not retrieve location information.");
                    }
                },

                error -> {

                    Log.e("GUIDE SEARCH", error.toString());

                    location_info.setText(
                            "Could not retrieve guide location pages.");
                }

        ) {
            @Override
            public Map<String, String> getHeaders() {
                return getAuthHeaders();
            }
        };

        VolleySingleton.getInstance(getApplicationContext())
                .addToRequestQueue(getRequest);
    }

    /**
     * refreshes map view
     */
    @Override
    protected void onResume() {
        super.onResume();
        mapView.onResume();
    }

    /**
     * pauses map view
     */
    @Override
    protected void onPause() {
        mapView.onPause();
        super.onPause();
    }

    /**
     * ends map view
     */
    @Override
    protected void onDestroy() {
        mapView.onDestroy();
        super.onDestroy();
    }

    /**
     * initializes map view
     * @param outState
     */
    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        mapView.onSaveInstanceState(outState);
    }

    /**
     * releases resources if memory use is high
     */
    @Override
    public void onLowMemory() {
        super.onLowMemory();
        mapView.onLowMemory();
    }
}
