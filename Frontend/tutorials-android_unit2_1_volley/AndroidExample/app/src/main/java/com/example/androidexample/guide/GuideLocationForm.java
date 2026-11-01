package com.example.androidexample.guide;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.androidexample.R;
import com.google.android.material.textfield.TextInputEditText;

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

    private TextView errmsg;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.locationform);

        //jwt stuff
        android.content.SharedPreferences prefs = getSharedPreferences("TripMate", MODE_PRIVATE);
        token = prefs.getString("jwt", null);

        //initialize UI
        cancel = findViewById(R.id.cancel_loc_form);
        submit = findViewById(R.id.submit_loc_form);
        title = findViewById(R.id.location_form_title);
        loc_title = findViewById(R.id.title_loc);
        description = findViewById(R.id.descript_loc);
        activities =   findViewById(R.id.activities_loc);
        guide_list = findViewById(R.id.guide_list);
        image = findViewById(R.id.pic_loc);
        link = findViewById(R.id.link_loc);
        address = findViewById(R.id.loc_addy);
        errmsg = findViewById(R.id.err_msg);

    }
}
