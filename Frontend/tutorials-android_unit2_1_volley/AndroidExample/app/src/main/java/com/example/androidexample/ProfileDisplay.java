package com.example.androidexample;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class ProfileDisplay extends AppCompatActivity {

    private Button home_button;

    private TextView display_email;

    private TextView display_username;

    private String URL = "http://coms-3090-044.class.las.iastate.edu:8080/account/";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.display_profile);

        home_button = findViewById(R.id.profile_home_button);
        display_username = findViewById(R.id.profile_user);
        display_email = findViewById(R.id.profile_email);

        makeGetReq();

        //go back to home page
        home_button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(ProfileDisplay.this, SettingsActivity.class));
            }
        });
    }

    private void makeGetReq() {
        String req_URL = URL + MainActivity.global_username;
        StringRequest getRequest = new StringRequest(
                Request.Method.GET,
                req_URL,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {

                        Log.d("GET Response", response);

                        try {
                            JSONObject jsonObject = new JSONObject(response);

                            JSONObject data = jsonObject.getJSONObject("data");

                            String username = data.getString("username");
                            String email = data.getString("email");

                            //display username and email
                            display_username.setText(username);
                            display_email.setText(email);


                        } catch (JSONException e) {
                            Log.e("JSON Error", e.toString());
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Log.e("GET Error", error.toString());
                    }
                }
        );

        VolleySingleton.getInstance(getApplicationContext())
                .addToRequestQueue(getRequest);
    }

}
