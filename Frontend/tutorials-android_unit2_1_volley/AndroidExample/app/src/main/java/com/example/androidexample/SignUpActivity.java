package com.example.androidexample;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.RadioGroup;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;

import java.util.Objects;

public class SignUpActivity extends AppCompatActivity {
    private Button submit_button;

    private Button cancel_button;

    private TextInputEditText email;

    private TextInputEditText username;

    private TextInputEditText password;

    private TextInputEditText guide_location;

    private TextInputEditText guide_title;
    private TextInputEditText guide_company;
    private TextInputEditText birthday;
    private TextInputEditText age;
    private TextInputEditText phone_number;
    private TextInputEditText bio;
    private TextInputEditText favorite_activities;

    private RadioGroup gender;

    private RadioGroup role;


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
        guide_location = findViewById(R.id.guide_location_input);
        guide_title = findViewById(R.id.guide_job_input);
        guide_company = findViewById(R.id.guide_place_input);
        gender = findViewById(R.id.gender_group);
        birthday = findViewById(R.id.birthday_input);
        age = findViewById(R.id.age_input);
        bio = findViewById(R.id.bio_input);
        phone_number = findViewById(R.id.phone_number);
        favorite_activities = findViewById(R.id.activity_input);

        //get Text Input
        String stored_email = Objects.requireNonNull(email.getText()).toString();
        String stored_username = Objects.requireNonNull(username.getText()).toString();
        String stored_password = Objects.requireNonNull(password.getText()).toString();
        String stored_guide_location = Objects.requireNonNull(guide_location.getText()).toString();
        String stored_guide_title = Objects.requireNonNull(guide_title.getText()).toString();
        String stored_guide_company = Objects.requireNonNull(guide_company.getText()).toString();
        String stored_birthday = Objects.requireNonNull(birthday.getText()).toString();
        String stored_age = Objects.requireNonNull(age.getText()).toString();
        String stored_bio = Objects.requireNonNull(bio.getText()).toString();
        String stored_phone_number = Objects.requireNonNull(phone_number.getText()).toString();
        String stored_activity = Objects.requireNonNull(email.getText()).toString();

        //get Radio button inputs
        int gender_choice = gender.getCheckedRadioButtonId();
        int role_choice = role.getCheckedRadioButtonId();


        cancel_button.setBackgroundColor(Color.rgb(55,90,60));
        submit_button.setBackgroundColor(Color.rgb(55,90,60));
    }
}
