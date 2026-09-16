package com.example.androidexample;


import androidx.appcompat.app.AppCompatActivity;


import android.annotation.SuppressLint;
import android.content.Intent; //allows to switch to new activity
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.graphics.Typeface; //added for font
import android.widget.LinearLayout; //added to assess sizes
import java.util.Random; //added for button randomizer
import android.text.InputType; //can control EditText input
import android.widget.EditText; //users can type their name
import android.view.Gravity; //views and text can be positioned
import android.view.ViewGroup; //layout parameters can be created
import android.widget.RadioButton; //for the difficulty buttons
import android.widget.RadioGroup; //holds difficulty choices




import org.w3c.dom.Text;


/*


1. To run this project, open the directory "Android Example", otherwise it may not recognize the file structure properly


2. Ensure you are using a compatible version of gradle, to do so you need to check 2 files.


   AndroidExample/Gradle Scripts/build.gradle
   Here, you will have this block of code. Ensure it is set to a compatible version,
   in this case 9.3.2 should be sufficient:
       plugins {
           id 'com.android.application' version '9.3.2' apply false
       }


   Gradle Scripts/gradle-wrapper.properties


3. This file is what actually determines the Gradle version used, 9.5.0 should be sufficient.
   "distributionUrl=https\://services.gradle.org/distributions/gradle-9.5.0-bin.zip" ---Edit the version if needed


4. You might be instructed by the plugin manager to upgrade plugins, accept it and you may execute the default selected options.


5. Press "Sync project with gradle files" located at the top right of Android Studio,
  once this is complete you will be able to run the app


  This version is compatible with both JDK 17 and 21. The Java version you want to use can be
  altered in Android Studio->Settings->Build, Execution, Deployment->Build Tools->Gradle


*/
/*
1) text input for users name
2) radiogroup
3) button click listeners respond when the user presses Start or taps the reaction button
4) vertical LinearLayout arranges the screen elements from top to bottom
5) background color, font color and sizes, spacing
6) rejects moving on without name & difficulty (also if user click too early)
7) dynamic text shows the user's name, difficulty, reaction time, and rating
8) Intent opens the ReactionActivity and passes the user's name and difficulty to it
*/


public class MainActivity extends AppCompatActivity {


    private EditText nameInput; //stores the name input box
    private RadioGroup difficultyGroup; //stores the group of difficulty choices
    private TextView statusText; //stores the text used to show messages
    private String selectedDifficulty = ""; //stores the difficulty selected by the user


