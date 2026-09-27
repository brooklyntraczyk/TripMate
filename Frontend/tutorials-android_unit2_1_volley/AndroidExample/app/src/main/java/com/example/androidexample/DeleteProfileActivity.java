package com.example.androidexample;

import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class DeleteProfileActivity extends AppCompatActivity {

    private Button deleteButton;
    private Button cancelButton;
    private TextView statusText;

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
        title.setText("Delete Account");
        title.setTextSize(32);
        title.setTextColor(Color.rgb(55, 90, 60));
        title.setGravity(Gravity.CENTER);

        //create warning
        TextView warningText = new TextView(this);
        warningText.setText("Are you sure you want to delete your account?");
        warningText.setTextSize(18);
        warningText.setTextColor(Color.rgb(105, 75, 50));
        warningText.setGravity(Gravity.CENTER);
        warningText.setPadding(0, 30, 0, 40);

        //create delete button
        deleteButton = new Button(this);
        deleteButton.setText("DELETE ACCOUNT");
        deleteButton.setTextSize(18);

        //create cancel button
        cancelButton = new Button(this);
        cancelButton.setText("CANCEL");
        cancelButton.setTextSize(18);

        //create status text
        statusText = new TextView(this);
        statusText.setText("");
        statusText.setTextSize(16);
        statusText.setGravity(Gravity.CENTER);
        statusText.setPadding(0, 30, 0, 0);

        //add everything to layout
        mainLayout.addView(title);
        mainLayout.addView(warningText);
        mainLayout.addView(deleteButton);
        mainLayout.addView(cancelButton);
        mainLayout.addView(statusText);

        setContentView(mainLayout);

        //temporary delete action
        deleteButton.setOnClickListener(v -> {
            statusText.setText("Delete account ready for backend.");
        });

        //return to settings
        cancelButton.setOnClickListener(v -> {
            finish();
        });
    }
}