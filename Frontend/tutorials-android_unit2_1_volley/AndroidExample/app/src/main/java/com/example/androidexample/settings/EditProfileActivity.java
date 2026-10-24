package com.example.androidexample.settings;

import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.example.androidexample.VolleySingleton;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class EditProfileActivity extends AppCompatActivity {

    private EditText emailInput;
    private EditText phoneInput;
    private EditText dobInput;
    private EditText bioInput;
    private EditText activitiesInput;

    private RadioButton maleButton;
    private RadioButton femaleButton;
    private RadioButton otherButton;

    private TextView statusText;

    //PUT request
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        //scroll view
        ScrollView scrollView = new ScrollView(this);
        scrollView.setBackgroundColor(Color.rgb(245, 248, 246));
        //create layout
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(60, 60, 60, 60);
        layout.setBackgroundColor(Color.rgb(245, 248, 246));
        //title
        TextView title = new TextView(this);
        title.setText("Edit Profile");
        title.setTextSize(32);
        title.setTextColor(Color.rgb(55, 95, 79));
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, 0, 0, 30);

        //email
        emailInput = new EditText(this);
        emailInput.setHint("Email");
        emailInput.setTextSize(18);
        emailInput.setTextColor(Color.rgb(55, 95, 79));
        emailInput.setHintTextColor(Color.rgb(150, 170, 160));
        emailInput.setSingleLine(true);
        //phone
        phoneInput = new EditText(this);
        phoneInput.setHint("Phone Number");
        phoneInput.setTextSize(18);
        phoneInput.setTextColor(Color.rgb(55, 95, 79));
        phoneInput.setHintTextColor(Color.rgb(150, 170, 160));
        phoneInput.setSingleLine(true);
        //birthday
        dobInput = new EditText(this);
        dobInput.setHint("Birthday");
        dobInput.setTextSize(18);
        dobInput.setTextColor(Color.rgb(55, 95, 79));
        dobInput.setHintTextColor(Color.rgb(150, 170, 160));
        dobInput.setSingleLine(true);
        //gender label
        TextView genderText = new TextView(this);
        genderText.setText("Gender");
        genderText.setTextSize(18);
        genderText.setTextColor(Color.rgb(55, 95, 79));
        //gender buttons
        RadioGroup genderGroup = new RadioGroup(this);
        genderGroup.setOrientation(RadioGroup.HORIZONTAL);
        maleButton = new RadioButton(this);
        maleButton.setText("Male");
        maleButton.setTextColor(Color.rgb(55, 95, 79));
        maleButton.setButtonTintList(android.content.res.ColorStateList.valueOf(Color.rgb(150, 170, 160)));
        femaleButton = new RadioButton(this);
        femaleButton.setText("Female");
        femaleButton.setTextColor(Color.rgb(55, 95, 79));
        femaleButton.setButtonTintList(
                android.content.res.ColorStateList.valueOf(Color.rgb(150, 170, 160)));
        otherButton = new RadioButton(this);
        otherButton.setText("Other");
        otherButton.setTextColor(Color.rgb(55, 95, 79));
        otherButton.setButtonTintList(android.content.res.ColorStateList.valueOf(Color.rgb(150, 170, 160)));
        genderGroup.addView(maleButton);
        genderGroup.addView(femaleButton);
        genderGroup.addView(otherButton);
        //bio
        bioInput = new EditText(this);
        bioInput.setHint("Bio");
        bioInput.setTextSize(18);
        bioInput.setTextColor(Color.rgb(55, 95, 79));
        bioInput.setHintTextColor(Color.rgb(150, 170, 160));
        //activities
        activitiesInput = new EditText(this);
        activitiesInput.setHint("Activities (hiking, swimming, sightseeing)");
        activitiesInput.setTextSize(18);
        activitiesInput.setTextColor(Color.rgb(55, 95, 79));
        activitiesInput.setHintTextColor(Color.rgb(150, 170, 160));
        //update button
        Button updateButton = new Button(this);
        updateButton.setText("UPDATE");
        updateButton.setTextSize(18);
        updateButton.setTextColor(Color.WHITE);
        updateButton.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.rgb(55, 95, 79)));
        //cancel button
        Button cancelButton = new Button(this);
        cancelButton.setText("CANCEL");
        cancelButton.setTextSize(18);
        cancelButton.setTextColor(Color.WHITE);
        cancelButton.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.rgb(150, 170, 160)));
        //status
        statusText = new TextView(this);
        statusText.setText("");
        statusText.setTextSize(16);
        statusText.setTextColor(Color.rgb(55, 95, 79));
        statusText.setGravity(Gravity.CENTER);
        statusText.setPadding(0, 20, 0, 0);

        //add everything
        layout.addView(title);
        layout.addView(emailInput);
        layout.addView(phoneInput);
        layout.addView(dobInput);
        layout.addView(genderText);
        layout.addView(genderGroup);
        layout.addView(bioInput);
        layout.addView(activitiesInput);
        layout.addView(updateButton);
        layout.addView(cancelButton);
        layout.addView(statusText);

        scrollView.addView(layout);
        setContentView(scrollView);

        //update account
        updateButton.setOnClickListener(v -> {
            if (emailInput.getText().toString().isEmpty()) {
                statusText.setText("Enter an email.");
            }
            else if (phoneInput.getText().toString().isEmpty()) {
                statusText.setText("Enter a phone number.");
            }
            else {
                updateUser();
            }
        });

        //go back
        cancelButton.setOnClickListener(v -> finish());
    }

    private void updateUser() {

        String URL = "http://coms-3090-044.class.las.iastate.edu:8080/account";
        try {
            JSONObject body = new JSONObject();
            //email
            body.put("email", emailInput.getText().toString());
            //phone
            body.put("phoneNumber", phoneInput.getText().toString());
            //gender
            if (maleButton.isChecked()) {
                body.put("gender", "MALE");
            }
            else if (femaleButton.isChecked()) {
                body.put("gender", "FEMALE");
            }
            else {
                body.put("gender", "OTHER");
            }

            //birthday
            body.put("dob", dobInput.getText().toString());
            //bio
            body.put("bioDescription", bioInput.getText().toString());

            //activities
            JSONArray activities = new JSONArray();
            String activitiesText = activitiesInput.getText().toString();

            if (!activitiesText.isEmpty()) {
                String[] activityList = activitiesText.split(",");

                for (String activity : activityList) {
                    activities.put(activity.trim());
                }
            }

            body.put("activities", activities);

            //create PUT request
            JsonObjectRequest updateRequest = new JsonObjectRequest(
                    Request.Method.PUT,
                    URL,
                    body,

                    response -> {
                        statusText.setText("Account updated!");
                        finish();
                    },

                    error -> {
                        if (error.networkResponse != null) {
                            statusText.setText("Update failed: " + error.networkResponse.statusCode);
                        }
                        else {
                            statusText.setText("Could not connect to server.");
                        }
                    }
            );

            //send request
            VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(updateRequest);

        }
        catch (JSONException e) {
            statusText.setText("Could not create update request.");
        }
    }
}