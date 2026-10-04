package com.example.androidexample;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;

import java.util.Objects;

public class PrefActivity extends AppCompatActivity{

    private Button submit_button;

    private Button cancel_button;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pref);

        submit_button = findViewById(R.id.submit_button);
        cancel_button = findViewById(R.id.cancel_button);
       // countries_list = findViewById(R.id.submit_button);

        cancel_button.setBackgroundColor(Color.rgb(55,90,60));
        submit_button.setBackgroundColor(Color.rgb(55,90,60));

        ConstraintLayout background = findViewById(R.id.signup_background);
        background.setBackgroundColor(Color.rgb(200, 200, 200));

        // Setting click listener on the button to the string request
        submit_button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                //String stored_countries = Objects.requireNonNull(.getText()).toString();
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