    @SuppressLint("ResourceType")
    @Override //tells Android that we are overriding the onCreate method
    protected void onCreate(Bundle savedInstanceState) { //runs when the activity first opens


        super.onCreate(savedInstanceState); //runs the normal Android activity startup code


        LinearLayout mainLayout = new LinearLayout(this); //creates the main layout
        mainLayout.setOrientation(LinearLayout.VERTICAL); //stacks the views vertically (like reverse building blocks ig)
        mainLayout.setGravity(Gravity.CENTER_HORIZONTAL); //centers the views horizontally so not pushed against wall
        mainLayout.setPadding(60, 100, 60, 60); //adds spacing around the inside of the layout
        mainLayout.setBackgroundColor(0xFFBDE0FE); //changes the background to light blue ( my fav color C: )


        TextView titleText = new TextView(this); //creates a TextView for the app title (Textview: makes text)
        titleText.setText("REACTION TIME EXPERIMENT"); //sets the title text at runtime
        titleText.setTextSize(28); //changes the title text size
        titleText.setTextColor(0xFFFFFFFF); //changes the title text color to white to be aesthetic
        titleText.setTypeface(Typeface.DEFAULT, Typeface.BOLD); //makes the title bold
        titleText.setGravity(Gravity.CENTER); //centers the title text
        titleText.setPadding(20, 30, 20, 30); //adds space around the title
        mainLayout.addView(titleText); //adds the title to the main layout


        TextView descriptionText = new TextView(this); //creates a TextView for the experiment instructions
        descriptionText.setText("test how quickly you can react after a signal appears"); //sets the instructions shown to the user
        descriptionText.setTextSize(17); //changes the instruction text size
        descriptionText.setTextColor(0xFFFFFFFF); //changes the instruction text to white
        descriptionText.setGravity(Gravity.CENTER); //centers the instruction text
        descriptionText.setPadding(20, 10, 20, 40); //adds space around the instructions
        mainLayout.addView(descriptionText); //adds the instructions to the main layout


        TextView nameLabel = new TextView(this); //creates a label for the name input
        nameLabel.setText("enter your name"); //sets the text of the name label
        nameLabel.setTextSize(18); //changes the name label text size
        nameLabel.setTextColor(0xFFFFFFFF); //changes the name label text to white
        nameLabel.setPadding(10, 20, 10, 10); //adds space around the name label
        mainLayout.addView(nameLabel); //adds the name label to the main layout


        //************************************************************************
        nameInput = new EditText(this); //**creates the text box where the user enters their name**
        nameInput.setHint("ex: Pranava"); //shows hint text before the user enters their name
        nameInput.setTextSize(18); //changes the size of text entered by the user
        nameInput.setTextColor(0xFF333333); //changes the entered text to dark gray
        nameInput.setHintTextColor(0xFF777777); //changes the hint text to gray
        nameInput.setBackgroundColor(0xFFFFFFFF); //changes the input box background to white
        nameInput.setPadding(30, 20, 30, 20); //adds space inside the name input box
        mainLayout.addView(nameInput); //adds the name input box to the main layout
        //*************************************************************************




        TextView difficultyLabel = new TextView(this); //creates a label for the difficulty selection
        difficultyLabel.setText("choose a difficulty"); //sets the difficulty label text
        difficultyLabel.setTextSize(18); //changes the difficulty label text size
        difficultyLabel.setTextColor(0xFFFFFFFF); //changes the difficulty label text to white
        difficultyLabel.setPadding(10, 40, 10, 10); //adds space around the difficulty label
        mainLayout.addView(difficultyLabel); //adds the difficulty label to the main layout




        //***************************************************************************
        difficultyGroup = new RadioGroup(this); //creates a group to hold the difficulty choices.
        //RadioGroup = a collection of radio buttons linked together so a user can choose only one option from a set
        difficultyGroup.setOrientation(RadioGroup.VERTICAL); //arranges the difficulty choices vertically


        RadioButton easyButton = new RadioButton(this); //creates the easy difficulty radio button
        easyButton.setText("easy"); //sets the first difficulty option to easy
        easyButton.setTextSize(17); //changes the easy option text size
        easyButton.setTextColor(0xFFFFFFFF); //changes the easy option text to white
        easyButton.setId(1); //gives the easy button an id of 1
        difficultyGroup.addView(easyButton); //adds the easy button to the difficulty group


        RadioButton mediumButton = new RadioButton(this); //creates the medium difficulty radio button
        mediumButton.setText("medium"); //sets the second difficulty option to medium
        mediumButton.setTextSize(17); //changes the medium option text size
        mediumButton.setTextColor(0xFFFFFFFF); //changes the medium option text to white
        mediumButton.setId(2); //gives the medium button an id of 2
        difficultyGroup.addView(mediumButton); //adds the medium button to the difficulty group


        RadioButton hardButton = new RadioButton(this); //creates the hard difficulty radio button
        hardButton.setText("hard"); //sets the third difficulty option to hard
        hardButton.setTextSize(17); //changes the hard option text size
        hardButton.setTextColor(0xFFFFFFFF); //changes the hard option text to white
        hardButton.setId(3); //gives the hard button an id of 3
        difficultyGroup.addView(hardButton); //adds the hard button to the difficulty group


        mainLayout.addView(difficultyGroup); //adds the difficulty group to the main layout


        difficultyGroup.setOnCheckedChangeListener((group, checkedId) -> { //runs when the user selects a difficulty
            if (checkedId == 1) { //checks if the easy button was selected
                selectedDifficulty = "easy"; //stores easy as the selected difficulty
            } else if (checkedId == 2) { //checks if the medium button was selected
                selectedDifficulty = "medium"; //stores medium as the selected difficulty
            } else if (checkedId == 3) { //checks if the hard button was selected
                selectedDifficulty = "hard"; //stores hard as the selected difficulty
            } //ends the difficulty selection conditions
        }); //ends the difficulty selection listener


        statusText = new TextView(this); //creates a TextView for MESSAGES and ERRORS
        statusText.setText(""); //starts the status message with no text
        statusText.setTextSize(20); //changes the status message text size
        statusText.setTextColor(0xFF1D3557); //changes the status message to dark blue so it is easier to see
        statusText.setTypeface(Typeface.DEFAULT, Typeface.BOLD); //makes the status message bold
        statusText.setGravity(Gravity.CENTER); //centers the status message
        statusText.setPadding(20, 20, 20, 20); //adds space around the status message
        mainLayout.addView(statusText); //adds the status message to the main layout


        Button startButton = new Button(this); //creates the button that starts the reaction test
        startButton.setText("START REACTION TEST"); //sets the text displayed on the start button
        startButton.setTextSize(18); //changes the start button text size
        startButton.setTextColor(0xFFFFFFFF); //changes the start button text to white
        startButton.setBackgroundColor(0xFF4A90E2); //changes the start button background to dark blue
        mainLayout.addView(startButton); //adds the start button to the main layout
        //Error Messages example below
        startButton.setOnClickListener(v -> { //runs when the user clicks the start reaction test button
            String playerName = nameInput.getText().toString().trim(); //reads the name entered by the user and removes excess
            if (playerName.isEmpty()) { //checks if the user did not enter a name
                statusText.setText("please enter your name"); //shows an error message when the name is empty
            } else if (selectedDifficulty.isEmpty()) { //checks if the user did not choose a difficulty
                statusText.setText("please choose a difficulty"); //shows an error message when no difficulty is selected
            }  else { //runs if the user entered a name and selected a difficulty
                Intent intent = new Intent(MainActivity.this, ReactionActivity.class); //creates an intent to open the reaction activity
                intent.putExtra("NAME", playerName); //sends the player's name to the next activity
                intent.putExtra("DIFFICULTY", selectedDifficulty); //sends the selected difficulty to the next activity
                startActivity(intent); //opens the reaction activity
            } //ends the input validation
        }); //ends the start button click listener
        setContentView(mainLayout); //displays the Java-created layout on the screen


    }


}
