package com.example.androidexample.guide;

import static android.graphics.Typeface.DEFAULT_BOLD;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;

import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.example.androidexample.R;
import com.example.androidexample.VolleySingleton;
import com.google.android.material.textfield.TextInputEditText;
import org.json.JSONArray;

import org.json.JSONException;
import org.json.JSONObject;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class GuideLocationForm extends AppCompatActivity {

    private String token;

    private Button cancel;

    private Button submit;

    private TextView title;

    private TextInputEditText loc_title;
    private TextInputEditText description;
    private TextInputEditText activities;
    private TextInputEditText guide_list;
    private TextInputEditText image;
    private TextInputEditText link;
    private TextInputEditText address;
    private ConstraintLayout background;
    private TextView errmsg;

    private boolean locationExists = false;

    private String stored_title;
    private String stored_activities;
    private String[] stored_guides;
    private String stored_address;
    private String stored_description;
    private byte[] stored_image;
    private String stored_link;
    // private int guideId = -1;
    private String guideURL = "http://coms-3090-044.class.las.iastate.edu:8080/guides";



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.locationform);

        //jwt stuff
        android.content.SharedPreferences prefs = getSharedPreferences("TripMate", MODE_PRIVATE);
        token = prefs.getString("jwt",null);
        //guideId = getIntent().getIntExtra("guideId", -1);

        //initialize UI
        cancel = findViewById(R.id.cancel_loc_form);
        submit = findViewById(R.id.submit_loc_form);
        title = findViewById(R.id.location_form_title);
        loc_title = findViewById(R.id.title_loc);
        description = findViewById(R.id.descript_loc);
        activities = findViewById(R.id.activities_loc);
        guide_list = findViewById(R.id.guide_list);
        image = findViewById(R.id.pic_loc);
        link = findViewById(R.id.link_loc);
        address = findViewById(R.id.loc_addy);
        errmsg = findViewById(R.id.err_msg);
        background = findViewById(R.id.loc_form_background);

        background.setBackgroundColor(Color.rgb(150, 170, 160));
        title.setGravity(Gravity.CENTER);
        title.setTextSize(25);
        title.setTypeface(DEFAULT_BOLD);
        title.setTextColor(Color.rgb(55, 95, 79));

        //update check location
        submit.setEnabled(false);
        checkLocationExists();


        //cancel button
        cancel.setOnClickListener(view -> {
            Intent intent = new Intent(this, GuideSettings.class);
            startActivity(intent);
        });

        //submit button
        submit.setOnClickListener(view -> {
            //get responses
            getInputInformation();

            //check if responded AND put or post request
            if (stored_title.isEmpty() || stored_description.isEmpty()
                    || stored_activities.isEmpty() || stored_link.isEmpty()
            || stored_address.isEmpty() || stored_guides.length == 0) {
                errmsg.setText("\n PLEASE FILL OUT FULL FORM");
                errmsg.setTextColor(Color.RED);
            } else {
                if (locationExists) {
                    makePutReq();
                } else {
                    makePostReq();
                }
//                if (guideId == -1) {
//                    makePostReq();
//                } else {
//                    makePutReq();
//                }
            }
            //Intent intent = new Intent(this, GuideLocationActivity.class);
           // startActivity(intent);
        });

    }
