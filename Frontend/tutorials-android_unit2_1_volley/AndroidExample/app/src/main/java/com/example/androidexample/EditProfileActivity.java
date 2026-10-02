package com.example.androidexample;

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

import org.json.JSONObject;

import java.nio.charset.StandardCharsets;

public class EditProfileActivity extends AppCompatActivity {

    private EditText emailInput;
    private EditText phoneInput;
    private TextView statusText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        //create layout
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setPadding(60, 60, 60, 60);
        layout.setBackgroundColor(Color.rgb(200, 200, 200));

        //title
        TextView title = new TextView(this);
        title.setText("Edit Profile");
        title.setTextSize(32);
        title.setTextColor(Color.rgb(55, 90, 60));
        title.setGravity(Gravity.CENTER);

        //email
        emailInput = new EditText(this);
        emailInput.setHint("Current Email");
        emailInput.setTextSize(18);
        emailInput.setSingleLine(true);

        //phone
        phoneInput = new EditText(this);
        phoneInput.setHint("New Phone Number");
        phoneInput.setTextSize(18);
        phoneInput.setSingleLine(true);

        //update button
        Button updateButton = new Button(this);
        updateButton.setText("UPDATE");
        updateButton.setTextSize(18);
        updateButton.setTextColor(Color.WHITE);
        updateButton.setBackgroundColor(Color.rgb(55, 90, 60));

        //cancel button
        Button cancelButton = new Button(this);
        cancelButton.setText("CANCEL");
        cancelButton.setTextSize(18);

        //status
        statusText = new TextView(this);
        statusText.setText("");
        statusText.setTextSize(16);
        statusText.setGravity(Gravity.CENTER);

        //add everything
        layout.addView(title);
        layout.addView(emailInput);
        layout.addView(phoneInput);
        layout.addView(updateButton);
        layout.addView(cancelButton);
        layout.addView(statusText);

        setContentView(layout);

        //update account
        updateButton.setOnClickListener(v -> {

            String email = emailInput.getText().toString();
            String phone = phoneInput.getText().toString();

            if (email.isEmpty()) {
                statusText.setText("Enter your current email.");
            }
            else if (phone.isEmpty()) {
                statusText.setText("Enter a new phone number.");
            }
            else {
                updateUser(email, phone);
            }
        });

        //go back
        cancelButton.setOnClickListener(v -> finish());
    }







    private void updateUser(String email, String phone) {

        String url = "http://coms-3090-044.class.las.iastate.edu:8080/account";

        StringRequest request = new StringRequest(
                Request.Method.PUT,
                url,
                response -> {
                    statusText.setText("Account updated!");
                },
                error -> {
                    if (error.networkResponse != null) {
                        statusText.setText(
                                "Failed: " + error.networkResponse.statusCode
                        );
                    } else {
                        statusText.setText("Could not connect to server.");
                    }
                }
        ) {

            @Override
            public byte[] getBody() {

                JSONObject body = new JSONObject();

                try {
                    body.put("email", email);
                    body.put("phoneNumber", phone);
                }
                catch (Exception e) {
                    e.printStackTrace();
                }

                return body.toString()
                        .getBytes(StandardCharsets.UTF_8);
            }

            @Override
            public String getBodyContentType() {
                return "application/json";
            }
        };

        VolleySingleton.getInstance(getApplicationContext())
                .addToRequestQueue(request);
    }
}