package com.example.androidexample.guide;

import static android.graphics.Typeface.DEFAULT_BOLD;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Base64;
import android.util.Log;
import android.view.Gravity;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import org.json.JSONArray;

import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;

import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.example.androidexample.HomeActivity;
import com.example.androidexample.R;
import com.example.androidexample.VolleySingleton;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class GuideLocationActivity extends AppCompatActivity {

    private ImageView image;
    private TextView title;
    private TextView descript;
    private TextView address;
    private TextView link;
    private TextView activities;
    private TextView guides;
    private Button back;
    private Button del_loc;
    private Button del_pin;
    private TextView errmsg;
    private ConstraintLayout background;
    private Button createPin;
    private String token;
    private int guideid = -1;
    private int mapid;

    private String guideURL = "http://coms-3090-044.class.las.iastate.edu:8080/guides";

    private String mapURL = "http://coms-3090-044.class.las.iastate.edu:8080/map-pin";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.guide_locationpg);

        //jwt stuff
        android.content.SharedPreferences prefs = getSharedPreferences("TripMate", MODE_PRIVATE);
        token = prefs.getString("jwt", null);

        //initailize UI variables
        image = findViewById(R.id.guide_loc_image);
        title = findViewById(R.id.guide_loc_title);
        descript = findViewById(R.id.guide_loc_descript);
        address = findViewById(R.id.guide_loc_address);
        link = findViewById(R.id.guide_loc_link);
        guides = findViewById(R.id.guide_loc_guides);
        activities = findViewById(R.id.guide_loc_activities);
        back = findViewById(R.id.guide_loc_back);
        del_loc = findViewById(R.id.guide_loc_del);
        del_pin = findViewById(R.id.guide_loc_del_pin);
        background = findViewById(R.id.guide_loc_background);
        errmsg = findViewById(R.id.guide_loc_err);
        createPin = findViewById(R.id.guide_loc_create_pin);

        //initialize UI elements
        background.setBackgroundColor(Color.rgb(150, 170, 160));
        title.setGravity(Gravity.CENTER);
        title.setTextSize(25);
        title.setTypeface(DEFAULT_BOLD);
        title.setTextColor(Color.rgb(55, 95, 79));
        guides.setTextSize(20);
        guides.setTextColor(Color.BLACK);
        link.setTextSize(20);
        link.setTextColor(Color.BLUE);
        activities.setTextSize(20);
        activities.setTextColor(Color.BLACK);
        address.setTextSize(20);
        address.setTextColor(Color.BLACK);
        descript.setTextSize(20);
        descript.setTextColor(Color.BLACK);
        errmsg.setTextSize(20);
        errmsg.setTextColor(Color.BLACK);

        //get Guide id
        Getid();

        //GET INFO
        makeGetReq();

        //back button
        back.setOnClickListener(v -> {
            finish();
        });

        //delete location button listener
        del_loc.setOnClickListener(view -> {
            deleteLoc();
        });

        //delete pin button listener
        del_pin.setOnClickListener(view -> {
            deletePin();
        });

        //map pin button listener
        createPin.setOnClickListener(view -> {
            Intent intent = new Intent(this, CreateMapPin.class);
            startActivity(intent);
        });


    }


    private void makeGetReq() {
        String req_URL = guideURL + "/me";

        StringRequest getRequest = new StringRequest(
                Request.Method.GET,
                req_URL,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {

                        Log.d("GET Response", response);

                        try {
                            // Get the main JSON object
                            JSONObject jsonObject = new JSONObject(response);

                            // DATA IS A SINGLE OBJECT, NOT AN ARRAY
                            JSONObject guide = jsonObject.getJSONObject("data");

                            // Get guide information
                            String setTitle = guide.getString("title");
                            String setAddress = guide.getString("location");
                            String setDescript = guide.getString("description");
                            String setLink = guide.getString("link");
                            String setActivities = guide.getString("activities");
                            guideid = guide.getInt("id");

                            // guideUsers is an array
                            JSONArray guideUsers = guide.getJSONArray("guideUsers");

                            String setGuides = guideUsers.toString();

                            // Pictures is an array of Base64 strings
                            JSONArray pictures = guide.getJSONArray("pictures");

                            if (pictures.length() > 0) {

                                String base64Image = pictures.getString(0);

                                byte[] imageBytes = Base64.decode(
                                        base64Image,
                                        Base64.DEFAULT
                                );

                                Bitmap bitmap = BitmapFactory.decodeByteArray(
                                        imageBytes,
                                        0,
                                        imageBytes.length
                                );

                                if (bitmap != null) {
                                    image.setImageBitmap(bitmap);
                                }
                            }

                            // Display guide information
                            title.setText(setTitle);
                            address.setText("Address: " + setAddress);
                            descript.setText(setDescript);
                            guides.setText("Current Guides: " + setGuides);
                            link.setText("Location Link: " + setLink);
                            activities.setText("Activities: " + setActivities);

                        } catch (JSONException e) {
                            Log.e("JSON Error", e.toString());
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Log.e("GET Error", error.toString());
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

    private void Getid() {
        String req_URL = mapURL + "/my-pins";

        StringRequest getRequest = new StringRequest(
                Request.Method.GET,
                req_URL,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {

                        Log.d("GET Response", response);

                        try {
                            // Get the main JSON object
                            JSONObject jsonObject = new JSONObject(response);

                            // Get the data array
                            JSONArray mapArray = jsonObject.getJSONArray("data");

                            // Check if the array has at least one instance
                            if (mapArray.length() > 0) {

                                // Get the FIRST map pin
                                JSONObject map = mapArray.getJSONObject(0);

                                // Save its ID
                                mapid = map.getInt("id");

                                Log.d("MAP ID", "First map ID: " + mapid);


                            } else {
                                Log.d("MAP ID", "No map pins found");
                            }

                        } catch (JSONException e) {
                            Log.e("JSON Error", e.toString());
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Log.e("GET Error", error.toString());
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

    private void deletePin(){
        //create DELETE request
        String URL = mapURL + "/" + mapid;
        StringRequest deleteRequest = new StringRequest(
                Request.Method.DELETE,
                URL,

                response -> {
                    errmsg.setText("Pin deleted!");
                },

                error -> {

                    if (error.networkResponse != null) {

                        errmsg.setText("Delete failed: " + error.networkResponse.statusCode);

                    }
                    else {
                        errmsg.setText("Could not connect to server.");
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



    private void deleteLoc(){
        //create DELETE request
        String URL = guideURL + "/me";
        StringRequest deleteRequest = new StringRequest(
                Request.Method.DELETE,
                URL,

                response -> {
                    errmsg.setText("Location deleted!");
                },

                error -> {

                    if (error.networkResponse != null) {

                        errmsg.setText("Delete failed: " + error.networkResponse.statusCode);

                    }
                    else {
                        errmsg.setText("Could not connect to server.");
                    }
                }
        ){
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

}
