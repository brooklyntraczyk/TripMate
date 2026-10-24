package com.example.androidexample.settings;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;

import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.example.androidexample.R;
import com.example.androidexample.VolleySingleton;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;


public class AllUserPrefs extends AppCompatActivity {

    private Button back_button;

    private String prefsURL = " http://coms-3090-044.class.las.iastate.edu:8080/preferences";

    private TextView text;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.all_user_prefs);

        back_button = findViewById(R.id.all_pref_back);
        text = findViewById(R.id.all_user_prefs);

        ConstraintLayout background = findViewById(R.id.all_prefs_background);
        background.setBackgroundColor(Color.rgb(200, 200, 200));

        makeGetReq();

        //go back to the settings page
        back_button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(AllUserPrefs.this, SettingsActivity.class));
            }
        });
    }
    private void makeGetReq() {
        String req_URL = prefsURL;

        StringRequest getRequest = new StringRequest(
                Request.Method.GET,
                req_URL,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {

                        Log.d("GET Response", response);

                        try {
                            JSONObject jsonObject = new JSONObject(response);

                            JSONArray data = jsonObject.getJSONArray("data");

                            // Display everything inside data
                            text.setText(data.toString(2));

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
