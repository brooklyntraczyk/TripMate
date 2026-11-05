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

   private ConstraintLayout background;

   private Button create_pin;
   private Button delete_pin;
   private JSONObject selectedLocation;

    private MapView mapView;
    private GoogleMap googleMap;
    private FusedLocationProviderClient locationClient;
    private static final int LOCATION_REQUEST = 1;

    private String token;

    private String mapURL = "http://coms-3090-044.class.las.iastate.edu:8080/map-pin/";

    /**
     * creates screen and initializes UI elements
     * @param savedInstanceState
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.map_activity);

        //jwt stuff
        android.content.SharedPreferences prefs = getSharedPreferences("TripMate", MODE_PRIVATE);
        token = prefs.getString("jwt", null);

        locationClient = LocationServices.getFusedLocationProviderClient(this);
        mapView = findViewById(R.id.mapView);
        background = findViewById(R.id.map_layout);
        home = findViewById(R.id.map_home);
        title = findViewById(R.id.map_title);
        location_info = findViewById(R.id.location_info);
//        create_pin = findViewById(R.id.create_pin_map);
//        delete_pin = findViewById(R.id.del_pin_map);

        //set UI
        background.setBackgroundColor(Color.rgb(150, 170, 160));
        title.setGravity(Gravity.CENTER);
        title.setTextSize(25);
        title.setTypeface(DEFAULT_BOLD);
        title.setTextColor(Color.rgb(55, 95, 79));
        location_info.setTextSize(15);
        location_info.setTextColor(Color.BLACK);
        location_info.setText("Click a pin to see location infomation");


        mapView.onCreate(savedInstanceState);
        mapView.getMapAsync(this);

        //home button listener
        home.setOnClickListener(view -> {
            Intent intent = new Intent(this, HomeActivity.class);
            startActivity(intent);
        });

//        //Location button listener
//        seeLocation.setOnClickListener(view -> {
//            if (selectedLocation != null) {
//                Intent intent = new Intent(this, GuideLocationActivity.class);
//
//                try {
//                    intent.putExtra("id", selectedLocation.getInt("id"));
//                    intent.putExtra("title", selectedLocation.getString("title"));
//                    intent.putExtra("description", selectedLocation.getString("description"));
//
//                    startActivity(intent);
//
//                } catch (JSONException e) {
//                    e.printStackTrace();
//                }
//            } else {
//                location_info.setText("Please click a location first!");
//            }
//        });

//        //create pin button listener
//        create_pin.setOnClickListener(view -> {
//            Intent intent = new Intent(this, CreateMapPin.class);
//            startActivity(intent);
//        });
//
//        //create pin button listener
//        delete_pin.setOnClickListener(view -> {
//           deletePin();
//        });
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
                     String locationTitle = selectedLocation.getString("title");
                     String locationDescription = selectedLocation.getString("description");
                     location_info.setText("LOCATION: " + locationTitle + "\n" + locationDescription);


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
