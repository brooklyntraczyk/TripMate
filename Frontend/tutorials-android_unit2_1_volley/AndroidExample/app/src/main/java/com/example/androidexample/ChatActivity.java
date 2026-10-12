package com.example.androidexample;

import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class ChatActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout mainLayout = new LinearLayout(this);
        mainLayout.setOrientation(LinearLayout.VERTICAL);
        mainLayout.setGravity(Gravity.CENTER);
        mainLayout.setPadding(40, 40, 40, 40);
        mainLayout.setBackgroundColor(Color.rgb(200, 200, 200));

        TextView title = new TextView(this);
        title.setText("Messaging Hub");
        title.setTextSize(30);
        title.setTextColor(Color.rgb(55, 90, 60));
        title.setGravity(Gravity.CENTER);

        TextView description = new TextView(this);
        description.setText("Your trip conversations will appear here.");
        description.setTextSize(18);
        description.setTextColor(Color.rgb(105, 75, 50));
        description.setGravity(Gravity.CENTER);
        description.setPadding(0, 30, 0, 30);

        Button homeButton = new Button(this);
        homeButton.setText("HOME");
        homeButton.setTextColor(Color.WHITE);
        homeButton.setBackgroundColor(Color.rgb(55, 90, 60));

        homeButton.setOnClickListener(v -> finish());

        mainLayout.addView(title);
        mainLayout.addView(description);
        mainLayout.addView(homeButton);

        setContentView(mainLayout);
    }
}