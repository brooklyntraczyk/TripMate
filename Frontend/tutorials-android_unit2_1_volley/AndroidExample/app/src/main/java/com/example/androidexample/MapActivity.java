package com.example.androidexample;

import static android.graphics.Typeface.BOLD;
import static android.graphics.Typeface.DEFAULT_BOLD;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.MapView;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.tasks.CancellationTokenSource;

public class MapActivity extends AppCompatActivity  implements OnMapReadyCallback {

   private Button home;

   private TextView title;

   private TextView location_info;

   private ConstraintLayout background;

   private Button createPin;

    private MapView mapView;
    private GoogleMap googleMap;
    private FusedLocationProviderClient locationClient;
    private static final int LOCATION_REQUEST = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.map_activity);

        locationClient = LocationServices.getFusedLocationProviderClient(this);
        mapView = findViewById(R.id.mapView);
        background = findViewById(R.id.map_layout);
        home = findViewById(R.id.map_home);
        title = findViewById(R.id.map_title);
        location_info = findViewById(R.id.location_info);
        createPin = findViewById(R.id.create_pin);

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

        //map pin button listener
        createPin.setOnClickListener(view -> {
            Intent intent = new Intent(this, CreateMapPin.class);
            startActivity(intent);
        });
    }

    @Override
    public void onMapReady(GoogleMap map) {
        googleMap = map;

        // Example location: Iowa State University
        LatLng location = new LatLng(42.0267, -93.6465);

        // Add a marker
        googleMap.addMarker(new MarkerOptions()
                .position(location)
                .title("Iowa State University"));

        //when marker is clicked
        googleMap.setOnMarkerClickListener(marker -> {
            String placeName = marker.getTitle();

            location_info.setText("LOCATION: " + placeName);

            return true;
        });

        // Move the camera to the location
        googleMap.moveCamera(
                CameraUpdateFactory.newLatLngZoom(location, 15)
        );

       //center to phone location
        getPhoneLocation();
    }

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

    @Override
    protected void onResume() {
        super.onResume();
        mapView.onResume();
    }

    @Override
    protected void onPause() {
        mapView.onPause();
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        mapView.onDestroy();
        super.onDestroy();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        mapView.onSaveInstanceState(outState);
    }

    @Override
    public void onLowMemory() {
        super.onLowMemory();
        mapView.onLowMemory();
    }
}
