package com.example.androidexample;

import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.content.Intent;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;

import androidx.appcompat.app.AppCompatActivity;

public class DeleteProfileActivity extends AppCompatActivity {

    private Button deleteButton;
    private Button cancelButton;
    private TextView statusText;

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
        title.setText("Delete Account");
        title.setTextSize(32);
        title.setTextColor(Color.rgb(55, 90, 60));
        title.setGravity(Gravity.CENTER);

        //create warning
        TextView warningText = new TextView(this);
        warningText.setText("Are you sure you want to delete your account?");
        warningText.setTextSize(18);
        warningText.setTextColor(Color.rgb(105, 75, 50));
        warningText.setGravity(Gravity.CENTER);
        warningText.setPadding(0, 30, 0, 40);

        //create delete button
        deleteButton = new Button(this);
        deleteButton.setText("DELETE ACCOUNT");
        deleteButton.setTextSize(18);

        //create cancel button
        cancelButton = new Button(this);
        cancelButton.setText("CANCEL");
        cancelButton.setTextSize(18);

        //create status text
        statusText = new TextView(this);
        statusText.setText("");
        statusText.setTextSize(16);
        statusText.setGravity(Gravity.CENTER);
        statusText.setPadding(0, 30, 0, 0);

        //add everything to layout
        mainLayout.addView(title);
        mainLayout.addView(warningText);
        mainLayout.addView(deleteButton);
        mainLayout.addView(cancelButton);
        mainLayout.addView(statusText);

        setContentView(mainLayout);

        //temporary delete action
        deleteButton.setOnClickListener(v -> {
            statusText.setText("Delete account ready for backend.");
        });

        //return to settings
        cancelButton.setOnClickListener(v -> {
            finish();
        });
    }

    private void deleteAccount(long userId) {

        String url = "http://coms-3090-044.class.las.iastate.edu:8080/account/" + userId;

        StringRequest deleteRequest = new StringRequest(Request.Method.DELETE, url,

                new Response.Listener<String>() {
                    @Override
                    public void onResponse(String response) {

                        statusText.setText("Account deleted successfully.");

                        // send user back to login
                        Intent intent = new Intent(DeleteProfileActivity.this, LoginActivity.class);

                        // clear old activities so they cannot press back
                        // and return to the deleted account
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);

                        startActivity(intent);
                    }
                },

                new Response.ErrorListener() {
                    @Override
                    public void onErrorResponse(VolleyError error) {

                        if (error.networkResponse != null) {
                            statusText.setText("Delete failed: " + error.networkResponse.statusCode);
                        } else {
                            statusText.setText("Could not connect to server.");
                        }
                    }
                }
        );

        VolleySingleton
                .getInstance(getApplicationContext())
                .addToRequestQueue(deleteRequest);
    }
}