package com.example.androidexample;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.*;
import static androidx.test.espresso.assertion.ViewAssertions.*;
import static androidx.test.espresso.matcher.ViewMatchers.*;
import static org.hamcrest.Matchers.allOf;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.not;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.SystemClock;
import android.widget.DatePicker;
import android.widget.TimePicker;

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.espresso.NoMatchingViewException;
import androidx.test.espresso.contrib.PickerActions;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.lifecycle.Lifecycle;

import com.example.androidexample.auth.LoginActivity;
import com.example.androidexample.trips.TripItineraryActivity;

import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class ItinerarySystemTest {

    private final long TEST_GROUP_ID = 10;
    private final long TEST_TRIP_ID = 5;

    // Test creating, reading, updating and deleting an activity
//    @Test
//    public void testItineraryCRUD() throws InterruptedException {
//
//        // JWT stuff
//        Context context = ApplicationProvider.getApplicationContext();
//
//        SharedPreferences prefs =
//                context.getSharedPreferences("TripMate", Context.MODE_PRIVATE);
//
//        prefs.edit().remove("jwt").remove("userId").commit();
//
//        ActivityScenario<LoginActivity> loginScenario =
//                ActivityScenario.launch(LoginActivity.class);
//
//        onView(withHint("Username"))
//                .perform(typeText("stud6"), closeSoftKeyboard());
//
//        onView(withHint("Password"))
//                .perform(typeText("123456!"), closeSoftKeyboard());
//
//        onView(withText("Log in")).perform(click());
//
//        long endTime = System.currentTimeMillis() + 15000;
//
//        String token = "";
//        long myUserId = -1;
//
//        while (System.currentTimeMillis() < endTime) {
//            token = prefs.getString("jwt", "");
//            myUserId = prefs.getLong("userId", -1);
//
//            if (!token.isEmpty() && myUserId != -1) {
//                break;
//            }
//
//            SystemClock.sleep(250);
//        }
//
//        assertTrue("Login failed or user ID was not retrieved",
//                !token.isEmpty() && myUserId != -1);
//
//        loginScenario.close();
//
//        Intent intent = new Intent(context, TripItineraryActivity.class);
//        intent.putExtra("tripId", TEST_TRIP_ID);
//        intent.putExtra("groupId", TEST_GROUP_ID);
//        intent.putExtra("tripName", "Test Vacation");
//
//        String activityName = "Test Activity " + System.currentTimeMillis();
//        String updatedName = activityName + " Updated";
//
//        try (ActivityScenario<TripItineraryActivity> scenario =
//                     ActivityScenario.launch(intent)) {
//
//            Thread.sleep(3000);
//
//            // CREATE
//            onView(withText("+ NEW")).perform(scrollTo(), click());
//
//            onView(withHint("Activity Name"))
//                    .perform(replaceText(activityName), closeSoftKeyboard());
//
//            // Select a date
//            onView(withHint("Select Date")).perform(click());
//
//            onView(isAssignableFrom(DatePicker.class))
//                    .perform(PickerActions.setDate(2027, 1, 20));
//
//            onView(withId(android.R.id.button1)).perform(click());
//
//            // Select a time
//            onView(withHint("Select Time")).perform(click());
//
//            onView(isAssignableFrom(TimePicker.class))
//                    .perform(PickerActions.setTime(10, 30));
//
//            onView(withId(android.R.id.button1)).perform(click());
//
//            // Enter location and description
//            onView(withHint("Location"))
//                    .perform(replaceText("Chicago"), closeSoftKeyboard());
//
//            onView(withHint("Description (optional)"))
//                    .perform(replaceText("Temporary test activity"),
//                            closeSoftKeyboard());
//
//            onView(withText("SAVE")).perform(click());
//
//            // READ - verify the activity was saved
//            Thread.sleep(10000);
//
//// Make sure the add dialog closed successfully
//            onView(withText("Add Itinerary Activity"))
//                    .check(doesNotExist());
//
//// Check the saved activity card, not the input field
//            onView(allOf(
//                    withText(activityName),
//                    not(isAssignableFrom(android.widget.EditText.class))
//            )).perform(scrollTo()).check(matches(isDisplayed()));
//
//            // UPDATE - open options for our activity only
//            onView(allOf(
//                    withContentDescription("Activity options"),
//                    isDescendantOfA(hasDescendant(withText(activityName)))
//            )).perform(scrollTo(), click());
//
//            onView(withText("Edit Activity")).perform(click());
//
//            // Verify saved information is loaded
//            onView(withHint("Activity Name"))
//                    .check(matches(withText(activityName)));
//
//            onView(withHint("Location"))
//                    .check(matches(withText("Chicago")));
//
//            onView(withHint("Select Date"))
//                    .check(matches(withText("01-20-2027")));
//
//            onView(withHint("Select Time"))
//                    .check(matches(withText("10:30")));
//
//            // Change activity name and location
//            onView(withHint("Activity Name"))
//                    .perform(replaceText(updatedName), closeSoftKeyboard());
//
//            onView(withHint("Location"))
//                    .perform(replaceText("Minneapolis"), closeSoftKeyboard());
//
//            onView(withText("SAVE CHANGES")).perform(click());
//
//            Thread.sleep(5000);
//
//            onView(withText(updatedName))
//                    .perform(scrollTo())
//                    .check(matches(isDisplayed()));
//
//            onView(withText(activityName)).check(doesNotExist());
//
//            // DELETE - delete only our temporary activity
//            onView(allOf(
//                    withContentDescription("Activity options"),
//                    isDescendantOfA(hasDescendant(withText(updatedName)))
//            )).perform(scrollTo(), click());
//
//            onView(withText("Delete Activity")).perform(click());
//
//            onView(withText("Are you sure you want to delete \""
//                    + updatedName + "\" from the itinerary?"))
//                    .check(matches(isDisplayed()));
//
//            onView(withText("DELETE")).perform(click());
//
//            Thread.sleep(5000);
//
//            // Verify deletion
//            onView(withText(updatedName)).check(doesNotExist());
//        }
//    }

    // Check missing and whitespace activity names
    @Test
    public void testActivityNameValidation() {

        Intent intent = new Intent(
                ApplicationProvider.getApplicationContext(),
                TripItineraryActivity.class);

        intent.putExtra("tripId", TEST_TRIP_ID);
        intent.putExtra("groupId", TEST_GROUP_ID);
        intent.putExtra("tripName", "Test Vacation");

        try (ActivityScenario<TripItineraryActivity> scenario =
                     ActivityScenario.launch(intent)) {

            onView(withText("+ NEW")).perform(scrollTo(), click());

            onView(withText("SAVE")).perform(click());

            onView(withHint("Activity Name"))
                    .check(matches(hasErrorText("Enter an activity name")));

            // Spaces should also be rejected
            onView(withHint("Activity Name"))
                    .perform(replaceText("   "), closeSoftKeyboard());

            onView(withText("SAVE")).perform(click());

            onView(withHint("Activity Name"))
                    .check(matches(hasErrorText("Enter an activity name")));

            onView(withText("CANCEL")).perform(click());

            onView(withText("Add Itinerary Activity"))
                    .check(doesNotExist());
        }
    }

    // Verify that missing location is rejected
    @Test
    public void testActivityLocationValidation() {

        Intent intent = new Intent(
                ApplicationProvider.getApplicationContext(),
                TripItineraryActivity.class);

        intent.putExtra("tripId", TEST_TRIP_ID);
        intent.putExtra("groupId", TEST_GROUP_ID);
        intent.putExtra("tripName", "Test Vacation");

        try (ActivityScenario<TripItineraryActivity> scenario =
                     ActivityScenario.launch(intent)) {

            onView(withText("+ NEW")).perform(scrollTo(), click());

            onView(withHint("Activity Name"))
                    .perform(replaceText("Shopping"), closeSoftKeyboard());

            onView(withHint("Select Date")).perform(click());

            onView(isAssignableFrom(DatePicker.class))
                    .perform(PickerActions.setDate(2027, 1, 20));

            onView(withId(android.R.id.button1)).perform(click());

            onView(withHint("Select Time")).perform(click());

            onView(isAssignableFrom(TimePicker.class))
                    .perform(PickerActions.setTime(12, 30));

            onView(withId(android.R.id.button1)).perform(click());

            onView(withText("SAVE")).perform(click());

            onView(withHint("Location"))
                    .check(matches(hasErrorText("Enter a location")));

            onView(withText("CANCEL")).perform(click());
        }
    }

    // Verify that missing trip information closes the activity
    @Test
    public void testMissingTripId() {

        Intent intent = new Intent(
                ApplicationProvider.getApplicationContext(),
                TripItineraryActivity.class);

        intent.putExtra("groupId", TEST_GROUP_ID);

        try (ActivityScenario<TripItineraryActivity> scenario =
                     ActivityScenario.launch(intent)) {

            assertEquals(Lifecycle.State.DESTROYED,
                    scenario.getState());
        }
    }

    // Verify the default trip name and back button
    @Test
    public void testDefaultTripNameAndBack() {

        Intent intent = new Intent(
                ApplicationProvider.getApplicationContext(),
                TripItineraryActivity.class);

        intent.putExtra("tripId", TEST_TRIP_ID);
        intent.putExtra("groupId", TEST_GROUP_ID);

        try (ActivityScenario<TripItineraryActivity> scenario =
                     ActivityScenario.launch(intent)) {

            onView(withText("Trip Itinerary"))
                    .check(matches(isDisplayed()));

            onView(withText("BACK")).perform(scrollTo(), click());

            assertEquals(Lifecycle.State.DESTROYED,
                    scenario.getState());
        }
    }
}