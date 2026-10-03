package com.example.androidexample;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;

import org.json.JSONException;
import org.json.JSONObject;

public class LoginActivity extends AppCompatActivity {

    private EditText usernameInput;
    private EditText passwordInput;
    private Button loginButton;
    private TextView statusText;
    private TextView signupLink;

    private static final String LOGIN_URL = "http://coms-3090-044.class.las.iastate.edu:8080/auth/login"; //mockoon is http://10.0.2.2:3000/login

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
        title.setText("TripMate");
        title.setTextSize(36);
        title.setTextColor(Color.rgb(55, 90, 60));
        title.setGravity(Gravity.CENTER);

        //create subtitle
        TextView subtitle = new TextView(this);
        subtitle.setText("Adventure starts here.");
        subtitle.setTextSize(18);
        subtitle.setTextColor(Color.rgb(105, 75, 50));
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setPadding(0, 10, 0, 40);

        //create email input
        usernameInput = new EditText(this);
        usernameInput.setHint("Username");
        usernameInput.setTextSize(18);
        usernameInput.setSingleLine(true);
        usernameInput.setInputType(InputType.TYPE_CLASS_TEXT); //type class variation designed specifically for entering e-mail addresses. I learned this.

        //create password input
        passwordInput = new EditText(this);
        passwordInput.setHint("Password");
        passwordInput.setTextSize(18);
        passwordInput.setSingleLine(true);
        passwordInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD); //Android input type constant used to hide secure text input like passwords

        //create login button
        loginButton = new Button(this);
        loginButton.setText("LOGIN");
        loginButton.setTextSize(18);
        loginButton.setTextColor(Color.WHITE);
        loginButton.setBackgroundColor(Color.rgb(55, 90, 60));

        //create status text
        statusText = new TextView(this);
        statusText.setText("");
        statusText.setTextSize(16);
        statusText.setTextColor(Color.rgb(105, 75, 50));
        statusText.setGravity(Gravity.CENTER);
        statusText.setPadding(0, 30, 0, 0);

        //create signup link
        signupLink = new TextView(this);
        signupLink.setText("Don't have an account? Sign Up"); //basically whole message is a link
        signupLink.setTextSize(16);
        signupLink.setTextColor(Color.rgb(55, 90, 60));
        signupLink.setGravity(Gravity.CENTER);
        signupLink.setPadding(0, 40, 0, 0);
        signupLink.setClickable(true);

        //add everything to layout
        mainLayout.addView(title);
        mainLayout.addView(subtitle);
        mainLayout.addView(usernameInput);
        mainLayout.addView(passwordInput);
        mainLayout.addView(loginButton);
        mainLayout.addView(statusText);
        mainLayout.addView(signupLink);

        //display layout
        setContentView(mainLayout);

        //no mock server, practice
//        loginButton.setOnClickListener(v -> {
//            String email = emailInput.getText().toString();
//            String password = passwordInput.getText().toString();
//
//            if (email.isEmpty() || password.isEmpty()) {
//                statusText.setText("Please enter your email and password.");
//            } else {
//                Intent intent = new Intent(LoginActivity.this, HomeActivity.class);
//                startActivity(intent);
//            }
//        });

        //check login inputs when button is clicked
        loginButton.setOnClickListener(v -> {

            String username = usernameInput.getText().toString();
            String password = passwordInput.getText().toString();

            if (username.isEmpty() || password.isEmpty()) {
                statusText.setText("Please enter your username and password.");
            } else {
                loginUser(username, password);
                //statusText.setText("Ready to login!");
            }
        });

        signupLink.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, SignUpActivity.class);
            startActivity(intent);
        });

//        signupLink.setOnClickListener(v -> {
//            Intent intent = new Intent(LoginActivity.this, SignupActivity.class);
//            startActivity(intent);
//        });
    }
    private void loginUser(String username, String password) {

        //create JSON object to send to server
        JSONObject loginData = new JSONObject();

        try {
            loginData.put("username", username);
            loginData.put("password", password);
            MainActivity.global_username = username;
        } catch (JSONException e) {
            statusText.setText("Error creating login request.");
            return;
        }

        //create POST request
        JsonObjectRequest loginRequest = new JsonObjectRequest(
                Request.Method.POST,
                LOGIN_URL,
                loginData,

                //successful response
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {

                        try {
                            String message = response.getString("message");

                            statusText.setText(message);

                            //wait 2 seconds before opening homepage
                            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                                Intent intent = new Intent(LoginActivity.this, HomeActivity.class);
                                startActivity(intent);
                                finish();
                            }, 200);

                        } catch (JSONException e) {
                            statusText.setText("Could not read server response.");
                        }
                    }
                },

                //error response
//                new Response.ErrorListener() {
//                    @Override
//                    public void onErrorResponse(VolleyError error) {
//
//                        if (error.networkResponse != null &&
//                                error.networkResponse.statusCode == 401) {
//
//                            statusText.setText("Invalid username or password.");
//
//                        } else {
//
//                            statusText.setText("Could not connect to server.");
//                        }
//                    }
//                }
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {

                        if (error.networkResponse != null &&
                                error.networkResponse.statusCode == 401) {

                            statusText.setText("Invalid username or password.");

                        } else if (error.networkResponse != null) {

                            statusText.setText(
                                    "Server error: " + error.networkResponse.statusCode
                            );

                        } else {

                            statusText.setText("Could not connect to server.");
                        }
                    }
                }
        );


        //add request to Volley queue
        VolleySingleton
                .getInstance(getApplicationContext())
                .addToRequestQueue(loginRequest);
    }}