package com.example.androidexample; //defines which package this class belongs to


import androidx.appcompat.app.AppCompatActivity; //imports AppCompatActivity so this class can be an Android screen


import android.os.Bundle; //imports Bundle so we can receive data from another activity
import android.os.Handler; //imports Handler so we can delay code
import android.view.Gravity; //imports Gravity so we can center views
import android.view.View; //imports View so we can use a button click listener
import android.widget.Button; //imports Button so the user can tap a button
import android.widget.LinearLayout; //imports LinearLayout so we can arrange views vertically
import android.widget.TextView; //imports TextView so we can display information


import java.util.Random; //imports Random so the wait time can be random


public class ReactionActivity extends AppCompatActivity { //creates the reaction test activity


    private TextView welcomeText; //stores the welcome message
    private TextView instructionText; //stores the instructions and results
    private Button reactionButton; //stores the reaction button
    private long startTime; //stores the time when the button becomes ready
    private boolean ready = false; //keeps track of whether the user should tap yet


    @Override //tells Android that we are overriding the normal onCreate method
    protected void onCreate(Bundle savedInstanceState) { //runs when the reaction activity opens (basially whole class)


        super.onCreate(savedInstanceState); //runs the normal Android startup code


        LinearLayout mainLayout = new LinearLayout(this); //creates the main layout for the screen
        mainLayout.setOrientation(LinearLayout.VERTICAL); //arranges the views from top to bottom
        mainLayout.setGravity(Gravity.CENTER); //centers the views on the screen
        mainLayout.setPadding(60, 100, 60, 60); //adds space around the edges of the screen
        mainLayout.setBackgroundColor(0xFFBDE0FE); //changes the background to light blue


        Bundle extras = getIntent().getExtras(); //gets the data sent from MainActivity


        String playerName = extras.getString("NAME"); //gets the player's name from MainActivity
        String difficulty = extras.getString("DIFFICULTY"); //gets the selected difficulty from MainActivity


        welcomeText = new TextView(this); //creates the welcome message
        welcomeText.setText("welcome " + playerName + "!"); //displays the player's name
        welcomeText.setTextSize(28); //makes the welcome message larger
        welcomeText.setTextColor(0xFFFFFFFF); //changes the welcome message to white
        welcomeText.setGravity(Gravity.CENTER); //centers the welcome message
        welcomeText.setPadding(20, 20, 20, 30); //adds space around the welcome message
        mainLayout.addView(welcomeText); //adds the welcome message to the screen


        instructionText = new TextView(this); //creates the instructions text
        instructionText.setText("difficulty: " + difficulty + "\n\nget ready..."); //shows the difficulty and tells the user to wait
        instructionText.setTextSize(20); //changes the instruction text size
        instructionText.setTextColor(0xFFFFFFFF); //changes the instruction text to white
        instructionText.setGravity(Gravity.CENTER); //centers the instruction text
        instructionText.setPadding(20, 20, 20, 40); //adds space around the instructions
        mainLayout.addView(instructionText); //adds the instructions to the screen


        reactionButton = new Button(this); //creates the reaction button
        reactionButton.setText("WAIT..."); //tells the user not to tap yet
        reactionButton.setTextSize(20); //changes the button text size
        mainLayout.addView(reactionButton); //adds the reaction button to the screen


        setContentView(mainLayout); //displays the layout on the screen




        Random random = new Random(); //obj that generates random numbers
        int delay = random.nextInt(3000) + 2000; //creates random wait 2-5 seconds (1sec=1000milisecs)
        Handler handler = new Handler(); //handler: basically says run this code later, not now. users wouldnt have even seen "wait" without it
        handler.postDelayed(new Runnable() { //starts code that will run after the random delay


            @Override //tells Android that we are overriding the normal run method
            public void run() { //runs after the random wait finishes
                reactionButton.setText("TAP NOW!"); //changes the button text when it is time to tap after delay is donw
                ready = true; //records that the user is now allowed to tap
                startTime = System.currentTimeMillis(); //records the exact time the test starts
            } //ends the delayed run method
        }, delay); //waits for the random delay before running the code


        reactionButton.setOnClickListener(new View.OnClickListener() { //runs when the reaction button is clicked


            @Override //tells Android that we are overriding the normal onClick method
            public void onClick(View v) { //runs when the user taps the reaction button
                if (ready == false) { //checks if the user tapped before the button was ready
                    instructionText.setText("too early! wait for TAP NOW!"); //tells the user that they tapped too soon
                }
                else { //runs if the user tapped at the correct time
                    long endTime = System.currentTimeMillis(); //records the time when the user tapped
                    long reactionTime = endTime - startTime; //calculates the reaction time in milliseconds
                    if (reactionTime < 300) { //checks if the reaction time was less than 300 milliseconds
                        instructionText.setText("reaction time: " + reactionTime + " ms\nexcellent!"); //shows the reaction time and excellent rating
                    }
                    else if (reactionTime < 500) { //checks if the reaction time was less than 500 milliseconds
                        instructionText.setText("reaction time: " + reactionTime + " ms\ngood!"); //shows the reaction time and good rating
                    }
                    else { //runs if the reaction time was 500 milliseconds or more
                        instructionText.setText("reaction time: " + reactionTime + " ms\nkeep practicing!"); //shows the reaction time and final rating
                    } //ends the reaction time conditions
                    ready = false; //stops the current reaction test after the result is shown
                    reactionButton.setEnabled(false); //disables the button so the user cannot change their result
                } //ends ready check
            } //ends onClick method
        }); //ends reaction button listener
    } //ends onCreate method
}
