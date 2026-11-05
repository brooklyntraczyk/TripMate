package com.example.androidexample.guide;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.androidexample.auth.LoginActivity;
import com.example.androidexample.settings.AllUserPrefs;
import com.example.androidexample.settings.DeleteProfileActivity;
import com.example.androidexample.settings.EditProfileActivity;
import com.example.androidexample.settings.PrefActivity;
import com.example.androidexample.settings.ProfileDisplay;


public class GuideSettings extends AppCompatActivity {
    //app colors
    private final int green = Color.rgb(55, 95, 79);
    private final int cream = Color.rgb(255, 247, 235);
    private final int sage = Color.rgb(150, 170, 160);
    private final int red = Color.rgb(170, 65, 65);

    //convert dp to pixels
    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density);
    }

    //rounded background
    private GradientDrawable roundedBackground(int color, int radius) {
        GradientDrawable background = new GradientDrawable();
        background.setColor(color);
        background.setCornerRadius(dp(radius));
        return background;
    }

    //create styled settings button
    private Button createButton(String text) {
        Button button = new Button(this);
        button.setText(text);
        button.setTextSize(15);
        button.setTextColor(green);
        button.setAllCaps(false);
        button.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        button.setBackground(roundedBackground(cream, 12));
        button.setBackgroundTintList(null);
        return button;
    }

    //add button with consistent spacing
    private void addButton(LinearLayout layout, Button button) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, dp(55));

        params.bottomMargin = dp(12);
        layout.addView(button, params);
    }

    //section heading
    private TextView createSectionTitle(String text) {
        TextView title = new TextView(this);
        title.setText(text);
        title.setTextSize(20);
        title.setTextColor(Color.WHITE);
        title.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        title.setPadding(0, dp(18), 0, dp(12));
        return title;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        //main layout
        LinearLayout mainLayout = new LinearLayout(this);
        mainLayout.setOrientation(LinearLayout.VERTICAL);
        mainLayout.setBackgroundColor(sage);

        ScrollView scrollView = new ScrollView(this);

        LinearLayout contentLayout = new LinearLayout(this);
        contentLayout.setOrientation(LinearLayout.VERTICAL);
        contentLayout.setPadding(dp(20), dp(25), dp(20), dp(25));

        //title
        TextView title = new TextView(this);
        title.setText("Settings");
        title.setTextSize(30);
        title.setTextColor(Color.WHITE);
        title.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        title.setGravity(Gravity.CENTER);

        TextView subtitle = new TextView(this);
        subtitle.setText("Manage your TripMate account");
        subtitle.setTextSize(15);
        subtitle.setTextColor(cream);
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setPadding(0, dp(6), 0, dp(20));

        contentLayout.addView(title);
        contentLayout.addView(subtitle);

        //profile section
        contentLayout.addView(createSectionTitle("My Account"));

        Button profileButton = createButton("VIEW PROFILE");
        Button editProfileButton = createButton("UPDATE USER INFORMATION");

        addButton(contentLayout, profileButton);
        addButton(contentLayout, editProfileButton);

        //preferences section
        contentLayout.addView(createSectionTitle("Preferences"));

        Button updatePrefButton = createButton("UPDATE PREFERENCES");
        Button allUserButton = createButton("ALL USER PREFS");

        addButton(contentLayout, updatePrefButton);
        addButton(contentLayout, allUserButton);

        //guide section
        contentLayout.addView(createSectionTitle("Guide"));

        Button createLocationButton = createButton("CREATE/EDIT LOCATION");
        Button viewLocationButton = createButton("VIEW LOCATION");
        Button listAllLocationsButton = createButton("LIST ALL LOCATIONS");

        addButton(contentLayout, createLocationButton);
        addButton(contentLayout, viewLocationButton);
        addButton(contentLayout, listAllLocationsButton);

        //account actions section
        contentLayout.addView(createSectionTitle("Account Actions"));

        Button logoutButton = createButton("LOG OUT");
        logoutButton.setTextColor(Color.WHITE);
        logoutButton.setBackground(roundedBackground(green, 12));

        Button deleteAccountButton = createButton("DELETE ACCOUNT");
        deleteAccountButton.setTextColor(Color.WHITE);
        deleteAccountButton.setBackground(roundedBackground(red, 12));

        addButton(contentLayout, logoutButton);
        addButton(contentLayout, deleteAccountButton);

        scrollView.addView(contentLayout);

        mainLayout.addView(scrollView, new LinearLayout.LayoutParams(-1, 0, 1));

        //bottom cancel button
        Button cancelButton = createButton("BACK");
        cancelButton.setTextColor(Color.WHITE);
        cancelButton.setBackground(roundedBackground(green, 12));

        LinearLayout.LayoutParams backParams = new LinearLayout.LayoutParams(-1, dp(50));
        backParams.setMargins(dp(20), dp(5), dp(20), dp(15));

        mainLayout.addView(cancelButton, backParams);

        setContentView(mainLayout);

        //view profile
        profileButton.setOnClickListener(v -> {
            Intent intent = new Intent(GuideSettings.this, ProfileDisplay.class);
            startActivity(intent);
        });

        //edit profile
        editProfileButton.setOnClickListener(v -> {
            Intent intent = new Intent(GuideSettings.this, EditProfileActivity.class);
            startActivity(intent);
        });

        //update preferences
        updatePrefButton.setOnClickListener(v -> {
            Intent intent = new Intent(GuideSettings.this, PrefActivity.class);
            startActivity(intent);
        });

        //Create Location
        createLocationButton.setOnClickListener(v -> {
            Intent intent = new Intent(GuideSettings.this, GuideLocationForm.class);
            intent.putExtra("guideId", -1);
            startActivity(intent);
        });

        //View Location
        viewLocationButton.setOnClickListener(v -> {
            Intent intent = new Intent(GuideSettings.this, GuideLocationActivity.class);
            startActivity(intent);
        });

        //View All Locations
        listAllLocationsButton.setOnClickListener(v -> {
            Intent intent = new Intent(GuideSettings.this, ListAllLocations.class);
            startActivity(intent);
        });

        //all user preferences
        allUserButton.setOnClickListener(v -> {
            Intent intent = new Intent(GuideSettings.this, AllUserPrefs.class);
            startActivity(intent);
        });

        //delete account
        deleteAccountButton.setOnClickListener(v -> {
            Intent intent = new Intent(GuideSettings.this, DeleteProfileActivity.class);
            startActivity(intent);
        });

        //log out
        logoutButton.setOnClickListener(v -> logout());

        //return to previous screen
        cancelButton.setOnClickListener(v -> finish());
    }

    //log out current user
    private void logout() {

        SharedPreferences preferences = getSharedPreferences("TripMate", MODE_PRIVATE);

        preferences.edit().remove("jwt").remove("username").remove("userId").apply();

        Intent intent = new Intent(GuideSettings.this, LoginActivity.class);

        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);

        startActivity(intent);
        finish();
    }
}


