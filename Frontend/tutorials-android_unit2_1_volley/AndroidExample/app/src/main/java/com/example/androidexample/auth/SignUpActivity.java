package com.example.androidexample.auth;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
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
import com.google.android.material.textfield.TextInputEditText;
import com.android.volley.toolbox.JsonObjectRequest;
import java.util.HashMap;
import java.util.Map;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.nio.charset.StandardCharsets;
import java.util.Objects;

public class SignUpActivity extends AppCompatActivity {
    private Button submit_button;

    private Button cancel_button;

    private TextInputEditText email;

    private TextInputEditText username;

    private TextInputEditText password;

    //private TextInputEditText guide_location;

    //private TextInputEditText guide_title;
    //private TextInputEditText guide_company;
    private TextInputEditText birthday;
    private TextInputEditText age;
    private TextInputEditText phone_number;
    private TextInputEditText bio;
    private TextInputEditText favorite_activities;

    private RadioGroup gender;

    private RadioGroup role;

    private String URL = "http://coms-3090-044.class.las.iastate.edu:8080/auth/register";

    private int gender_choice;

    private int role_choice;

    private String user_id;

    private TextView submit_warning;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sign_up);

        //initialize UI elements
        submit_button = findViewById(R.id.submit_button);
        cancel_button = findViewById(R.id.cancel_pref_button);
        email = findViewById(R.id.email_input);
        username = findViewById(R.id.username_input);
        password = findViewById(R.id.password_input);
        role = findViewById(R.id.role_group);
        //guide_location = findViewById(R.id.guide_location_input);
        //guide_title = findViewById(R.id.guide_job_input);
        //guide_company = findViewById(R.id.guide_place_input);
        gender = findViewById(R.id.gender_group);
        birthday = findViewById(R.id.birthday_input);
        age = findViewById(R.id.age_input);
        bio = findViewById(R.id.bio_input);
        phone_number = findViewById(R.id.phone_input);
        favorite_activities = findViewById(R.id.activities_input);
        submit_warning = findViewById(R.id.submit_warning);
        ConstraintLayout background = findViewById(R.id.signup_background);
        background.setBackgroundColor(Color.rgb(245, 248, 246)); //bt fixing the UI :3

        cancel_button.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(Color.rgb(55, 95, 79)));

        submit_button.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(Color.rgb(55, 95, 79)));

        cancel_button.setTextColor(Color.WHITE);
        submit_button.setTextColor(Color.WHITE);

        int forest = Color.rgb(55, 95, 79);
        int sage = Color.rgb(150, 170, 160);

        email.setTextColor(forest);
        username.setTextColor(forest);
        password.setTextColor(forest);
        birthday.setTextColor(forest);
        age.setTextColor(forest);
        phone_number.setTextColor(forest);
        bio.setTextColor(forest);
        favorite_activities.setTextColor(forest);

        gender.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(sage));
        role.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(sage));

        submit_warning.setTextColor(forest);     //until here :3

        // Setting click listener on the button to the string request
        submit_button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //get responses to check if form is filled out
                //get Text Input
                String stored_email = Objects.requireNonNull(email.getText()).toString();
                String stored_username = Objects.requireNonNull(username.getText()).toString();
                String stored_password = Objects.requireNonNull(password.getText()).toString();
                String stored_birthday = Objects.requireNonNull(birthday.getText()).toString();
                String stored_age = Objects.requireNonNull(age.getText()).toString();
                String stored_bio = Objects.requireNonNull(bio.getText()).toString();
                String stored_phone_number = Objects.requireNonNull(phone_number.getText()).toString();
                String stored_activity = Objects.requireNonNull(favorite_activities.getText()).toString();
                //MainActivity.global_username = stored_username;

                //Get button responses
                gender_choice = gender.getCheckedRadioButtonId();
                role_choice = role.getCheckedRadioButtonId();
                String stored_gender;
                String stored_role;
                RadioButton selected_gender = findViewById(gender_choice);
                if (gender_choice != -1) {
                    stored_gender = selected_gender.getText().toString();
                } else {
                    stored_gender = null;
                }
                RadioButton selected_role = findViewById(role_choice);
                if (role_choice != -1) {
                    stored_role = selected_role.getText().toString();
                } else {
                    stored_role = null;
                }
                //check responses
                if (stored_email.isEmpty() || stored_username.isEmpty() || stored_password.isEmpty() || stored_birthday.isEmpty() ||
                        stored_age.isEmpty() || stored_bio.isEmpty() || stored_phone_number.isEmpty() ||
                        stored_activity.isEmpty() || (stored_gender == null) || (stored_role == null)) {
                    submit_warning.setText("Please Complete Entire Form");
                    submit_warning.setTextColor(Color.RED);
                } else if (!checkPasswordStrength(stored_password)) {
                    submit_warning.setText("Create a Stronger Password");
                    submit_warning.setTextColor(Color.RED);
                } else {
                    makePostReq();
                    //startActivity(new Intent(SignUpActivity.this, HomeActivity.class)); //conflicts with jwt rn so temp ignoring it
                }
            }
        });

        //cancel button set to delete user
        cancel_button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // deleteUser();
                startActivity(new Intent(SignUpActivity.this, LoginActivity.class));
            }
        });
    }

    private boolean checkPasswordStrength(String password) {
        if (password.length() < 7) {
            return false;
        } else if (password.contains("*") || password.contains("$") ||
                password.contains("!") || password.contains("@") || password.contains("#") ||
                password.contains("%") || password.contains("^")) {
            return true;
        } else {
            return false;
        }
    }

    private void makePostReq() {

        //get Text Input
        String stored_email = Objects.requireNonNull(email.getText()).toString();
        String stored_username = Objects.requireNonNull(username.getText()).toString();
        String stored_password = Objects.requireNonNull(password.getText()).toString();
        String stored_birthday = Objects.requireNonNull(birthday.getText()).toString();
        String stored_age = Objects.requireNonNull(age.getText()).toString();
        String stored_bio = Objects.requireNonNull(bio.getText()).toString();
        String stored_phone_number = Objects.requireNonNull(phone_number.getText()).toString();
        JSONArray activity_list = new JSONArray();
        activity_list.put(Objects.requireNonNull(favorite_activities.getText()).toString());

        //Get button responses
        gender_choice = gender.getCheckedRadioButtonId();
        role_choice = role.getCheckedRadioButtonId();
        String stored_gender;
        String stored_role;
        RadioButton selected_gender = findViewById(gender_choice);
        if (gender_choice != -1) {
            stored_gender = selected_gender.getText().toString();
        } else {
            stored_gender = null;
        }
        RadioButton selected_role = findViewById(role_choice);
        if (role_choice != -1) {
            stored_role = selected_role.getText().toString();
        } else {
            stored_role = null;
        }
        assert stored_role != null;
        if (stored_role.equals("Admin")) {
            stored_role = "ADMIN";
        } else if (stored_role.equals("Traveler")) {
            stored_role = "TRAVELER";
        } else {
            stored_role = "GUIDE";
        }

        assert stored_gender != null;
        if (stored_gender.equals("Female")) {
            stored_gender = "FEMALE";
        } else if (stored_gender.equals("Male")) {
            stored_gender = "MALE";
        } else {
            stored_gender = "OTHER";
        }

        String finalStored_role = stored_role;
        String finalStored_gender = stored_gender;
        // Creating a new post request
        StringRequest postRequest = new StringRequest(
                Request.Method.POST,
                URL,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Log.d("Volley Response", response);

                        try {
                            JSONObject jsonObject = new JSONObject(response);

                            JSONObject data = jsonObject.getJSONObject("data");
                            String token = data.getString("token");

                            getSharedPreferences("TripMate", MODE_PRIVATE).edit()
                                    .putString("jwt", token)
                                    .putString("username", stored_username)
                                    .remove("userId")
                                    .apply();

                            Log.d("SIGNUP", "Account created successfully: " + stored_username);

                            fetchNewAccountId(token);

                        } catch (JSONException e) {
                            Log.e("JSON Error", e.toString());
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Log.e("Volley Error", error.toString());
                    }
                }
        ) {
            @Override
            public byte[] getBody() {
                JSONObject jsonObject = new JSONObject();

                try {
                    jsonObject.put("email", stored_email);
                    jsonObject.put("username", stored_username);
                    jsonObject.put("password", stored_password);
                    jsonObject.put("role", finalStored_role);
                    jsonObject.put("gender", finalStored_gender);
                    jsonObject.put("dob", stored_birthday);
                    jsonObject.put("age", stored_age);
                    jsonObject.put("bioDescription", stored_bio);
                    jsonObject.put("phoneNumber", stored_phone_number);
                    jsonObject.put("activities", activity_list);

                } catch (JSONException e) {
                    Log.e("JSON Error", e.toString());
                }

                return jsonObject.toString().getBytes(StandardCharsets.UTF_8);
            }

            @Override
            public String getBodyContentType() {
                return "application/json; charset=UTF-8";
            }
        };

        // Adding request to the Volley request queue
        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(postRequest);
    }
    private void fetchNewAccountId(String token) {

        String url = "http://coms-3090-044.class.las.iastate.edu:8080/account";

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET,
                url,
                null,

                response -> {
                    JSONObject data = response.optJSONObject("data");

                    if (data == null || !data.has("id")) {
                        Log.e("SIGNUP", "Account ID missing: " + response);
                        submit_warning.setText("Account created, but could not load account ID.");
                        return;
                    }

                    long userId = data.optLong("id", -1);

                    if (userId < 1) {
                        submit_warning.setText("Could not find new account ID.");
                        return;
                    }

                    getSharedPreferences("TripMate", MODE_PRIVATE)
                            .edit()
                            .putLong("userId", userId)
                            .apply();

                    Log.d("SIGNUP", "Saved new user ID: " + userId);

                    startActivity(new Intent(SignUpActivity.this, HomeActivity.class));
                    finish();
                },

                error -> {
                    int code = error.networkResponse != null
                            ? error.networkResponse.statusCode : -1;

                    Log.e("SIGNUP", "Account lookup failed: " + code, error);
                    submit_warning.setText("Account created, but account lookup failed: " + code);
                }
        ) {
            @Override
            public Map<String, String> getHeaders() {
                Map<String, String> headers = new HashMap<>();
                headers.put("Authorization", "Bearer " + token);
                return headers;
            }
        };

        VolleySingleton.getInstance(getApplicationContext())
                .addToRequestQueue(request);
    }




    //delete user request
//    private void deleteUser() {
//        String delete_url = URL + "/" + user_id;
//
//        StringRequest deleteRequest = new StringRequest(
//                Request.Method.DELETE,
//                delete_url,
//                new Response.Listener<String>() {
//                    @Override
//                    public void onResponse(String response) {
//                        Log.d("Delete Response", response);
//                    }
//                },
//                new Response.ErrorListener() {
//                    @Override
//                    public void onErrorResponse(VolleyError error) {
//                        Log.e("Delete Error", error.toString());
//                    }
//                }
//        );
//
//        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(deleteRequest);
//   }
}
