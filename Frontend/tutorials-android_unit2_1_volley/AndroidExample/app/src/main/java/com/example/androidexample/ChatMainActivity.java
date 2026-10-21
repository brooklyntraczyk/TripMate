package com.example.androidexample;

import static android.view.View.TEXT_ALIGNMENT_CENTER;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;

public class ChatMainActivity extends AppCompatActivity {

    private Button home_button;

    private LinearLayout user_list;

    private ConstraintLayout background;

    private TextView title;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.main_chat_activity);

        /* initialize UI elements */
        home_button = findViewById(R.id.main_chat_home);
        user_list = findViewById(R.id.chat_user_list);
        background = findViewById(R.id.main_chat_background);
        title = findViewById(R.id.chat_title);

        background.setBackgroundColor(Color.rgb(150, 170, 160));

        title.setTextSize(30);
        title.setTextColor(Color.rgb(55, 90, 60));
        title.setGravity(Gravity.CENTER);

        home_button.setTextColor(Color.WHITE);
        home_button.setBackgroundColor(Color.rgb(55, 90, 60));

        /* home button listener */
        home_button.setOnClickListener(view -> {
            // got to chat activity
            Intent intent = new Intent(this, HomeActivity.class);
            startActivity(intent);
        });

    }
}