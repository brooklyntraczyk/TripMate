package com.example.androidexample.settings;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Base64;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;

import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.example.androidexample.HomeActivity;
import com.example.androidexample.MainActivity;
import com.example.androidexample.R;
import com.example.androidexample.VolleySingleton;
import com.example.androidexample.trips.MyTrips;
import com.example.androidexample.admin.AdminActivity;
import android.graphics.drawable.GradientDrawable;
import android.widget.Toast;


import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class ProfileDisplay extends AppCompatActivity {

    private Button back_button;

    private Button clear_button;

    private Button my_trips_button;

    private Button home_button;

    private TextView display_countries;

    private TextView display_states;

    private TextView display_activities;

    private TextView display_time;

    private TextView display_gender;

    private TextView display_age;

    private TextView display_season;

    private TextView display_dogs;

    private TextView display_budget;
    private TextView display_group;
    private String token;

    private TextView display_username;

    private TextView display_bio;

    private ImageView profile_photo;


    private String userURL = "http://coms-3090-044.class.las.iastate.edu:8080/account";

    //private String prefsURL = " http://coms-3090-044.class.las.iastate.edu:8080/preferences/" + MainActivity.global_username;
    private String prefsURL = "http://coms-3090-044.class.las.iastate.edu:8080/preferences/";
    private String username;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // JWT stuff
        SharedPreferences prefs =
                getSharedPreferences("TripMate", MODE_PRIVATE);

        token = prefs.getString("jwt", null);

        setContentView(R.layout.display_profile);

        back_button = findViewById(R.id.profile_back_button);
        clear_button = findViewById(R.id.clear_button);
        my_trips_button = findViewById(R.id.profile_mytrips);
        home_button = findViewById(R.id.profile_home);
        profile_photo = findViewById(R.id.profile_image);
        GradientDrawable circle = new GradientDrawable();
        circle.setShape(GradientDrawable.OVAL);
        circle.setColor(Color.rgb(255, 247, 235));
        profile_photo.setBackground(circle);
        profile_photo.setClipToOutline(true);
        display_username = findViewById(R.id.profile_user);
        display_bio = findViewById(R.id.profile_bio);
        display_group = findViewById(R.id.pref_group);
        display_age = findViewById(R.id.pref_age);
        display_budget = findViewById(R.id.pref_budget);
        display_activities = findViewById(R.id.pref_activities);
        display_countries = findViewById(R.id.pref_countries);
        display_states = findViewById(R.id.pref_states);
        display_time = findViewById(R.id.pref_time);
        display_gender = findViewById(R.id.pref_gender);
        display_dogs = findViewById(R.id.pref_dogs);
        display_season = findViewById(R.id.pref_season);

        ConstraintLayout background = findViewById(R.id.profile_background);
        background.setBackgroundColor(Color.rgb(150, 170, 160));

        back_button.setText("Back");
        int green = Color.rgb(55, 95, 79);

        android.content.res.ColorStateList greenTint = android.content.res.ColorStateList.valueOf(green);

        back_button.setBackgroundTintList(greenTint);
        clear_button.setBackgroundTintList(greenTint);
        home_button.setBackgroundTintList(greenTint);
        my_trips_button.setBackgroundTintList(greenTint);

        makeUserGetReq();

        //go back to the settings page
        back_button.setOnClickListener(v -> {
            finish();
        });


        //go back to the correct home page
        home_button.setOnClickListener(v -> {
            String username2 = getSharedPreferences("TripMate", MODE_PRIVATE).getString("username", "");
            Intent intent;
            if (username2.equalsIgnoreCase("admin")) {
                intent = new Intent(ProfileDisplay.this, AdminActivity.class);
            } else {
                intent = new Intent(ProfileDisplay.this, HomeActivity.class);
            }

            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });

        //go to the MyTrips page
        my_trips_button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(ProfileDisplay.this, MyTrips.class));
            }
        });

        //clear prefs
        clear_button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                deletePrefs();
            }
        });
    }

    private void makeUserGetReq() {
     //  username = getSharedPreferences("TripMate", MODE_PRIVATE).getString("username", ""); //jwt
//        String req_URL = userURL ;+ username; //jwt

        StringRequest getRequest = new StringRequest(
                Request.Method.GET,
                userURL,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {

                        Log.d("GET Response", response);

                        try {
                            JSONObject jsonObject = new JSONObject(response);

                            JSONObject data = jsonObject.getJSONObject("data");

                            username = data.getString("username");
                            String bio = data.getString("bioDescription");
//                            String base64Image = jsonObject.getString("profilePic");
//
//                            byte[] imageBytes = Base64.decode(base64Image, Base64.DEFAULT);
//
//                            Bitmap bitmap = BitmapFactory.decodeByteArray(
//                                    imageBytes, 0, imageBytes.length
//                            );

                            //display username and bio
                            display_username.setText(username);
                            display_bio.setText(bio);
//                            profile_photo.setImageBitmap(bitmap);
                            makeGetReq();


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

    private void makeGetReq() {
        String req_URL = prefsURL + username;
        StringRequest getRequest = new StringRequest(
                Request.Method.GET,
                req_URL,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Log.d("PROFILE_PREFS", "GET response: " + response);

                        Log.d("GET Response", response);
                        Log.d("PROFILE_PREFS", "Received preferences: " + response);

                        try {
                            JSONObject jsonObject = new JSONObject(response);

                            JSONObject data = jsonObject.getJSONObject("data");

                            String countries = data.getString("countries");
                            String states = data.getString("usStates");
                            String activities = data.getString("activities");
                            String time = data.getString("time");
                            String group_size = data.getString("groupSize");
                            String gender = data.getString("gender");
                            String budget = data.getString("budget");
                            String season = data.getString("season");
                            String dogs = data.getString("dogs");
                            String age = data.getString("age");

                            //display prefs
                            display_countries.setText("Countries: " + countries);
                            display_states.setText("US States: " + states);
                            display_activities.setText("Activities: " + activities);
                            display_time.setText("Time of Day: " + time);
                            display_group.setText("Group Size: " + group_size);
                            display_gender.setText("Same Gender or Coed?: " + gender);
                            display_budget.setText("Budget: " + budget);
                            display_season.setText("Season: " + season);
                            display_dogs.setText("Do you travel with dogs?: " + dogs);
                            display_age.setText("Group Age Range: " + age);


                        } catch (JSONException e) {
                            Log.e("JSON Error", e.toString());
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Log.e("GET Error", error.toString());
                        int status = error.networkResponse != null ? error.networkResponse.statusCode : -1;

                        Log.e("PROFILE_PREFS", "GET failed with HTTP " + status, error);

                        Toast.makeText(ProfileDisplay.this, "Could not load preferences (" + status + ")", Toast.LENGTH_LONG).show();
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

    //delete prefs
    private void deletePrefs() {
        String delete_url = prefsURL + username;

        StringRequest deleteRequest = new StringRequest(
                Request.Method.DELETE,
                delete_url,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Log.d("Delete Response", response);
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Log.e("Delete Error", error.toString());
                    }
                }
        ){ @Override
        public Map<String, String> getHeaders() {
            return getAuthHeaders();
        }};

        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(deleteRequest);
   }

    @Override
    protected void onResume() {
        super.onResume();
    }

}
