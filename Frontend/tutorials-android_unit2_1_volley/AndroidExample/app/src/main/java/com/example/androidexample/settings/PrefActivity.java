package com.example.androidexample.settings;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;

import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.example.androidexample.MainActivity;
import com.example.androidexample.R;
import com.example.androidexample.VolleySingleton;
import com.google.android.material.textfield.TextInputEditText;

import org.json.JSONException;
import org.json.JSONObject;

import java.nio.charset.StandardCharsets;
import java.util.Objects;

public class PrefActivity extends AppCompatActivity{

    private Button submit_button;

    private Button cancel_button;

    private TextInputEditText countries_list;

    private TextInputEditText state_list;

    private TextInputEditText activity_list;

    private RadioGroup gender;

    private int gender_choice;

    private RadioGroup age_range;

    private int age_choice;

    private RadioGroup group_size;

    private int group_choice;

    private RadioGroup budget_range;

    private int budget_choice;

    private RadioGroup time;

    private int time_choice;

    private RadioGroup season;

    private int season_choice;

    private RadioGroup dogs;

    private int dog_choice;

    private TextView submit_warning;

    private Boolean profileExists = false;
    private boolean validationErrorShown = false;

    //private String prefsURL = " http://coms-3090-044.class.las.iastate.edu:8080/preferences/" + MainActivity.global_username;
    private String prefsURL; //jwt stuff

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        String username = getSharedPreferences("TripMate", MODE_PRIVATE).getString("username", ""); //jwt
        prefsURL = "http://coms-3090-044.class.las.iastate.edu:8080/preferences/" + username; //jwt

        setContentView(R.layout.activity_pref);

        submit_button = findViewById(R.id.submit_button);
        cancel_button = findViewById(R.id.cancel_pref_button);
        countries_list = findViewById(R.id.countries_list);
        state_list = findViewById(R.id.states_list);
        activity_list = findViewById(R.id.activities_pref);
        gender = findViewById(R.id.gender_group);
        age_range = findViewById(R.id.age_range);
        group_size = findViewById(R.id.group_size);
        budget_range = findViewById(R.id.budget_range);
        time = findViewById(R.id.time_group);
        season = findViewById(R.id.season_choice);
        dogs = findViewById(R.id.dog_choice);
        submit_warning = findViewById(R.id.submit_warning);

        android.content.res.ColorStateList greenTint = android.content.res.ColorStateList.valueOf(Color.rgb(55, 95, 79));
        cancel_button.setBackgroundTintList(greenTint);
        submit_button.setBackgroundTintList(greenTint);
        cancel_button.setTextColor(Color.WHITE);
        submit_button.setTextColor(Color.WHITE);

        ConstraintLayout background = findViewById(R.id.signup_background);
        background.setBackgroundColor(Color.rgb(150, 170, 160));

        checkProfileExists();

        // Setting click listener on the button to the string request
        submit_button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String stored_countries = Objects.requireNonNull(countries_list.getText()).toString();
                String stored_states = Objects.requireNonNull(state_list.getText()).toString();
                String stored_activities = Objects.requireNonNull(activity_list.getText()).toString();

                //radio buttons
                gender_choice = gender.getCheckedRadioButtonId();
                RadioButton selected_gender = findViewById(gender_choice);
                String stored_gender;
                if (gender_choice != -1) {
                    stored_gender = selected_gender.getText().toString();
                } else {
                    stored_gender = null;
                }
                age_choice = age_range.getCheckedRadioButtonId();
                RadioButton selected_age = findViewById(age_choice);
                String stored_age;
                if (age_choice != -1) {
                    stored_age = selected_age.getText().toString();
                } else {
                    stored_age = null;
                }
                group_choice = group_size.getCheckedRadioButtonId();
                RadioButton selected_group = findViewById(group_choice);
                String stored_group;
                if (group_choice != -1) {
                    stored_group = selected_group.getText().toString();
                } else {
                    stored_group = null;
                }
                budget_choice = budget_range.getCheckedRadioButtonId();
                RadioButton selected_budget = findViewById(budget_choice);
                String stored_budget;
                if (budget_choice != -1) {
                    stored_budget = selected_budget.getText().toString();
                } else {
                    stored_budget = null;
                }
                time_choice = time.getCheckedRadioButtonId();
                RadioButton selected_time = findViewById(time_choice);
                String stored_time;
                if (time_choice != -1) {
                    stored_time = selected_time.getText().toString();
                } else {
                    stored_time = null;
                }
                season_choice = season.getCheckedRadioButtonId();
                RadioButton selected_season = findViewById(season_choice);
                String stored_season;
                if (season_choice != -1) {
                    stored_season = selected_season.getText().toString();
                } else {
                    stored_season = null;
                }
                dog_choice = dogs.getCheckedRadioButtonId();
                RadioButton selected_dog = findViewById(dog_choice);
                String stored_dog;
                if (dog_choice != -1) {
                    stored_dog = selected_dog.getText().toString();
                } else {
                    stored_dog = null;
                }

