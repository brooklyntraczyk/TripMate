package com.example.androidexample;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import android.graphics.Color;

import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class JsonObjReqActivity extends AppCompatActivity {

    // UI Components
    private Button btnJsonObjReq;
    private TextView msgResponse;

    // API URL to fetch JSON object data
    private static final String URL_JSON_OBJECT = "https://jsonplaceholder.typicode.com/users/3";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_json_obj_req);

        // Initializing UI components
        btnJsonObjReq = findViewById(R.id.btnJsonObj);
        msgResponse = findViewById(R.id.msgResponse);

        //style the JSON object button
        btnJsonObjReq.setText("Get User Information");
        btnJsonObjReq.setTextSize(18);
        btnJsonObjReq.setPadding(20, 20, 20, 20);

        //style the response area
        msgResponse.setText("User information will appear here!");
        msgResponse.setTextSize(17);
        msgResponse.setTextColor(Color.DKGRAY);
        msgResponse.setBackgroundColor(Color.WHITE);
        msgResponse.setPadding(30, 30, 30, 30);

        //set a click listener to trigger JSON object request
        btnJsonObjReq.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                makeJsonObjReq();
            }
        });
    }

    /**
     * Method to make a JSON object request using the Volley library
     */
    private void makeJsonObjReq() {
        JsonObjectRequest jsonObjReq = new JsonObjectRequest(
                Request.Method.GET, // HTTP method (GET request)
                URL_JSON_OBJECT, // API URL
                null, // Request body (null for GET request)
                new Response.Listener<JSONObject>() {
                    @Override
                    public void onResponse(JSONObject response) {
                        // Log response for debugging
                        Log.d("Volley Response", response.toString());

                        try {
                            //get specific information from the JSON response
                            String name = response.getString("name");
                            String email = response.getString("email");
                            String phone = response.getString("phone");

                            //display the information better than just a clump
                            msgResponse.setText("Name: " + name + "\nEmail: " + email + "\nPhone: " + phone);
                        }
                        catch (Exception e) {
                            //show message if the JSON cannot be read
                            msgResponse.setText("Could not read user information.");
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        // Log error details
                        Log.e("Volley Error", error.toString());

                        // Display an error message in UI
                        msgResponse.setText("JSON object request failed. Please try again.");
                    }
                }
        ) {
            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                // Define headers if needed
                HashMap<String, String> headers = new HashMap<>();
                // Example headers (uncomment if needed)
                // headers.put("Authorization", "Bearer YOUR_ACCESS_TOKEN");
                // headers.put("Content-Type", "application/json");
                return headers;
            }

            @Override
            protected Map<String, String> getParams() {
                // Define parameters if needed
                Map<String, String> params = new HashMap<>();
                // Example parameters (uncomment if needed)
                // params.put("param1", "value1");
                // params.put("param2", "value2");
                return params;
            }
        };

        // Adding request to the Volley request queue
        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(jsonObjReq);
    }
}
