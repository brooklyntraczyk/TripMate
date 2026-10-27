package com.example.androidexample.auth;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.util.Log;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.graphics.Typeface;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.example.androidexample.HomeActivity;
import com.example.androidexample.MainActivity;
import com.example.androidexample.admin.AdminActivity;
import com.example.androidexample.NotificationService;
import com.example.androidexample.R;
import com.example.androidexample.VolleySingleton;
import com.android.volley.Request;
import com.android.volley.toolbox.StringRequest;
import org.json.JSONObject;
import org.json.JSONException;

import java.util.HashMap;
import java.util.Map;

import org.json.JSONException;
import org.json.JSONObject;

public class LoginActivity extends AppCompatActivity {

    private EditText usernameInput;
    private EditText passwordInput;
    private TextView statusText;

    private static final String LOGIN_URL = "http://coms-3090-044.class.las.iastate.edu:8080/auth/login";

    //convert dp to pixels
    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        //main background
        LinearLayout mainLayout = new LinearLayout(this);
        mainLayout.setOrientation(LinearLayout.VERTICAL);
        mainLayout.setBackgroundColor(Color.rgb(55, 95, 79));

        //top green header
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.VERTICAL);
        header.setGravity(Gravity.CENTER);
        header.setPadding(dp(20), dp(20), dp(20), dp(15));

        //compass logo placeholder
        TextView logo = new TextView(this);
        logo.setText("✧✦");
        logo.setTextSize(40);
        logo.setTextColor(Color.WHITE);
        logo.setGravity(Gravity.CENTER);

        //app title
        TextView title = new TextView(this);
        title.setText("TripMate");
        title.setTextSize(34);
        title.setTextColor(Color.WHITE);
        title.setGravity(Gravity.CENTER);
        title.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        title.setPadding(0, dp(8), 0, 0);

        //subtitle
        TextView subtitle = new TextView(this);
        subtitle.setText("Adventure starts here");
        subtitle.setTextSize(16);
        subtitle.setTextColor(Color.rgb(255, 247, 235));
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setPadding(0, dp(4), 0, 0);

        header.addView(logo);
        header.addView(title);
        header.addView(subtitle);

        mainLayout.addView(header, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(230)));

        //cream card
        ScrollView scrollView = new ScrollView(this);
        scrollView.setFillViewport(true);
        scrollView.setBackgroundResource(R.drawable.bg_card);
        scrollView.setClipToOutline(true);

        LinearLayout cardLayout = new LinearLayout(this);
        cardLayout.setOrientation(LinearLayout.VERTICAL);
        cardLayout.setPadding(dp(26), dp(28), dp(26), dp(25));

        //welcome title
        TextView welcome = new TextView(this);
        welcome.setText("Welcome back");
        welcome.setTextSize(24);
        welcome.setTextColor(Color.rgb(20, 44, 36));
        welcome.setTypeface(Typeface.DEFAULT, Typeface.BOLD);

        //welcome subtitle
        TextView welcomeSubtitle = new TextView(this);
        welcomeSubtitle.setText("Log in to pick up your trip plans");
        welcomeSubtitle.setTextSize(14);
        welcomeSubtitle.setTextColor(Color.rgb(105, 125, 115));
        welcomeSubtitle.setPadding(0, dp(4), 0, dp(24));

        //username input
        usernameInput = new EditText(this);
        usernameInput.setHint("Username");
        usernameInput.setTextSize(16);
        usernameInput.setSingleLine(true);
        usernameInput.setInputType(InputType.TYPE_CLASS_TEXT);
        usernameInput.setPadding(dp(18), 0, dp(18), 0);
        usernameInput.setBackgroundResource(R.drawable.bg_input);

        LinearLayout.LayoutParams inputParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(56));
        inputParams.setMargins(0, 0, 0, dp(15));

        //password input
        passwordInput = new EditText(this);
        passwordInput.setHint("Password");
        passwordInput.setTextSize(16);
        passwordInput.setSingleLine(true);
        passwordInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        passwordInput.setPadding(dp(18), 0, dp(18), 0);
        passwordInput.setBackgroundResource(R.drawable.bg_input);

        //login button
        Button loginButton = new Button(this);
        loginButton.setText("Log in");
        loginButton.setTextSize(17);
        loginButton.setTextColor(Color.rgb(23, 63, 50));
        loginButton.setAllCaps(false);
        loginButton.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        loginButton.setBackgroundResource(R.drawable.bg_orange_button);
        loginButton.setBackgroundTintList(null);

        LinearLayout.LayoutParams buttonParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(58));
        buttonParams.setMargins(0, dp(12), 0, 0);

        //status message
        statusText = new TextView(this);
        statusText.setText("");
        statusText.setTextSize(14);
        statusText.setTextColor(Color.rgb(160, 45, 45));
        statusText.setGravity(Gravity.CENTER);
        statusText.setPadding(0, dp(12), 0, 0);

        //signup link
        TextView signupLink = new TextView(this);
        signupLink.setText("New here? Create an account");
        signupLink.setTextSize(15);
        signupLink.setTextColor(Color.rgb(23, 98, 77));
        signupLink.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        signupLink.setGravity(Gravity.CENTER);
        signupLink.setPadding(0, dp(22), 0, dp(12));
        signupLink.setClickable(true);

        //add views to cream card
        cardLayout.addView(welcome);
        cardLayout.addView(welcomeSubtitle);
        cardLayout.addView(usernameInput, inputParams);

        LinearLayout.LayoutParams passwordParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(56));
        passwordParams.setMargins(0, 0, 0, dp(15));

        cardLayout.addView(passwordInput, passwordParams);
        cardLayout.addView(loginButton, buttonParams);
        cardLayout.addView(statusText);
        cardLayout.addView(signupLink);

        scrollView.addView(cardLayout);

        mainLayout.addView(scrollView, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1));

        setContentView(mainLayout);

        //login button
        loginButton.setOnClickListener(v -> {
            String username = usernameInput.getText().toString().trim();
            String password = passwordInput.getText().toString();

            if (username.isEmpty() || password.isEmpty()) {
                statusText.setText("Please enter your username and password.");
            } else {
                loginUser(username, password);
            }
        });

        //open signup page
        signupLink.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, SignUpActivity.class);
            startActivity(intent);
        });
    }

    private void checkUserRole(String token) {

        String url = "http://coms-3090-044.class.las.iastate.edu:8080/account/my-role";

        StringRequest request = new StringRequest(
                Request.Method.GET,
                url,
                response -> {
                    try {
                        JSONObject json = new JSONObject(response);

                        // Temporary: inspect the backend's actual response
                        Log.d("USER ROLE", response);

                        Object data = json.get("data");

                        String role;

                        if (data instanceof String) {
                            role = (String) data;
                        } else if (data instanceof JSONObject) {
                            role = ((JSONObject) data).optString("role", "");
                        } else {
                            role = "";
                        }

                        Intent intent;

                        if (role.equalsIgnoreCase("ADMIN") || role.equalsIgnoreCase("ROLE_ADMIN")) {
                            intent = new Intent(LoginActivity.this, AdminActivity.class);
                        } else {
                            intent = new Intent(LoginActivity.this, HomeActivity.class);
                        }

                        startActivity(intent);
                        finish();

                    } catch (JSONException e) {
                        Log.e("USER ROLE", "Could not read role", e);
                    }
                },

                error -> {
                    Log.e("USER ROLE", "Could not retrieve role: " + error);

                    // Don't grant admin access if role lookup fails
                    // Show an error instead of guessing the user's role
                    Toast.makeText(this, "Could not verify account role.", Toast.LENGTH_LONG).show();
                }
        ) {
            @Override
            public Map<String, String> getHeaders() {
                Map<String, String> headers = new HashMap<>();
                headers.put("Authorization", "Bearer " + token);
                return headers;
            }
        };

        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(request);
    }

    private void getAccountId(String token) {

        String url = "http://coms-3090-044.class.las.iastate.edu:8080/account";

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET,
                url,
                null,

                response -> {
                    JSONObject data = response.optJSONObject("data");

                    if (data != null) {
                        Log.d("ACCOUNT DATA", "Fields: " + data.names());

                        if (data.has("id")) {
                            long userId = data.optLong("id", -1);

                            getSharedPreferences("TripMate", MODE_PRIVATE)
                                    .edit()
                                    .putLong("userId", userId)
                                    .apply();

                            Log.d("ACCOUNT DATA", "Saved user ID: " + userId);
                        }
                    } else {
                        Log.d("ACCOUNT DATA", "Response: " + response);
                    }
                },

                error -> Log.e("ACCOUNT DATA", "Failed to get account", error)
        ) {
            @Override
            public Map<String, String> getHeaders() {
                Map<String, String> headers = new HashMap<>();
                headers.put("Authorization", "Bearer " + token);
                return headers;
            }
        };

        VolleySingleton.getInstance(getApplicationContext())
                .addToRequestQueue(request);
    }


    //send login request to backend
    private void loginUser(String username, String password) {

        JSONObject loginData = new JSONObject();

        try {
            loginData.put("username", username);
            loginData.put("password", password);
        } catch (JSONException e) {
            statusText.setText("Error creating login request.");
            return;
        }

        JsonObjectRequest loginRequest = new JsonObjectRequest(
                Request.Method.POST,
                LOGIN_URL,
                loginData,

                //successful login - added jwt stuff here
                response -> {
                    try {
                        String message = response.getString("message");
                        Log.d("LOGIN", "Login response received");
                        Log.d("LOGIN", "Response contains data: " + response.has("data"));
                        statusText.setText(message);

                        //save JWT token for authenticated requests
                        JSONObject data = response.getJSONObject("data");
                        String token = data.getString("token");
                        Log.d("LOGIN DATA", "Response fields: " + data.names());
                        Log.d("LOGIN DATA", "Has id: " + data.has("id"));
                        Log.d("LOGIN DATA", "Has accountId: " + data.has("accountId"));
                        Log.d("LOGIN DATA", "Has userId: " + data.has("userId"));
                        getSharedPreferences("TripMate", MODE_PRIVATE)
                                .edit()
                                .putString("jwt", token)
                                .putString("username", username)
                                .apply();

                        //MainActivity.global_username = username;
                        Log.d("LOGIN", "Logged in username: " + username);
                        getAccountId(token);

                        Intent notificationIntent = new Intent(this, NotificationService.class);
                        startService(notificationIntent);
                        new Handler(Looper.getMainLooper()).postDelayed(() -> { //temp solution

                            checkUserRole(token);

                            finish();
                        }, 150); //temp ends

                    } catch (JSONException e) {
                        statusText.setText("Could not read server response.");
                    }
                },

                //login error
                error -> {
                    if (error.networkResponse != null && error.networkResponse.statusCode == 401) {
                        statusText.setText("Invalid username or password.");
                    } else if (error.networkResponse != null) {
                        statusText.setText("Server error: " + error.networkResponse.statusCode);
                    } else {
                        statusText.setText("Could not connect to server: " + error.getClass().getSimpleName());
                    }
                }
        );

        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(loginRequest);
    }
}
