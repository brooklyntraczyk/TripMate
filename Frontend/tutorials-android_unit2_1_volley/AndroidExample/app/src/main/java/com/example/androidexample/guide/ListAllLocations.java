package com.example.androidexample.guide;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.example.androidexample.R;
import com.example.androidexample.VolleySingleton;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.w3c.dom.Text;

import java.util.HashMap;
import java.util.Map;

public class ListAllLocations extends AppCompatActivity {
    private Button back;
    private LinearLayout list;
    private ConstraintLayout background;
    private String token;
    private String guideURL = "http://coms-3090-044.class.las.iastate.edu:8080/guides";
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.listalllocations);

        //set UI variables
        back = findViewById(R.id.all_loc_back);
        list = findViewById(R.id.all_loc_list);
        background = findViewById(R.id.list_all_loc_background);

        //set UI
        background.setBackgroundColor(Color.rgb(150, 170, 160));

        //jwt stuff
        android.content.SharedPreferences prefs = getSharedPreferences("TripMate", MODE_PRIVATE);
        token = prefs.getString("jwt", null);

        //display location list
        getAllLocations();

        //back button
        back.setOnClickListener(view -> {
            Intent intent = new Intent(this, GuideSettings.class);
            startActivity(intent);
        });
    }

    private void getAllLocations() {
        String req_URL = guideURL;
        StringRequest getRequest = new StringRequest(
                Request.Method.GET,
                req_URL,

                response -> {
                    Log.d("GET Response", response);

                    try {
                        JSONObject jsonObject = new JSONObject(response);
                        JSONArray locations = jsonObject.getJSONArray("data");

                        for (int i = 0; i < locations.length(); i++) {
                            JSONObject locationObject = locations.getJSONObject(i);

                            String address = locationObject.getString("location");
                            String link = locationObject.getString("link");
                            String title = locationObject.getString("title");

                            TextView location = new TextView(this);
                            location.setText(title + "\n" + address + "\n" + link);
                            location.setTextSize(20);
                            location.setTextColor(Color.BLACK);
                            list.addView(location);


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

    private Map<String, String> getAuthHeaders() {
        Map<String, String> headers = new HashMap<>();
        headers.put("Authorization", "Bearer " + token);
        return headers;
    }

}
