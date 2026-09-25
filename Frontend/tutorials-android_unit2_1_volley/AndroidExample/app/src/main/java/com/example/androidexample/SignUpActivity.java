package com.example.androidexample;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.RadioGroup;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;

public class SignUpActivity extends AppCompatActivity {
    private Button submit_button;

    private Button cancel_button;

    private TextInputEditText email;

    private TextInputEditText username;

    private TextInputEditText password;

    private TextInputEditText guide_job;

    private TextInputEditText guide_title;

    private TextInputEditText guide_company;

    private TextInputEditText birthday;

    private TextInputEditText phone_number;

    private TextInputEditText bio;

    private TextInputEditText favorite_activities;

    private RadioGroup gender;

    private RadioGroup role;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sign_up);

        //intitalize UI elements
        submit_button = findViewById(R.id.submit_button);
        cancel_button = findViewById(R.id.cancel_button);

        cancel_button.setBackgroundColor(Color.rgb(55,90,60));
        submit_button.setBackgroundColor(Color.rgb(55,90,60));
    }
}
