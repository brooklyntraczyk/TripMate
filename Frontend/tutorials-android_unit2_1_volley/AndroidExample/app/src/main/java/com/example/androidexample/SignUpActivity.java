package com.example.androidexample;

import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.google.android.material.textfield.TextInputEditText;

import java.util.HashMap;
import java.util.Map;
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

    private String URL_STRING_REQ = "http://10.0.2.2:3000/signup";

    private int gender_choice;

    private int role_choice;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sign_up);

        //initialize UI elements
        submit_button = findViewById(R.id.submit_button);
        cancel_button = findViewById(R.id.cancel_button);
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


        cancel_button.setBackgroundColor(Color.rgb(55,90,60));
        submit_button.setBackgroundColor(Color.rgb(55,90,60));

        // Setting click listener on the button to trigger the string request
        submit_button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                makeStringReq();
            }
        });
    }

    private void makeStringReq() {

        //get Text Input
        String stored_email = Objects.requireNonNull(email.getText()).toString();
        String stored_username = Objects.requireNonNull(username.getText()).toString();
        String stored_password = Objects.requireNonNull(password.getText()).toString();
        String stored_birthday = Objects.requireNonNull(birthday.getText()).toString();
        String stored_age = Objects.requireNonNull(age.getText()).toString();
        String stored_bio = Objects.requireNonNull(bio.getText()).toString();
        String stored_phone_number = Objects.requireNonNull(phone_number.getText()).toString();
        String stored_activity = Objects.requireNonNull(favorite_activities.getText()).toString();

        //Get button responses
        gender_choice = gender.getCheckedRadioButtonId();
        role_choice = role.getCheckedRadioButtonId();
        String stored_gender;
        String stored_role;
        RadioButton selected_gender =  findViewById(gender_choice);
        if(gender_choice != -1){
            stored_gender = selected_gender.getText().toString();
        } else {
            stored_gender = null;
        }
        RadioButton selected_role =  findViewById(role_choice);
        if(role_choice != -1){
            stored_role = selected_role.getText().toString();
        } else {
            stored_role = null;
        }

        // Creating a new String request
        StringRequest stringRequest = new StringRequest(
                Request.Method.POST, // HTTP method (POST request)
                URL_STRING_REQ, // API URL
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        // Log the response for debugging purposes
                        Log.d("Volley Response", response);

                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        // Log the error details
                        Log.e("Volley Error", error.toString());

                    }
                }
        ) {

            @Override
            protected Map<String, String> getParams() {
                // Parameters for the request (if needed)
                Map<String, String> params = new HashMap<>();
                //Example parameters (uncomment if needed)
                params.put("username", stored_username);
                params.put("password", stored_password);
                params.put("email", stored_email);
                params.put("role", stored_role);
                params.put("gender", stored_gender);
                params.put("birthday", stored_birthday);
                params.put("age", stored_age);
                params.put("phone number", stored_phone_number);
                params.put("bio", stored_bio);
                params.put("favorite activites", stored_activity);

                return params;
            }
        };

        // Adding request to the Volley request queue
        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(stringRequest);
    }
}
