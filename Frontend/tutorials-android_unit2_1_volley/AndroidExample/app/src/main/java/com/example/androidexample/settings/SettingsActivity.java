
package com.example.androidexample.settings;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.androidexample.HomeActivity;

public class SettingsActivity extends AppCompatActivity {
    private Button cancelButton;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        //create main layout
        LinearLayout mainLayout = new LinearLayout(this);
        mainLayout.setOrientation(LinearLayout.VERTICAL);
        mainLayout.setGravity(Gravity.CENTER);
        mainLayout.setPadding(60, 60, 60, 60);
        mainLayout.setBackgroundColor(Color.rgb(150, 170, 160));

        //create title
        TextView title = new TextView(this);
        title.setText("Settings");
        title.setTextSize(32);
        title.setTextColor(Color.rgb(55, 95, 79));
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, 0, 0, 40);
        title.setTypeface(null, android.graphics.Typeface.BOLD);

        //create profile button
        Button profileButton = new Button(this);
        profileButton.setText("VIEW PROFILE");
        profileButton.setTextSize(18);

        //create all user prefs
        Button alluserButton = new Button(this);
        alluserButton.setText("ALL USER PREFS");
        alluserButton.setTextSize(18);


        //create edit profile button
        Button editProfileButton = new Button(this);
        editProfileButton.setText("UPDATE USER INFORMATION");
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

        //update preferences button
        Button update_pref_button = new Button(this);
        update_pref_button.setText("UPDATE PREFERENCES");
        update_pref_button.setTextSize(18);


        //create cancel button
        cancelButton = new Button(this);
        cancelButton.setText("CANCEL");
        cancelButton.setTextSize(18);

        //style buttons to match TripMate theme
        Button[] buttons = {
                profileButton,
                editProfileButton,
                update_pref_button,
                alluserButton,
                deleteAccountButton,
                cancelButton
        };
        //instead of styling each, this will keep them consistent if we add more
        for (Button button : buttons) {
            button.setBackgroundTintList(
                    android.content.res.ColorStateList.valueOf(Color.rgb(255, 247, 235))
            );
            button.setTextColor(Color.rgb(55, 95, 79));
            button.setAllCaps(false);

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            params.setMargins(0, 8, 0, 8);
            button.setLayoutParams(params);
        }

        //style cancel button
        cancelButton.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(Color.rgb(55, 95, 79))
        );
        cancelButton.setTextColor(Color.WHITE);

        //add everything to layout
        mainLayout.addView(title);
        mainLayout.addView(profileButton);
        mainLayout.addView(editProfileButton);
        mainLayout.addView(update_pref_button);
        mainLayout.addView(alluserButton);
        mainLayout.addView(deleteAccountButton);
        mainLayout.addView(cancelButton);

        mainLayout.addView(statusText);

        setContentView(mainLayout);

        profileButton.setOnClickListener(v -> {
            Intent intent = new Intent(SettingsActivity.this, ProfileDisplay.class);
            startActivity(intent);
        });

        alluserButton.setOnClickListener(v -> {
            Intent intent = new Intent(SettingsActivity.this, AllUserPrefs.class);
            startActivity(intent);
        });

        //open edit profile page
        editProfileButton.setOnClickListener(v -> {
            Intent intent = new Intent(SettingsActivity.this, EditProfileActivity.class);
            startActivity(intent);
        });

        //go to pref form
        update_pref_button.setOnClickListener(v -> {
            Intent intent = new Intent(SettingsActivity.this, PrefActivity.class);
            startActivity(intent);
        });

        deleteAccountButton.setOnClickListener(v -> {
            Intent intent = new Intent(SettingsActivity.this, DeleteProfileActivity.class);
            startActivity(intent);
        });

        //return to settings
        cancelButton.setOnClickListener(v -> {
            finish();
//            Intent intent = new Intent(SettingsActivity.this, HomeActivity.class);
//            startActivity(intent);
        });
    }
}
