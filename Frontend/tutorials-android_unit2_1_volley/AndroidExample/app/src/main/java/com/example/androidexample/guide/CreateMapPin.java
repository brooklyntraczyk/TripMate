package com.example.androidexample.guide;

import static android.graphics.Typeface.DEFAULT_BOLD;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.Gravity;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import org.json.JSONArray;

import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.example.androidexample.R;
import com.example.androidexample.VolleySingleton;
import com.google.android.material.textfield.TextInputEditText;

import org.json.JSONException;
import org.json.JSONObject;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * Creates a Map Pin on the google map based on
 * form filled out by user
 * @author Jessica Kabat
 */
public class CreateMapPin extends AppCompatActivity {

    private Button back;

    private Button create;

    private TextView title;

    private TextView category_prompt;

    private TextInputEditText loc_title;
    private TextInputEditText loc_description;
    private TextInputEditText loc_lat;
    private TextInputEditText loc_long;
    private TextInputEditText loc_image;

    private RadioGroup category;

    private RadioButton nationalPark;

    private RadioButton forestReserve;

    private RadioButton other;
    private ConstraintLayout background;

    private int category_choice;

    private Boolean pinExists = false;

    private String mapURL = "http://coms-3090-044.class.las.iastate.edu:8080/map-pin";

    private double stored_lat = -1;
    private double stored_long = -1;

    private String stored_title;
    private String stored_description;
    private byte[] stored_image;
    private String stored_category;
    private int mapid;

    private String token;

