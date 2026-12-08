package com.example.androidexample;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.*;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.*;
import static org.hamcrest.Matchers.allOf;
import static org.junit.Assert.assertTrue;

import android.content.Intent;

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.espresso.action.ViewActions;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.androidexample.trips.CreateTripActivity;
import com.example.androidexample.trips.EditTripActivity;
import com.example.androidexample.trips.GroupDetailsActivity;

import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class BrooklynSystemTest {

    // Change these to a group and trip that you own.
    private final long TEST_GROUP_ID = 10;
    private final long TEST_TRIP_ID = 5;

    // CREATE - make sure the app checks for a trip name
    @Test
    public void testCreateTrip() throws InterruptedException{

        Intent intent = new Intent(ApplicationProvider.getApplicationContext(), CreateTripActivity.class);
        intent.putExtra("groupId", TEST_GROUP_ID);

        try (ActivityScenario<CreateTripActivity> scenario = ActivityScenario.launch(intent)) {

            // Wait for the group settings request
            onView(withText("Create Trip")).check(matches(isDisplayed()));

            // Wait for the group settings to load
            Thread.sleep(3000);

            // Try creating a trip without a name
            onView(withText("CREATE TRIP")).perform(click());

            //Jess added
            for (int i = 0; i < 10; i++) {
                onView(isRoot()).perform(swipeUp());
            }

            // The app should tell us a name is needed
            onView(withText("Enter a trip name.")).check(matches(isDisplayed()));
        }
    }

    // READ - check that the edit screen loads the correct trip details
    @Test
    public void testReadTrip() {

        Intent intent = new Intent(ApplicationProvider.getApplicationContext(), EditTripActivity.class);

        intent.putExtra("tripId", TEST_TRIP_ID);
        intent.putExtra("tripName", "Test Vacation");
        intent.putExtra("location", "Chicago");
        intent.putExtra("maxPeople", "5");
        intent.putExtra("description", "Weekend trip");
        intent.putExtra("isPrivate", "false");
        intent.putExtra("dates", "11/20/2026 - 11/22/2026");
        intent.putExtra("activities", "Shopping, Sightseeing");

        try (ActivityScenario<EditTripActivity> scenario = ActivityScenario.launch(intent)) {

            // Check that the saved information shows up
            onView(withText("Test Vacation")).check(matches(isDisplayed()));

            onView(withText("Chicago")).check(matches(isDisplayed()));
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

    // DELETE - check that the delete button is available
    @Test
    public void testDeleteTrip() {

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

            // Check that the trip can be deleted from this screen
            onView(withText("DELETE TRIP")).perform(scrollTo()).check(matches(isDisplayed()));
        }
    }

    // LIST - check that the group trips section loads
    @Test
    public void testListTrips() {

        Intent intent = new Intent(
                ApplicationProvider.getApplicationContext(),
                GroupDetailsActivity.class
        );

        intent.putExtra("groupId", TEST_GROUP_ID);
        intent.putExtra("groupName", "Test Group");
        intent.putExtra("ownerId", 1L);

        try (ActivityScenario<GroupDetailsActivity> scenario = ActivityScenario.launch(intent)) {

            // Check that the group trips section is shown
            onView(withText("Group Trips")).check(matches(isDisplayed()));
        }
    }
}
