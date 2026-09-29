package com.example.androidexample;

import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class EditProfileActivity extends AppCompatActivity {

    private EditText nameInput;
    private EditText emailInput;
    private EditText passwordInput;
    private Button saveButton;
    private TextView statusText;

    private Button cancelButton;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout mainLayout = new LinearLayout(this);
        mainLayout.setOrientation(LinearLayout.VERTICAL);
        mainLayout.setGravity(Gravity.CENTER);
        mainLayout.setPadding(60, 60, 60, 60);
        mainLayout.setBackgroundColor(Color.rgb(200, 200, 200));

        TextView title = new TextView(this);
        title.setText("Edit Profile");
        title.setTextSize(32);
        title.setTextColor(Color.rgb(55, 90, 60));
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, 0, 0, 40);

        //input boxes
        nameInput = new EditText(this);
        nameInput.setHint("Username");
        nameInput.setTextSize(18);
        nameInput.setSingleLine(true);

        emailInput = new EditText(this);
        emailInput.setHint("Email");
        emailInput.setTextSize(18);
        emailInput.setSingleLine(true);

        passwordInput = new EditText(this);
        passwordInput.setHint("Password");
        passwordInput.setTextSize(18);
        passwordInput.setSingleLine(true);

        //save button creation
        saveButton = new Button(this);
        saveButton.setText("SAVE CHANGES");
        saveButton.setTextSize(18);
        saveButton.setTextColor(Color.WHITE);
        saveButton.setBackgroundColor(Color.rgb(55, 90, 60));

        //create cancel button
        cancelButton = new Button(this);
        cancelButton.setText("CANCEL");
        cancelButton.setTextSize(18);

        //mockoon
        statusText = new TextView(this);
        statusText.setText("");
        statusText.setTextSize(16);
        statusText.setTextColor(Color.rgb(105, 75, 50));
        statusText.setGravity(Gravity.CENTER);
        statusText.setPadding(0, 30, 0, 0);

        mainLayout.addView(title);
        mainLayout.addView(nameInput);
        mainLayout.addView(emailInput);
        mainLayout.addView(passwordInput);
        mainLayout.addView(saveButton);
        mainLayout.addView(cancelButton);
        mainLayout.addView(statusText);

        setContentView(mainLayout);

        saveButton.setOnClickListener(v -> {

            String name = nameInput.getText().toString();
            String email = emailInput.getText().toString();

//            if (name.isEmpty() || email.isEmpty()) {
//                statusText.setText("Please fill out all fields.");
//            } else {
                statusText.setText("Ready to save changes!"); //we dont have backend yet
//            }
        });

        //return to settings
        cancelButton.setOnClickListener(v -> {
            finish();
        });
    }
}