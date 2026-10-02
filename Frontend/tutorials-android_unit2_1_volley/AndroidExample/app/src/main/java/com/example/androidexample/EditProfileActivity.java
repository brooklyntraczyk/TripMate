package com.example.androidexample;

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

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.Objects;

public class EditProfileActivity extends AppCompatActivity {

    private EditText emailInput;
    private EditText phoneInput;
    private EditText dobInput;
    private EditText bioInput;
    private EditText activitiesInput;

    private RadioButton maleButton;
    private RadioButton femaleButton;

    private Button updateButton;
    private Button cancelButton;

    private TextView statusText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        //create scroll view
        ScrollView scrollView = new ScrollView(this);
        scrollView.setBackgroundColor(Color.rgb(200, 200, 200));

        //create main layout
        LinearLayout mainLayout = new LinearLayout(this);
        mainLayout.setOrientation(LinearLayout.VERTICAL);
        mainLayout.setPadding(60, 60, 60, 60);
        mainLayout.setBackgroundColor(Color.rgb(200, 200, 200));

        //title
        TextView title = new TextView(this);
        title.setText("Update Profile");
        title.setTextSize(32);
        title.setTextColor(Color.rgb(55, 90, 60));
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, 0, 0, 40);

        //email
        emailInput = new EditText(this);
        emailInput.setHint("Email");
        emailInput.setTextSize(18);
        emailInput.setSingleLine(true);

        //phone number
        phoneInput = new EditText(this);
        phoneInput.setHint("Phone Number");
        phoneInput.setTextSize(18);
        phoneInput.setSingleLine(true);

        //gender label
        TextView genderText = new TextView(this);
        genderText.setText("Gender");
        genderText.setTextSize(18);
        genderText.setPadding(0, 20, 0, 0);

        //gender buttons
        RadioGroup genderGroup = new RadioGroup(this);
        genderGroup.setOrientation(RadioGroup.HORIZONTAL);

        maleButton = new RadioButton(this);
        maleButton.setText("Male");

        femaleButton = new RadioButton(this);
        femaleButton.setText("Female");

        genderGroup.addView(maleButton);
        genderGroup.addView(femaleButton);

        //birthday
        dobInput = new EditText(this);
        dobInput.setHint("Birthday");
        dobInput.setTextSize(18);
        dobInput.setSingleLine(true);

        //bio
        bioInput = new EditText(this);
        bioInput.setHint("Bio");
        bioInput.setTextSize(18);

        //activities
        activitiesInput = new EditText(this);
        activitiesInput.setHint("Activities (hiking, swimming, biking)");
        activitiesInput.setTextSize(18);

        //update button
        updateButton = new Button(this);
        updateButton.setText("UPDATE PROFILE");
        updateButton.setTextSize(18);
        updateButton.setTextColor(Color.WHITE);
        updateButton.setBackgroundColor(Color.rgb(55, 90, 60));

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

        //add views
        mainLayout.addView(title);
        mainLayout.addView(emailInput);
        mainLayout.addView(phoneInput);
        mainLayout.addView(genderText);
        mainLayout.addView(genderGroup);
        mainLayout.addView(dobInput);
        mainLayout.addView(bioInput);
        mainLayout.addView(activitiesInput);
        mainLayout.addView(updateButton);
        mainLayout.addView(cancelButton);
        mainLayout.addView(statusText);

        scrollView.addView(mainLayout);

        setContentView(scrollView);

        //update profile
        updateButton.setOnClickListener(v -> {
            makeUpdateReq();
        });

        //go back
        cancelButton.setOnClickListener(v -> {
            finish();
        });
    }

    private void makeUpdateReq() {

        String URL = "http://coms-3090-044.class.las.iastate.edu:8080/account";
        try {

            JSONObject body = new JSONObject();
            body.put("email", emailInput.getText().toString());
            body.put("phoneNumber", phoneInput.getText().toString());
            if (maleButton.isChecked()) {
                body.put("gender", "MALE");
            }
            else if (femaleButton.isChecked()) {
                body.put("gender", "FEMALE");
            }
            else {
                body.put("gender", "OTHER");
            }
            body.put("dob", dobInput.getText().toString());
            body.put("bioDescription", bioInput.getText().toString());
            //List<String> activities
            JSONArray activities = new JSONArray();
            activities.put(Objects.requireNonNull(activitiesInput.getText()).toString());

            body.put("activities", activities);

            //send UpdateAccountRequest to /account
            JsonObjectRequest updateRequest =
                    new JsonObjectRequest(
                            Request.Method.PUT,
                            URL,
                            body,

                            response -> {
                                statusText.setText("Profile updated!");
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

            VolleySingleton
                    .getInstance(getApplicationContext())
                    .addToRequestQueue(updateRequest);

        }
        catch (JSONException e) {

            statusText.setText("Could not create update request.");
        }
    }
}