package com.example.androidexample;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.RadioGroup;
import android.widget.RadioButton;
import android.widget.Button;
import android.widget.TextView;
import com.google.android.material.textfield.TextInputLayout;

public class FirstPageActivity extends AppCompatActivity{

    private TextView name_question; //asks for name

    private TextView color_question; //asks for favorite color

    private Button back_button; //back to start

    private Button next_button; //next page, only when questions are answered

    private TextInputLayout name_input; //name from user input

    private RadioGroup color_group; //group of color radio buttons

    private RadioButton red_button; //radio button for color red

    private RadioButton green_button; //radio button for color green

    private RadioButton blue_button; //radio button for color blue

    private RadioButton yellow_button; //radio button for color yellow
}