    /**
     * creates and initializes screen
     * @param savedInstanceState
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.map_pin_form);

        //jwt stuff
        android.content.SharedPreferences prefs = getSharedPreferences("TripMate", MODE_PRIVATE);
        token = prefs.getString("jwt", null);

        //set UI vars
        back = findViewById(R.id.map_form_back);
        create = findViewById(R.id.map_form_create);
        title = findViewById(R.id.map_form_title);
        category_prompt = findViewById(R.id.category_title);
        loc_title = findViewById(R.id.location_title);
        loc_description = findViewById(R.id.location_description);
        loc_lat = findViewById(R.id.location_lat);
        loc_long = findViewById(R.id.location_long);
        loc_image = findViewById(R.id.location_image);
        category = findViewById(R.id.category_group);
        nationalPark = findViewById(R.id.cat_park);
        forestReserve = findViewById(R.id.cat_reserve);
        other = findViewById(R.id.cat_other);
        background = findViewById(R.id.map_form_background);

        //set UI
        background.setBackgroundColor(Color.rgb(150, 170, 160));
        title.setGravity(Gravity.CENTER);
        title.setTextSize(25);
        title.setTypeface(DEFAULT_BOLD);
        title.setTextColor(Color.rgb(55, 95, 79));
        category_prompt.setTextSize(15);
        category_prompt.setTextColor(Color.BLACK);

        //get map id
        Getid();

//        //check is this is create or edit
//        create.setEnabled(false);
//        checkMapPinExists();

        //back button listener
        back.setOnClickListener(view -> {
            Intent intent = new Intent(this, MapActivity.class);
            startActivity(intent);
        });

        //create button listener
        create.setOnClickListener(view -> {
            getInputInformation();

            if (stored_title.isEmpty() || stored_description.isEmpty()
                    || stored_category == null
                    || stored_lat == -1 || stored_long == -1) {

                title.append("\nPLEASE FILL OUT FULL FORM");

            } else {
                if (pinExists) {
                    Log.d("MAP PIN", "Sending PUT for ID: " + mapid);
                    makePutReq();
                } else {
                    Log.d("MAP PIN", "Sending POST");
                    makePostReq();
                }
            }
        });

        }

    /**
     * creates map pin using POST request
     */
    private void makePostReq(){
        getInputInformation();
        StringRequest postRequest = new StringRequest(
                Request.Method.POST,
                mapURL,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Log.d("Volley Response", response);

                        try {
                            JSONObject jsonObject = new JSONObject(response);

                            String user_id = jsonObject.optString("username", "");

                            Log.d("Username", user_id);

                            title.append("\nMap pin saved!");


                        } catch (JSONException e) {
                            Log.e("JSON Error", e.toString());
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Log.e("Volley Error", error.toString());
                    }
                }
        ) {
            @Override
            public byte[] getBody() {
                JSONObject jsonObject = new JSONObject();

                try {
                    jsonObject.put("latitude", stored_lat);
                    jsonObject.put("longitude", stored_long);
                    jsonObject.put("title", stored_title);
                    jsonObject.put("description", stored_description);
                    jsonObject.put("category", stored_category);
//                    // Convert image into Base64
//                    String encodedImage = android.util.Base64.encodeToString(
//                            stored_image,
//                            android.util.Base64.NO_WRAP
//                    );
//
//                    // Put image string into an array
//                    JSONArray pictureArray = new JSONArray();
//                    pictureArray.put(encodedImage);

//                    jsonObject.put("locationPicture", pictureArray);

                } catch (JSONException e) {
                    Log.e("JSON Error", e.toString());
                }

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

        // Adding request to the Volley request queue
        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(postRequest);
    }

    /**
     * updates existing map pin using PUT request
     */
    private void makePutReq(){
        // Creating a new PUT request
        String url = mapURL + "/" + mapid;
        StringRequest putRequest = new StringRequest(
                Request.Method.PUT,
                url,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        Log.d("Volley Response", response);

                        try {
                            JSONObject jsonObject = new JSONObject(response);

                            String user_id = jsonObject.optString("username", ""); //jwt

                            Log.d("Username", user_id);

                            title.append("\nMap pin saved!");


                        } catch (JSONException e) {
                            Log.e("JSON Error", e.toString());
                        }
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {
                        Log.e("Volley Error", error.toString());
                    }
                }
        ) {
            @Override
            public byte[] getBody() {
                JSONObject jsonObject = new JSONObject();

                try {
                    jsonObject.put("latitude", stored_lat);
                    jsonObject.put("longitude", stored_long);
                    jsonObject.put("title", stored_title);
                    jsonObject.put("description", stored_description);
                    jsonObject.put("category", stored_category);
//                    // Convert image into Base64
//                    String encodedImage = android.util.Base64.encodeToString(
//                            stored_image,
//                            android.util.Base64.NO_WRAP
//                    );
//
//                    // Put image string into an array
//                    JSONArray pictureArray = new JSONArray();
//                    pictureArray.put(encodedImage);
//
//                    jsonObject.put("locationPicture", pictureArray);

                } catch (JSONException e) {
                    Log.e("JSON Error", e.toString());
                }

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


        // Adding request to the Volley request queue
        VolleySingleton.getInstance(getApplicationContext()).addToRequestQueue(putRequest);
    }

    /**
     * adds JWT to authenticated REST requests
     * @return headers
     */
    // Adds the JWT to authenticated REST requests.
    private Map<String, String> getAuthHeaders() {
        Map<String, String> headers = new HashMap<>();
        headers.put("Authorization", "Bearer " + token);
        return headers;
    }

    /**
     * checks if map pin exists (whether POST or PUT request is needed)
     */
    private void checkMapPinExists() {
        String URL = mapURL + "/" + mapid;
        StringRequest getRequest = new StringRequest(
                Request.Method.GET,
                URL,
                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {
                        pinExists = true;
                        create.setEnabled(true);
                        Log.d("Map Pin", "Map Pin exists: " + response);
                    }
                },
                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {

                        if (error.networkResponse != null) {

                            int status = error.networkResponse.statusCode;

                            String response = new String(
                                    error.networkResponse.data,
                                    StandardCharsets.UTF_8
                            );

                            Log.e("Map Pin", "Status: " + status);
                            Log.e("Map Pin", "Response: " + response);

                            if (status == 404) {
                                // No pin exists, so create one
                                pinExists = false;
                            } else {
                                // Something went wrong, don't allow submission yet
                                title.append("\nCould not check existing map pin.");
                                create.setEnabled(false);
                            }
                        }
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

    private void Getid() {
        String req_URL = mapURL + "/my-pins";

        // DEBUG LOGS - ADD THESE HERE
        Log.d("MAP PIN DEBUG", "GET URL: " + req_URL);
        Log.d("MAP PIN DEBUG", "JWT exists: " + (token != null && !token.isEmpty()));

        // Prevent submission until we know whether a pin exists
        create.setEnabled(false);

        StringRequest getRequest = new StringRequest(
                Request.Method.GET,
                req_URL,

                response -> {
                    Log.d("GET Response", response);

                    try {
                        JSONObject jsonObject = new JSONObject(response);
                        JSONArray mapArray = jsonObject.getJSONArray("data");

                        if (mapArray.length() > 0) {
                            // User already has a pin
                            JSONObject map = mapArray.getJSONObject(0);

                            mapid = map.getInt("id");
                            pinExists = true;

                            Log.d("MAP ID", "Existing pin ID: " + mapid);
                            Log.d("MAP PIN", "User already has a pin. Will UPDATE.");

                        } else {
                            // User does not have a pin
                            pinExists = false;

                            Log.d("MAP PIN", "No existing pin. Will CREATE.");
                        }

                        create.setEnabled(true);

                    } catch (JSONException e) {
                        Log.e("JSON Error", e.toString());
                        title.append("\nCould not retrieve map pin.");
                    }
                },

                error -> {
                    Log.e("MAP PIN DEBUG", "GET request failed: " + error.toString());

                    if (error.networkResponse != null) {
                        Log.e("MAP PIN DEBUG", "GET Status: "
                                + error.networkResponse.statusCode);

                        Log.e("MAP PIN DEBUG", "GET Response: "
                                + new String(error.networkResponse.data,
                                StandardCharsets.UTF_8));
                    }

                    title.append("\nCould not check existing map pin.");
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

    /**
     * Helper method to get all input information from the
     * completed form
     */
    private void getInputInformation(){
        stored_title = Objects.requireNonNull(loc_title.getText()).toString();
        stored_description = Objects.requireNonNull(loc_description.getText()).toString();
        stored_lat = Double.parseDouble(Objects.requireNonNull(loc_lat.getText()).toString());
        stored_long = Double.parseDouble(Objects.requireNonNull(loc_long.getText()).toString());
       // String imageText = Objects.requireNonNull(loc_image.getText().toString());
//        //get image
//        String[] values = imageText.split(",");
//        stored_image = new byte[values.length];
//
//        for (int i = 0; i < values.length; i++) {
//            stored_image[i] = (byte) Integer.parseInt(values[i].trim());
//        }
        //get radio button category choice
        category_choice = category.getCheckedRadioButtonId();
        RadioButton selected_gender =  findViewById(category_choice);
        if(category_choice != -1){
            stored_category = selected_gender.getText().toString();
        } else {
            stored_category = null;
        }
    }
}