                //check if responded

                String errorMessage = null;

                if (stored_countries.trim().isEmpty()) {
                    errorMessage = "Please enter preferred countries";
                } else if (stored_states.trim().isEmpty()) {
                    errorMessage = "Please enter preferred states";
                } else if (stored_activities.trim().isEmpty()) {
                    errorMessage = "Please enter preferred activities";
                } else if (stored_group == null) {
                    errorMessage = "Please select a group size";
                } else if (stored_age == null) {
                    errorMessage = "Please select an age range";
                } else if (stored_budget == null) {
                    errorMessage = "Please select a budget";
                } else if (stored_time == null) {
                    errorMessage = "Please select a time of day";
                } else if (stored_gender == null) {
                    errorMessage = "Please select a gender preference";
                } else if (stored_season == null) {
                    errorMessage = "Please select a season";
                } else if (stored_dog == null) {
                    errorMessage = "Please select a dog preference";
                }

                if (errorMessage != null) {
                    validationErrorShown = true;

                    submit_warning.setText(errorMessage);
                    submit_warning.setVisibility(View.VISIBLE);

                    Toast.makeText(PrefActivity.this, errorMessage, Toast.LENGTH_LONG).show();
                    return;
                }

                if (profileExists) {
                    makePutReq();
                } else {
                    makePostReq();
                }
            }

        });

        cancel_button.setOnClickListener(v -> {
            finish();
        });

    }

    private void makePostReq() {

        //get Text Input
        String stored_countries = Objects.requireNonNull(countries_list.getText()).toString();
        String stored_states = Objects.requireNonNull(state_list.getText()).toString();
        String stored_activities = Objects.requireNonNull(activity_list.getText()).toString();


        //Get button responses
        gender_choice = gender.getCheckedRadioButtonId();
        age_choice = age_range.getCheckedRadioButtonId();
        time_choice = time.getCheckedRadioButtonId();
        budget_choice = budget_range.getCheckedRadioButtonId();
        group_choice = group_size.getCheckedRadioButtonId();
        dog_choice = dogs.getCheckedRadioButtonId();
        season_choice = season.getCheckedRadioButtonId();
        String stored_gender;
        String stored_age;
        String stored_time;
        String stored_budget;
        String stored_group;
        String stored_dog;
        String stored_season;
        RadioButton selected_gender =  findViewById(gender_choice);
        if(gender_choice != -1){
            stored_gender = selected_gender.getText().toString();
        } else {
            stored_gender = null;
        }
        RadioButton selected_age =  findViewById(age_choice);
        if(age_choice != -1){
            stored_age = selected_age.getText().toString();
        } else {
            stored_age = null;
        }
        RadioButton selected_group =  findViewById(group_choice);
        if(group_choice != -1){
            stored_group = selected_group.getText().toString();
        } else {
            stored_group = null;
        }
        RadioButton selected_budget =  findViewById(budget_choice);
        if(budget_choice != -1){
            stored_budget = selected_budget.getText().toString();
        } else {
            stored_budget = null;
        }
        RadioButton selected_time =  findViewById(time_choice);
        if(time_choice != -1){
            stored_time = selected_time.getText().toString();
        } else {
            stored_time = null;
        }
        RadioButton selected_season =  findViewById(season_choice);
        if(season_choice != -1){
            stored_season = selected_season.getText().toString();
        } else {
            stored_season = null;
        }
        RadioButton selected_dog =  findViewById(dog_choice);
        if(dog_choice != -1){
            stored_dog = selected_dog.getText().toString();
        } else {
            stored_dog = null;
        }

        // Creating a new post request
        StringRequest postRequest = new StringRequest(
                Request.Method.POST,
                prefsURL,

                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Log.d("PREF_SAVE", "POST success: " + response);

                        Toast.makeText(
                                PrefActivity.this,
                                "Preferences saved!",
                                Toast.LENGTH_SHORT
                        ).show();

                        setResult(RESULT_OK);
                        finish();
                    }


    },

                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        int status = error.networkResponse != null
                                ? error.networkResponse.statusCode : -1;

                        Log.e("PREF_SAVE", "POST failed: " + status, error);

                        Toast.makeText(
                                PrefActivity.this,
                                "Save failed (HTTP " + status + ")",
                                Toast.LENGTH_LONG).show();
                    }
                }

        ) {
            @Override
            public byte[] getBody() {
                JSONObject jsonObject = new JSONObject();

                try {
                    jsonObject.put("countries", stored_countries);
                    jsonObject.put("usStates", stored_states);
                    jsonObject.put("groupSize", stored_group);
                    jsonObject.put("budget", stored_budget);
                    jsonObject.put("gender", stored_gender);
                    jsonObject.put("season", stored_season);
                    jsonObject.put("time", stored_time);
                    jsonObject.put("dogs", stored_dog);
                    jsonObject.put("age", stored_age);
                    jsonObject.put("activities", stored_activities);

                } catch (JSONException e) {
                    Log.e("JSON Error", e.toString());
                }

                return jsonObject.toString().getBytes(StandardCharsets.UTF_8);
            }

            @Override
            public String getBodyContentType() {
                return "application/json; charset=UTF-8";
            }
            @Override
            public java.util.Map<String, String> getHeaders() {
                java.util.Map<String, String> headers = new java.util.HashMap<>();

                String token = getSharedPreferences("TripMate", MODE_PRIVATE).getString("jwt", "");

                if (!token.isEmpty()) {
                    headers.put("Authorization", "Bearer " + token);
                }

                return headers;
            }
        };

        // Adding request to the Volley request queue
        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(postRequest);
    }

    private void makePutReq() {

        //get Text Input
        String stored_countries = Objects.requireNonNull(countries_list.getText()).toString();
        String stored_states = Objects.requireNonNull(state_list.getText()).toString();
        String stored_activities = Objects.requireNonNull(activity_list.getText()).toString();


        //Get button responses
        gender_choice = gender.getCheckedRadioButtonId();
        age_choice = age_range.getCheckedRadioButtonId();
        time_choice = time.getCheckedRadioButtonId();
        budget_choice = budget_range.getCheckedRadioButtonId();
        group_choice = group_size.getCheckedRadioButtonId();
        dog_choice = dogs.getCheckedRadioButtonId();
        season_choice = season.getCheckedRadioButtonId();

        String stored_gender;
        String stored_age;
        String stored_time;
        String stored_budget;
        String stored_group;
        String stored_dog;
        String stored_season;

        RadioButton selected_gender = findViewById(gender_choice);
        if(gender_choice != -1){
            stored_gender = selected_gender.getText().toString();
        } else {
            stored_gender = null;
        }

        RadioButton selected_age = findViewById(age_choice);
        if(age_choice != -1){
            stored_age = selected_age.getText().toString();
        } else {
            stored_age = null;
        }

        RadioButton selected_group = findViewById(group_choice);
        if(group_choice != -1){
            stored_group = selected_group.getText().toString();
        } else {
            stored_group = null;
        }

        RadioButton selected_budget = findViewById(budget_choice);
        if(budget_choice != -1){
            stored_budget = selected_budget.getText().toString();
        } else {
            stored_budget = null;
        }

        RadioButton selected_time = findViewById(time_choice);
        if(time_choice != -1){
            stored_time = selected_time.getText().toString();
        } else {
            stored_time = null;
        }

        RadioButton selected_season = findViewById(season_choice);
        if(season_choice != -1){
            stored_season = selected_season.getText().toString();
        } else {
            stored_season = null;
        }

        RadioButton selected_dog = findViewById(dog_choice);
        if(dog_choice != -1){
            stored_dog = selected_dog.getText().toString();
        } else {
            stored_dog = null;
        }


        // Creating a new PUT request
        StringRequest putRequest = new StringRequest(
                Request.Method.PUT,
                prefsURL,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Log.d("Volley Response", response);
                        Toast.makeText(PrefActivity.this, "Preferences saved!", Toast.LENGTH_SHORT).show();

                        setResult(RESULT_OK);
                        finish();


                        try {
                            JSONObject jsonObject = new JSONObject(response);

                            //String user_id = jsonObject.getString(MainActivity.global_username); //jwt
                            String user_id = jsonObject.optString("username", ""); //jwt

                            Log.d("Username", user_id);

                        } catch (JSONException e) {
                            Log.e("JSON Error", e.toString());
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Log.e("Volley Error", error.toString());
                        int status = error.networkResponse != null ? error.networkResponse.statusCode : -1;

                        Log.e("PREF_SAVE", "Save failed. HTTP status: " + status, error);

                        Toast.makeText(PrefActivity.this, "Could not save preferences (" + status + ")", Toast.LENGTH_LONG).show();
                    }
                }
        ) {
            @Override
            public byte[] getBody() {
                JSONObject jsonObject = new JSONObject();

                try {
                    jsonObject.put("countries", stored_countries);
                    jsonObject.put("usStates", stored_states);
                    jsonObject.put("groupSize", stored_group);
                    jsonObject.put("budget", stored_budget);
                    jsonObject.put("gender", stored_gender);
                    jsonObject.put("season", stored_season);
                    jsonObject.put("time", stored_time);
                    jsonObject.put("dogs", stored_dog);
                    jsonObject.put("age", stored_age);
                    jsonObject.put("activities", stored_activities);

                } catch (JSONException e) {
                    Log.e("JSON Error", e.toString());
                }

                return jsonObject.toString().getBytes(StandardCharsets.UTF_8);
            }

            @Override
            public String getBodyContentType() {
                return "application/json; charset=UTF-8";
            }
            @Override
            public java.util.Map<String, String> getHeaders() {
                java.util.Map<String, String> headers =
                        new java.util.HashMap<>();

                String token = getSharedPreferences("TripMate", MODE_PRIVATE)
                        .getString("jwt", "");

                if (!token.isEmpty()) {
                    headers.put("Authorization", "Bearer " + token);
                }

                return headers;
            }
        };

        // Adding request to the Volley request queue
        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(putRequest);
    }



    private void checkProfileExists() {
        submit_warning.setText("Checking saved preferences...");
        submit_warning.setVisibility(View.VISIBLE);

        StringRequest getRequest = new StringRequest(
                Request.Method.GET,
                prefsURL,
                response -> {
                    profileExists = true;
                    submit_button.setEnabled(true);

                    if (!validationErrorShown) {
                        submit_warning.setText("");
                        submit_warning.setVisibility(View.GONE);
                    }

                    Log.d("Profile", "Preferences already exist");
                },
                error -> {
                    int status = error.networkResponse != null
                            ? error.networkResponse.statusCode : -1;

                    if (status == 404) {
                        profileExists = false;

                        if (!validationErrorShown) {
                            submit_warning.setText("");
                            submit_warning.setVisibility(View.GONE);
                        }

                        Log.d("Profile", "No preferences saved yet");
                    } else {
                        if (!validationErrorShown) {
                            submit_warning.setText(
                                    "Could not check preferences (HTTP " + status + ")");
                            submit_warning.setVisibility(View.VISIBLE);
                        }

                        Log.e("Profile", "Preference check failed", error);
                    }

                    submit_button.setEnabled(true);
                }
        ) {
            @Override
            public java.util.Map<String, String> getHeaders() {
                java.util.Map<String, String> headers =
                        new java.util.HashMap<>();

                String token = getSharedPreferences("TripMate", MODE_PRIVATE)
                        .getString("jwt", "");

                if (!token.isEmpty()) {
                    headers.put("Authorization", "Bearer " + token);
                }

                return headers;
            }
        };

        VolleySingleton.getInstance(getApplicationContext())
                .addToRequestQueue(getRequest);
    }
}