//    private void makePostReq() {
//        getInputInformation();
//
//        StringRequest postRequest = new StringRequest(
//                Request.Method.POST,
//                guideURL,
//                new Response.Listener<String>() {
//                    @Override
//                    public void onResponse(String response) {
//                        Log.d("Volley Response", response);
//
//                        try {
//                            JSONObject jsonObject = new JSONObject(response);
//
//                            String user_id = jsonObject.optString("username", "");
//
//                            Log.d("Username", user_id);
//
//                            Intent intent = new Intent(GuideLocationForm.this,
//                                    GuideLocationActivity.class);
//                            startActivity(intent);
//
//                        } catch (JSONException e) {
//                            Log.e("JSON Error", e.toString());
//                            errmsg.setText(e.toString());
//                        }
//                    }
//                },
//                new Response.ErrorListener() {
//                    @Override
//                    public void onErrorResponse(VolleyError error) {
//                        Log.e("Volley Error", error.toString());
//
//                        if (error.networkResponse != null) {
//                            Log.e("HTTP Status",
//                                    String.valueOf(error.networkResponse.statusCode));
//
//                            String responseBody = new String(
//                                    error.networkResponse.data,
//                                    StandardCharsets.UTF_8
//                            );
//
//                            Log.e("Server Error Message", responseBody);
//                        }
//                    }
//                }
//        ) {
//            @Override
//            public byte[] getBody() {
//                JSONObject jsonObject = new JSONObject();
//
//                try {
//                    jsonObject.put("title", stored_title);
//
//                    JSONArray pictureArray = new JSONArray();
//
//                    for (int i = 0; i < stored_image.length; i++) {
//                        pictureArray.put(stored_image[i] & 0xFF);
//                    }
//
//                    jsonObject.put("pictures", pictureArray);
//                    jsonObject.put("description", stored_description);
//                    JSONArray guidesArray = new JSONArray();
//
//                    for (int i = 0; i < stored_guides.length; i++) {
//                        guidesArray.put(stored_guides[i].trim());
//                    }
//
//                    jsonObject.put("guideUsers", guidesArray);
//                    jsonObject.put("activities", stored_activities);
//                    jsonObject.put("location", stored_address);
//                    jsonObject.put("link", stored_link);
//
//                } catch (JSONException e) {
//                    Log.e("JSON Error", e.toString());
//                    errmsg.setText(e.toString());
//                }
//
//                Log.d("JSON SENT", jsonObject.toString());
//
//                return jsonObject.toString().getBytes(StandardCharsets.UTF_8);
//            }
//
//            @Override
//            public String getBodyContentType() {
//                return "application/json; charset=UTF-8";
//            }
//
//            @Override
//            public Map<String, String> getHeaders() {
//                return getAuthHeaders();
//            }
//        };
//
//        VolleySingleton.getInstance(getApplicationContext())
//                .addToRequestQueue(postRequest);
//    }

    private void makePostReq() {
        getInputInformation();

        StringRequest postRequest = new StringRequest(
                Request.Method.POST,
                guideURL,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Log.d("Volley Response", response);

                        try {
                            JSONObject jsonObject = new JSONObject(response);

                            String user_id = jsonObject.optString("username", "");

                            Log.d("Username", user_id);

                            Intent intent = new Intent(GuideLocationForm.this,
                                    GuideLocationActivity.class);
                            startActivity(intent);

                        } catch (JSONException e) {
                            Log.e("JSON Error", e.toString());
                            errmsg.setText(e.toString());
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Log.e("Volley Error", error.toString());

                        if (error.networkResponse != null) {
                            Log.e("HTTP Status",
                                    String.valueOf(error.networkResponse.statusCode));

                            String responseBody = new String(
                                    error.networkResponse.data,
                                    StandardCharsets.UTF_8
                            );

                            Log.e("Server Error Message", responseBody);
                        }
                    }
                }
        ) {
            @Override
            public byte[] getBody() {
                JSONObject jsonObject = new JSONObject();

                try {
                    jsonObject.put("title", stored_title);

                    // Convert image into Base64
                    String encodedImage = android.util.Base64.encodeToString(
                            stored_image,
                            android.util.Base64.NO_WRAP
                    );

                    // Put image string into an array
                    JSONArray pictureArray = new JSONArray();
                    pictureArray.put(encodedImage);

                    jsonObject.put("pictures", pictureArray);

                    jsonObject.put("description", stored_description);

                    // Convert guide usernames into JSON array
                    JSONArray guidesArray = new JSONArray();

                    for (int i = 0; i < stored_guides.length; i++) {
                        guidesArray.put(stored_guides[i].trim());
                    }

                    jsonObject.put("guideUsers", guidesArray);

                    jsonObject.put("activities", stored_activities);
                    jsonObject.put("location", stored_address);
                    jsonObject.put("link", stored_link);

                } catch (JSONException e) {
                    Log.e("JSON Error", e.toString());
                    errmsg.setText(e.toString());
                }

                Log.d("JSON SENT", jsonObject.toString());

                return jsonObject.toString().getBytes(StandardCharsets.UTF_8);
            }

            @Override
            public String getBodyContentType() {
                return "application/json; charset=UTF-8";
            }

            @Override
            public Map<String, String> getHeaders() {
                return getAuthHeaders();
            }
        };

        VolleySingleton.getInstance(getApplicationContext())
                .addToRequestQueue(postRequest);
    }

