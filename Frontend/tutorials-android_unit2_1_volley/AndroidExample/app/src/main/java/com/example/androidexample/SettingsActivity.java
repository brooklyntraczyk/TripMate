package com.example.androidexample;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class SettingsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        //create main layout
        LinearLayout mainLayout = new LinearLayout(this);
        mainLayout.setOrientation(LinearLayout.VERTICAL);
        mainLayout.setGravity(Gravity.CENTER);
        mainLayout.setPadding(60, 60, 60, 60);
        mainLayout.setBackgroundColor(Color.rgb(200, 200, 200));

        //create title
        TextView title = new TextView(this);
        title.setText("Settings");
        title.setTextSize(32);
        title.setTextColor(Color.rgb(55, 90, 60));
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, 0, 0, 40);

        //create edit profile button
        Button editProfileButton = new Button(this);
        editProfileButton.setText("EDIT PROFILE");
        editProfileButton.setTextSize(18);

        //create delete account button
        Button deleteAccountButton = new Button(this);
        deleteAccountButton.setText("DELETE ACCOUNT");
        deleteAccountButton.setTextSize(18);

        //create status message
        TextView statusText = new TextView(this);
        statusText.setText("");
        statusText.setTextSize(16);
        statusText.setGravity(Gravity.CENTER);
        statusText.setPadding(0, 30, 0, 0);

        //add everything to layout
        mainLayout.addView(title);
        mainLayout.addView(editProfileButton);
        mainLayout.addView(deleteAccountButton);
        mainLayout.addView(statusText);

        setContentView(mainLayout);

        //open edit profile page
        editProfileButton.setOnClickListener(v -> {
            Intent intent = new Intent(SettingsActivity.this, EditProfileActivity.class);
            startActivity(intent);
        });

        deleteAccountButton.setOnClickListener(v -> {
            Intent intent = new Intent(SettingsActivity.this, DeleteProfileActivity.class);
            startActivity(intent);
        });
    }
}