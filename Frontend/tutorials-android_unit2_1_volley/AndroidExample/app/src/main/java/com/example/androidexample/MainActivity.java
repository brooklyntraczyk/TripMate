
package com.example.androidexample;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.ImageView;
import android.widget.FrameLayout;

public class MainActivity extends AppCompatActivity implements View.OnClickListener {

    //declare button variables
    private Button strBtn, jsonObjBtn, jsonArrBtn, imgBtn;

    public static String global_username;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Create frame for pictures
        FrameLayout mainLayout = new FrameLayout(this); //helps with the picture formating

        // Create center layout for centered things
        LinearLayout centerLayout = new LinearLayout(this);
        centerLayout.setOrientation(LinearLayout.VERTICAL);
        centerLayout.setGravity(Gravity.CENTER);
        centerLayout.setPadding(50, 50, 50, 50);

        mainLayout.setBackgroundColor(Color.rgb(200, 200, 200));

        //create the TripMate title
        TextView title = new TextView(this);
        title.setText("TripMate");
        title.setTextSize(36);
        title.setTextColor(Color.rgb(55, 90, 60));
        title.setGravity(Gravity.CENTER);

        //create subtitle I randomly came up with
        TextView subtitle = new TextView(this);
        subtitle.setText("Plan together. Travel together.\n\n");
        subtitle.setTextSize(18);
        subtitle.setTextColor(Color.rgb(105, 75, 50));
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setPadding(0, 20, 0, 0);

        //create a login button
        Button loginButton = new Button(this);
        loginButton.setText("Lets Go!");
        loginButton.setTextSize(18);
        loginButton.setTextColor(Color.WHITE);
        loginButton.setBackgroundColor(Color.rgb(55, 90, 60));

        //make login button fill the available width
        LinearLayout.LayoutParams buttonParams = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);

        //add views to center layout
        centerLayout.addView(title);
        centerLayout.addView(subtitle);
        centerLayout.addView(loginButton, buttonParams);

        //center the stuff on the screen
        FrameLayout.LayoutParams centerParams = new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.WRAP_CONTENT, Gravity.CENTER);

        mainLayout.addView(centerLayout, centerParams);

        //create mountain illustration
        ImageView mountainImage = new ImageView(this);
        mountainImage.setImageResource(R.drawable.mountani_range_long); //spelt mountain wrong and too lazy to fix it
        mountainImage.setScaleType(ImageView.ScaleType.FIT_END); //FIT_CENTER left a gap at the bottom

        //set mountain height in dp
        int mountainHeight = (int) (220 * getResources().getDisplayMetrics().density);

        //place mountains at the bottom
        FrameLayout.LayoutParams mountainParams = new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, mountainHeight, Gravity.BOTTOM);

        mainLayout.addView(mountainImage, mountainParams);

        //display the layout
        setContentView(mainLayout);

        //open login screen
        loginButton.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, LoginActivity.class);
            startActivity(intent);
        });
    }

    //not much use rn
    @Override
    public void onClick(View v) {
        int id = v.getId();
    }
}
