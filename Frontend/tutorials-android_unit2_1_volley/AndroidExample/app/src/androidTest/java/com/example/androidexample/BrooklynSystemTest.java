package com.example.androidexample;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.*;
import static androidx.test.espresso.assertion.ViewAssertions.*;
import static androidx.test.espresso.matcher.ViewMatchers.*;

import android.content.Context;
import android.content.Intent;

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.espresso.action.ViewActions;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.espresso.contrib.PickerActions;
import com.example.androidexample.trips.CreateTripActivity;
import com.example.androidexample.trips.EditTripActivity;
import com.example.androidexample.trips.GroupDetailsActivity;
import android.content.SharedPreferences;
import android.os.SystemClock;
import com.example.androidexample.auth.LoginActivity;
import android.content.SharedPreferences;
import android.os.SystemClock;
import androidx.test.platform.app.InstrumentationRegistry;
import com.example.androidexample.auth.LoginActivity;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import static org.junit.Assert.assertTrue;

import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class BrooklynSystemTest {

    private final long TEST_GROUP_ID = 10; // example group and trip we have in database
    private final long TEST_TRIP_ID = 5;

    // CREATE - make sure the app checks for a trip name
    @Test
    public void testCreateTrip() throws InterruptedException{ //Checks required fields when creating a trip.

        //jwt stuff
        // Get the app's SharedPreferences
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        SharedPreferences prefs = context.getSharedPreferences("TripMate", Context.MODE_PRIVATE);

        // Remove any previously saved login token
        prefs.edit().remove("jwt").commit();
        ActivityScenario<LoginActivity> loginScenario = ActivityScenario.launch(LoginActivity.class);

        // Enter username
        onView(withHint("Username")).perform(typeText("stud6"), closeSoftKeyboard());

        // Enter password
        onView(withHint("Password")).perform(typeText("123456!"), closeSoftKeyboard());

        // Click login
        onView(withText("Log in")).perform(click());

        // Wait for LoginActivity to save the JWT
        long loginStartTime = System.currentTimeMillis();
        String token = "";
        while (System.currentTimeMillis() - loginStartTime < 15000) {
            token = prefs.getString("jwt", "");
            if (!token.isEmpty()) {
                break;
            }
            SystemClock.sleep(250);
        }

        // Verify login succeeded
        assertFalse("Login failed. No JWT token was saved.", token.isEmpty());

        loginScenario.close();

        Intent intent = new Intent(ApplicationProvider.getApplicationContext(), CreateTripActivity.class);
        intent.putExtra("groupId", TEST_GROUP_ID);

        try (ActivityScenario<CreateTripActivity> scenario = ActivityScenario.launch(intent)) {
            // Wait to make sure that group settings loads
            Thread.sleep(8000);

            // Try creating a trip without a name
            onView(withText("CREATE TRIP")).perform(scrollTo(), click());
            onView(withText("Enter a trip name.")).perform(scrollTo()).check(matches(isDisplayed()));

            // Enter a trip name
            onView(withHint("Trip Name")).perform(scrollTo(), replaceText("Test Vacation"), closeSoftKeyboard());

            // Try creating a trip without a location
            onView(withText("CREATE TRIP")).perform(scrollTo(), click());
            onView(withText("Enter a location.")).perform(scrollTo()).check(matches(isDisplayed()));

            // Enter a location
            onView(withHint("Location")).perform(scrollTo(), replaceText("Chicago"), closeSoftKeyboard());

            // Try creating a trip without a start date
            onView(withText("CREATE TRIP")).perform(scrollTo(), click());
            onView(withText("Select a start date.")).perform(scrollTo()).check(matches(isDisplayed()));

            // Select a start date
            onView(withHint("Start Date")).perform(scrollTo(), click());
            onView(isAssignableFrom(android.widget.DatePicker.class)).perform(PickerActions.setDate(2027, 1, 20));
            onView(withId(android.R.id.button1)).perform(click());

            // Try creating a trip without an end date
            onView(withText("CREATE TRIP")).perform(scrollTo(), click());
            onView(withText("Select an end date.")).perform(scrollTo()).check(matches(isDisplayed()));


        }
    }

    // READ - check that the edit screen loads the correct trip details
    @Test
    public void testReadTrip() {
        //open edit trip
        Intent intent = new Intent(ApplicationProvider.getApplicationContext(), EditTripActivity.class);

        intent.putExtra("tripId", TEST_TRIP_ID); //put all of this into fields
        intent.putExtra("tripName", "Test Vacation");
        intent.putExtra("location", "Chicago");
        intent.putExtra("maxPeople", "5");
        intent.putExtra("description", "Weekend trip");
        intent.putExtra("isPrivate", "false");
        intent.putExtra("dates", "11/20/2026 - 11/22/2026");
        intent.putExtra("activities", "Shopping, Sightseeing");

        try (ActivityScenario<EditTripActivity> scenario = ActivityScenario.launch(intent)) { //attempts to put all the data in
            // Check the trip name and location
            onView(withHint("Trip Name")).check(matches(withText("Test Vacation")));
            onView(withHint("Location")).check(matches(withText("Chicago")));

            // Check that the dates were separated correctly
            onView(withHint("Start Date")).check(matches(withText("11/20/2026")));
            onView(withHint("End Date")).check(matches(withText("11/22/2026")));

            // Check the maximum number of people
            onView(withHint("Max People")).check(matches(withText("5")));

            // Check the description
            onView(withHint("Description")).check(matches(withText("Weekend trip")));

            // Check the activities
            onView(withHint("Activities separated by commas")).check(matches(withText("Shopping, Sightseeing")));

            // Check that the trip is not private
            onView(withText("Private Trip")).check(matches(isNotChecked()));
        }
    }

    // UPDATE - make sure the app checks required fields before saving
    @Test
    public void testUpdateTrip() {

        Intent intent = new Intent(ApplicationProvider.getApplicationContext(), EditTripActivity.class);

        intent.putExtra("tripId", TEST_TRIP_ID);
        intent.putExtra("tripName", "Test Vacation");
        intent.putExtra("location", "Chicago");
        intent.putExtra("maxPeople", "5");
        intent.putExtra("description", "Weekend trip");
        intent.putExtra("isPrivate", "false");
        intent.putExtra("dates", "11/20/2026 - 11/22/2026");
        intent.putExtra("activities", "Shopping");

        try (ActivityScenario<EditTripActivity> scenario = ActivityScenario.launch(intent)) {
            // Remove the trip name
            onView(withHint("Trip Name")).perform(replaceText(""), closeSoftKeyboard());
            // Try saving without a name
            onView(withText("SAVE CHANGES")).perform(scrollTo(), click());
            // Make sure the app catches the missing information
            onView(withText("Please fill out all required fields.")).check(matches(isDisplayed()));
        }
    }

    // DELETE - verify group deletion confirmation and cancellation
    @Test
    public void testDeleteTrip() throws InterruptedException {
        Context context = ApplicationProvider.getApplicationContext();

        long currentUserId = context
                .getSharedPreferences("TripMate", Context.MODE_PRIVATE)
                .getLong("userId", -1);

        org.junit.Assert.assertTrue(
                "User must be logged in", currentUserId != -1);

        Intent intent = new Intent(context, GroupDetailsActivity.class);

        intent.putExtra("groupId", TEST_GROUP_ID);
        intent.putExtra("groupName", "Test Group");
        intent.putExtra("ownerId", currentUserId);

        try (ActivityScenario<GroupDetailsActivity> scenario =
                     ActivityScenario.launch(intent)) {

            // Wait for group information to load
            Thread.sleep(5000);

            // Scroll down to the delete button
            onView(withText("DELETE GROUP")).perform(scrollTo());

            Thread.sleep(1000);

            // Attempt to delete the group
            onView(withText("DELETE GROUP"))
                    .perform(scrollTo(), click());

            // Check that a confirmation message appears
            onView(withText("Are you sure you want to delete this group?"))
                    .check(matches(isDisplayed()));

            // Cancel the deletion
            onView(withId(android.R.id.button2)).perform(click());

            Thread.sleep(1000);

            // Make sure the confirmation dialog is gone
            onView(withText("Are you sure you want to delete this group?"))
                    .check(doesNotExist());

            // Make sure we are still on the group page
            onView(withText("Test Group"))
                    .perform(scrollTo())
                    .check(matches(isDisplayed()));
        }
    }

    // extra - LIST - check that the group trips section loads
    @Test
    public void testListTrips() {

        Intent intent = new Intent(ApplicationProvider.getApplicationContext(), GroupDetailsActivity.class);

        intent.putExtra("groupId", TEST_GROUP_ID);
        intent.putExtra("groupName", "Test Group");
        intent.putExtra("ownerId", 1L);

        try (ActivityScenario<GroupDetailsActivity> scenario = ActivityScenario.launch(intent)) {
            // Check that the group trips section is shown
            onView(withText("Group Trips")).check(matches(isDisplayed()));
        }
    }

    //-----------------------------------------------------------------------
}
