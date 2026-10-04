package com.example.androidexample;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.RadioGroup;

import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;

import com.google.android.material.textfield.TextInputEditText;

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


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pref);

        submit_button = findViewById(R.id.submit_button);
        cancel_button = findViewById(R.id.cancel_button);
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

        cancel_button.setBackgroundColor(Color.rgb(55,90,60));
        submit_button.setBackgroundColor(Color.rgb(55,90,60));

        ConstraintLayout background = findViewById(R.id.signup_background);
        background.setBackgroundColor(Color.rgb(200, 200, 200));

        // Setting click listener on the button to the string request
        submit_button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String stored_countries = Objects.requireNonNull(countries_list.getText()).toString();
                String stored_states = Objects.requireNonNull(state_list.getText()).toString();
                String stored_activities = Objects.requireNonNull(activity_list.getText()).toString();
            }

        });

        cancel_button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(PrefActivity.this, SettingsActivity.class));
            }
        });

    }
}
