package com.example.androidexample.guide;

import static android.graphics.Typeface.DEFAULT_BOLD;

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

import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;

import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.example.androidexample.R;
import com.example.androidexample.VolleySingleton;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class TravellerLocationActivity extends AppCompatActivity {
    private ImageView image;
    private TextView title;
    private TextView descript;
    private TextView address;
    private TextView link;
    private TextView activities;
    private TextView guides;
    private Button back;
    private ConstraintLayout background;
    private String token;
    private TextView errmsg;
    private int guideId;

    private String guideURL = "http://coms-3090-044.class.las.iastate.edu:8080/guides";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.traveller_locationpg);

        //jwt stuff
        android.content.SharedPreferences prefs = getSharedPreferences("TripMate", MODE_PRIVATE);
        token = prefs.getString("jwt", null);
        guideId = getIntent().getIntExtra("guideId", -1);

        //initailize UI variables
        image = findViewById(R.id.trav_loc_image);
        title = findViewById(R.id.trav_loc_title);
        descript = findViewById(R.id.trav_loc_descript);
        address = findViewById(R.id.trav_loc_address);
        link = findViewById(R.id.trav_loc_link);
        guides = findViewById(R.id.trav_loc_guides);
        activities = findViewById(R.id.trav_loc_activites);
        back = findViewById(R.id.trav_loc_back);
        background = findViewById(R.id.trav_loc_background);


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

        //GET INFO
        makeGetReq();

        //back button
        back.setOnClickListener(v -> {
            finish();
        });


    }

    private void makeGetReq() {
        String req_URL = guideURL;

        StringRequest getRequest = new StringRequest(
                Request.Method.GET,
                req_URL,
                response -> {
                    Log.d("GET Response", response);

                    try {
                        JSONObject jsonObject = new JSONObject(response);

                        Object guideData = jsonObject.get("data");

                        JSONArray guideArray = new JSONArray();

                        if (guideData instanceof JSONArray) {
                            guideArray = (JSONArray) guideData;
                        }
                        else if (guideData instanceof JSONObject) {
                            guideArray.put((JSONObject) guideData);
                        }
                        else {
                            Log.e("JSON Error", "The data field is not an array or object.");
                            title.setText("Location Page Unavailable");
                            descript.setText("Could not load location information.");
                            return;
                        }

                        boolean found = false;

                        for (int i = 0; i < guideArray.length(); i++) {
                            JSONObject data = guideArray.getJSONObject(i);

                            if (data.getInt("id") == guideId) {
                                String setTitle = data.getString("title");
                                String setAddress = data.getString("location");
                                String setDescript = data.getString("description");
                                String setGuides = data.getJSONArray("guideUsers").toString();
                                String setLink = data.getString("link");
                                String setActivities = data.getString("activities");

                                JSONArray pictures = data.getJSONArray("pictures");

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

                                title.setText(setTitle);
                                address.setText("Address: " + setAddress);
                                descript.setText(setDescript);
                                guides.setText("Current Guides: " + setGuides);
                                link.setText("Location Link: " + setLink);
                                activities.setText("Activities: " + setActivities);

                                found = true;
                                break;
                            }
                        }

                        if (!found) {
                            title.setText("Location Page Unavailable");
                            descript.setText("This guide does not have an available location page.");
                        }

                    } catch (JSONException e) {
                        Log.e("JSON Error", "Could not parse guide response: " + e.toString());
                        descript.setText("Could not load location information.");
                    }
                },
                error -> {
                    Log.e("GET Error", error.toString());
                    descript.setText("Could not retrieve location information.");
                }
        ) {
            @Override
            public Map<String, String> getHeaders() {
                return getAuthHeaders();
            }
        };

        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(getRequest);
    }
    private Map<String, String> getAuthHeaders() {
        Map<String, String> headers = new HashMap<>();
        headers.put("Authorization", "Bearer " + token);
        return headers;
    }

}


