package com.example.androidexample.settings;

import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import com.example.androidexample.VolleySingleton;

public class DeleteProfileActivity extends AppCompatActivity {

    private EditText usernameInput;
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
        title.setPadding(0, 0, 0, 40);

        //create warning
        TextView warningText = new TextView(this);
        warningText.setText("Enter your username to delete your account.");
        warningText.setTextSize(18);
        warningText.setGravity(Gravity.CENTER);
        warningText.setPadding(0, 0, 0, 30);

        //username input
        usernameInput = new EditText(this);
        usernameInput.setHint("Username");
        usernameInput.setTextSize(18);
        usernameInput.setSingleLine(true);

        //delete button
        deleteButton = new Button(this);
        deleteButton.setText("DELETE ACCOUNT");
        deleteButton.setTextSize(18);
        deleteButton.setTextColor(Color.WHITE);
        deleteButton.setBackgroundColor(Color.rgb(105, 75, 50));

        //cancel button
        cancelButton = new Button(this);
        cancelButton.setText("CANCEL");
        cancelButton.setTextSize(18);

        //status text
        statusText = new TextView(this);
        statusText.setText("");
        statusText.setTextSize(16);
        statusText.setTextColor(Color.rgb(105, 75, 50));
        statusText.setGravity(Gravity.CENTER);
        statusText.setPadding(0, 30, 0, 0);

        //add everything to layout
        mainLayout.addView(title);
        mainLayout.addView(warningText);
        mainLayout.addView(usernameInput);
        mainLayout.addView(deleteButton);
        mainLayout.addView(cancelButton);
        mainLayout.addView(statusText);

        setContentView(mainLayout);

        //delete button
        deleteButton.setOnClickListener(v -> {

            String username = usernameInput.getText().toString();

            if (username.isEmpty()) {
                statusText.setText("Enter your username.");
            }
            else {
                makeDeleteReq(username);
            }
        });

        //cancel button
        cancelButton.setOnClickListener(v -> {
            finish();
        });
    }





    private void makeDeleteReq(String username) {

        //put username at the end of the URL
        String URL = "http://coms-3090-044.class.las.iastate.edu:8080/account/" + username;

        //create DELETE request
        StringRequest deleteRequest = new StringRequest(
                Request.Method.DELETE,
                URL,

                response -> {
                    statusText.setText("Account deleted!");
                },

                error -> {

                    if (error.networkResponse != null) {

                        statusText.setText("Delete failed: " + error.networkResponse.statusCode);

                    }
                    else {
                        statusText.setText("Could not connect to server.");
                    }
                }
        );

        //send request
        VolleySingleton
                .getInstance(getApplicationContext())
                .addToRequestQueue(deleteRequest);
    }
}