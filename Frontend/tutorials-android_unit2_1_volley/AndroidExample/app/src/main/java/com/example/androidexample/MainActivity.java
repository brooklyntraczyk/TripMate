
package com.example.androidexample;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.graphics.Typeface;

import com.example.androidexample.auth.LoginActivity;

// TripMate's new not lame color scheme!!!!!!!!!!!!!!!!!!!!
// Sage Gray (150, 170, 160) - Main background color.
// Forest Green (55, 95, 79) - Titles, text, and navigation.
// Cream (255, 247, 235) - Cards, input fields, and secondary buttons.
// Orange (255, 157, 27) - Main action buttons.
// Muted Gray-Green (105, 115, 105) - Placeholder text.
// White (255, 255, 255) - Light text.
// Dark Gray (68, 68, 68) - Secondary text.
//theres a lot to update still to make it look happier

public class MainActivity extends AppCompatActivity implements View.OnClickListener {

    public static String global_username;

    //convert dp to pixels
    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        //create main layout with forest green background
        FrameLayout mainLayout = new FrameLayout(this);
        mainLayout.setBackgroundResource(R.drawable.bg_gradient);
        //create centered content layout
        LinearLayout centerLayout = new LinearLayout(this);
        centerLayout.setOrientation(LinearLayout.VERTICAL);
        centerLayout.setGravity(Gravity.CENTER);
        centerLayout.setPadding(dp(30), dp(20), dp(30), dp(20));

        //create TripMate title
        TextView title = new TextView(this);
        title.setText("TripMate");
        title.setTextSize(40);
        title.setTextColor(Color.WHITE);
        title.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        title.setGravity(Gravity.CENTER);

        //create subtitle
        TextView subtitle = new TextView(this);
        subtitle.setText("Plan together. Travel together.");
        subtitle.setTextSize(17);
        subtitle.setTextColor(Color.rgb(255, 247, 235));
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setPadding(0, dp(12), 0, dp(38));

        //create orange rounded login button
        Button loginButton = new Button(this);
        loginButton.setText("Let's Go!");
        loginButton.setTextSize(18);
        loginButton.setTextColor(Color.rgb(23, 63, 50));
        loginButton.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        loginButton.setAllCaps(false);
        loginButton.setBackgroundResource(R.drawable.bg_orange_button);
        loginButton.setBackgroundTintList(null);

        //button sizing
        LinearLayout.LayoutParams buttonParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(58));

        //add centered content
        centerLayout.addView(title);
        centerLayout.addView(subtitle);
        centerLayout.addView(loginButton, buttonParams);

        //keep content centered on screen
        FrameLayout.LayoutParams centerParams = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.CENTER);

        mainLayout.addView(centerLayout, centerParams);

        //create mountain illustration
        ImageView mountainImage = new ImageView(this);
        mountainImage.setImageResource(R.drawable.mountani_range_long); //yes I spelled it wrong oops
        mountainImage.setScaleType(ImageView.ScaleType.FIT_END);

        //mountain height
        int mountainHeight = dp(220);

        //place mountains at bottom
        FrameLayout.LayoutParams mountainParams = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                mountainHeight,
                Gravity.BOTTOM);

        mainLayout.addView(mountainImage, mountainParams);

        //display layout
        setContentView(mainLayout);

        //open login screen
        loginButton.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, LoginActivity.class);
            startActivity(intent);
        });
    }

    @Override
    public void onClick(View v) {
        //not currently used
    }
}