//    private void makePutReq() {
//        String url = guideURL + "/" + guideId;
//
//        StringRequest putRequest = new StringRequest(
//                Request.Method.PUT,
//                url,
//                new Response.Listener<String>() {
//                    @Override
//                    public void onResponse(String response) {
//                        Log.d("Volley Response", response);
//
//                        try {
//                            JSONObject jsonObject = new JSONObject(response);
//
//                            String user_id = jsonObject.optString("username", "");
//
//                            Log.d("Username", user_id);
//
//                            Intent intent = new Intent(GuideLocationForm.this,
//                                    GuideLocationActivity.class);
//                            startActivity(intent);
//
//                        } catch (JSONException e) {
//                            Log.e("JSON Error", e.toString());
//                            errmsg.setText(e.toString());
//                        }
//                    }
//                },
//                new Response.ErrorListener() {
//                    @Override
//                    public void onErrorResponse(VolleyError error) {
//                        Log.e("Volley Error", error.toString());
//
//                        if (error.networkResponse != null) {
//                            Log.e("HTTP Status",
//                                    String.valueOf(error.networkResponse.statusCode));
//
//                            String responseBody = new String(
//                                    error.networkResponse.data,
//                                    StandardCharsets.UTF_8
//                            );
//
//                            Log.e("Server Error Message", responseBody);
//                        }
//                    }
//                }
//        ) {
//            @Override
//            public byte[] getBody() {
//                JSONObject jsonObject = new JSONObject();
//
//                try {
//                    jsonObject.put("title", stored_title);
//
//                    JSONArray pictureArray = new JSONArray();
//
//                    for (int i = 0; i < stored_image.length; i++) {
//                        pictureArray.put(stored_image[i] & 0xFF);
//                    }
//
//                    jsonObject.put("pictures", pictureArray);
//                    jsonObject.put("description", stored_description);
//                    JSONArray guidesArray = new JSONArray();
//
//                    for (int i = 0; i < stored_guides.length; i++) {
//                        guidesArray.put(stored_guides[i].trim());
//                    }
//
//                    jsonObject.put("guideUsers", guidesArray);
//                    jsonObject.put("activities", stored_activities);
//                    jsonObject.put("location", stored_address);
//                    jsonObject.put("link", stored_link);
//
//                } catch (JSONException e) {
//                    Log.e("JSON Error", e.toString());
//                }
//
//                Log.d("JSON SENT", jsonObject.toString());
//
//                return jsonObject.toString().getBytes(StandardCharsets.UTF_8);
//            }
//
//            @Override
//            public String getBodyContentType() {
//                return "application/json; charset=UTF-8";
//            }
//
//            @Override
//            public Map<String, String> getHeaders() {
//                return getAuthHeaders();
//            }
//        };
//
//        VolleySingleton.getInstance(getApplicationContext())
//                .addToRequestQueue(putRequest);
//    }
//

    private void makePutReq() {
        getInputInformation();

        String url = guideURL + "/me";

        StringRequest putRequest = new StringRequest(
                Request.Method.PUT,
                url,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Log.d("Volley Response", response);

                        try {
                            JSONObject jsonObject = new JSONObject(response);

                            String user_id = jsonObject.optString("username", "");

                            Log.d("Username", user_id);

                            Intent intent = new Intent(GuideLocationForm.this,
                                    GuideLocationActivity.class);
                            startActivity(intent);

                        } catch (JSONException e) {
                            Log.e("JSON Error", e.toString());
                            errmsg.setText(e.toString());
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Log.e("Volley Error", error.toString());

                        if (error.networkResponse != null) {
                            Log.e("HTTP Status",
                                    String.valueOf(error.networkResponse.statusCode));

                            String responseBody = new String(
                                    error.networkResponse.data,
                                    StandardCharsets.UTF_8
                            );

                            Log.e("Server Error Message", responseBody);
                        }
                    }
                }
        ) {
            @Override
            public byte[] getBody() {
                JSONObject jsonObject = new JSONObject();

                try {
                    jsonObject.put("title", stored_title);

                    // Convert image into Base64
                    String encodedImage = android.util.Base64.encodeToString(
                            stored_image,
                            android.util.Base64.NO_WRAP
                    );

                    // Put image string into an array
                    JSONArray pictureArray = new JSONArray();
                    pictureArray.put(encodedImage);

                    jsonObject.put("pictures", pictureArray);

                    jsonObject.put("description", stored_description);

                    // Convert guide usernames into JSON array
                    JSONArray guidesArray = new JSONArray();

                    for (int i = 0; i < stored_guides.length; i++) {
                        guidesArray.put(stored_guides[i].trim());
                    }

                    jsonObject.put("guideUsers", guidesArray);

                    jsonObject.put("activities", stored_activities);
                    jsonObject.put("location", stored_address);
                    jsonObject.put("link", stored_link);

                } catch (JSONException e) {
                    Log.e("JSON Error", e.toString());
                }

                Log.d("JSON SENT", jsonObject.toString());

                return jsonObject.toString().getBytes(StandardCharsets.UTF_8);
            }

            @Override
            public String getBodyContentType() {
                return "application/json; charset=UTF-8";
            }

            @Override
            public Map<String, String> getHeaders() {
                return getAuthHeaders();
            }
        };

        VolleySingleton.getInstance(getApplicationContext())
                .addToRequestQueue(putRequest);
    }
    // Adds the JWT to authenticated REST requests.
    private Map<String, String> getAuthHeaders() {
        Map<String, String> headers = new HashMap<>();
        headers.put("Authorization", "Bearer " + token);
        return headers;
    }

    private void getInputInformation() {
        stored_title = Objects.requireNonNull(loc_title.getText()).toString();
        stored_description = Objects.requireNonNull(description.getText()).toString();
        stored_address = Objects.requireNonNull(address.getText()).toString();
        stored_link = Objects.requireNonNull(link.getText()).toString();
        stored_activities = Objects.requireNonNull(activities.getText()).toString();

        stored_guides = guide_list.getText().toString().split(",");

        String imageText = image.getText().toString();

        String[] values = imageText.split(",");
        stored_image = new byte[values.length];

        for (int i = 0; i < values.length; i++) {
            stored_image[i] = (byte) Integer.parseInt(values[i].trim());
        }
    }

    private void checkLocationExists() {
        String URL = guideURL + "/me";

        StringRequest getRequest = new StringRequest(
                Request.Method.GET,
                URL,
                response -> {
                    locationExists = true;
                    submit.setEnabled(true);
                    Log.d("Location", "Location exists: " + response);
                },
                error -> {
                    if (error.networkResponse != null
                            && error.networkResponse.statusCode == 404) {

                        locationExists = false;
                        submit.setEnabled(true);

                    } else {
                        errmsg.setText("Could not check existing guide.");
                        Log.e("Profile", "GET Error: " + error.toString());
                    }
                }
        ) {
            @Override
            public Map<String, String> getHeaders() {
                return getAuthHeaders();
            }
        };

        VolleySingleton.getInstance(getApplicationContext())
                .addToRequestQueue(getRequest);
    }

}


