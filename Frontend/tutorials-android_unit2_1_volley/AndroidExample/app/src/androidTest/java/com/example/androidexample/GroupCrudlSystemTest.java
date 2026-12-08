package com.example.androidexample;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.*;
import static androidx.test.espresso.assertion.ViewAssertions.*;
import static androidx.test.espresso.matcher.ViewMatchers.*;
import static org.hamcrest.CoreMatchers.not;

import android.content.Context;
import android.content.Intent;
import android.widget.DatePicker;

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.espresso.contrib.PickerActions;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.androidexample.trips.CreateGroupActivity;
import com.example.androidexample.trips.EditTripActivity;
import com.example.androidexample.trips.GroupDetailsActivity;
import com.example.androidexample.trips.MyGroupsActivity;

import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class GroupCrudlSystemTest {

    @Test
    public void testEditTripMissingDates() {
        Context context = ApplicationProvider.getApplicationContext();

        Intent intent = new Intent(context, EditTripActivity.class);
        intent.putExtra("tripId", 5L);
        intent.putExtra("tripName", "Test Vacation");
        intent.putExtra("location", "Chicago");
        intent.putExtra("maxPeople", "5");
        intent.putExtra("description", "Weekend trip");
        intent.putExtra("isPrivate", "false");
        intent.putExtra("dates", "");
        intent.putExtra("activities", "Shopping");

        try (ActivityScenario<EditTripActivity> scenario =
                     ActivityScenario.launch(intent)) {

            // Attempt to save a trip with missing dates
            onView(withText("SAVE CHANGES"))
                    .perform(scrollTo(), click());

            // Verify the trip cannot be saved
            onView(withText("Please fill out all required fields."))
                    .perform(scrollTo())
                    .check(matches(isDisplayed()));
        }
    }
    @Test
    public void testEditTripMissingMaxPeople() {
        Context context = ApplicationProvider.getApplicationContext();

        Intent intent = new Intent(context, EditTripActivity.class);
        intent.putExtra("tripId", 5L);
        intent.putExtra("tripName", "Test Vacation");
        intent.putExtra("location", "Chicago");
        intent.putExtra("maxPeople", "");
        intent.putExtra("description", "Weekend trip");
        intent.putExtra("isPrivate", "false");
        intent.putExtra("dates", "11/20/2026 - 11/22/2026");
        intent.putExtra("activities", "Shopping");

        try (ActivityScenario<EditTripActivity> scenario =
                     ActivityScenario.launch(intent)) {

            // Attempt to save without a member limit
            onView(withText("SAVE CHANGES"))
                    .perform(scrollTo(), click());

            // Verify the missing member limit is rejected
            onView(withText("Please fill out all required fields."))
                    .perform(scrollTo())
                    .check(matches(isDisplayed()));
        }
    }

    @Test
    public void testChangeTripDates() {
        Intent intent = new Intent(
                ApplicationProvider.getApplicationContext(),
                EditTripActivity.class);

        intent.putExtra("tripId", 5L);
        intent.putExtra("dates", "11/20/2026 - 11/22/2026");

        try (ActivityScenario<EditTripActivity> scenario =
                     ActivityScenario.launch(intent)) {

            // Change the start date
            onView(withHint("Start Date"))
                    .perform(scrollTo(), click());

            onView(isAssignableFrom(DatePicker.class))
                    .perform(PickerActions.setDate(2027, 1, 20));

            onView(withId(android.R.id.button1))
                    .perform(click());

            // Verify the selected start date
            onView(withHint("Start Date"))
                    .check(matches(withText("2027-01-20")));

            // Change the end date
            onView(withHint("End Date"))
                    .perform(scrollTo(), click());

            onView(isAssignableFrom(DatePicker.class))
                    .perform(PickerActions.setDate(2027, 1, 25));

            onView(withId(android.R.id.button1))
                    .perform(click());

            // Verify the selected end date
            onView(withHint("End Date"))
                    .check(matches(withText("2027-01-25")));

            // Verify changing the end date did not change the start date
            onView(withHint("Start Date"))
                    .check(matches(withText("2027-01-20")));
        }
    }
    @Test
    public void testIncompleteTripDates() {
        Intent intent = new Intent(
                ApplicationProvider.getApplicationContext(),
                EditTripActivity.class);

        intent.putExtra("tripId", 5L);
        intent.putExtra("tripName", "Vacation");
        intent.putExtra("location", "Chicago");
        intent.putExtra("maxPeople", "5");
        intent.putExtra("dates", "2027-01-20 - ");

        try (ActivityScenario<EditTripActivity> scenario =
                     ActivityScenario.launch(intent)) {

            // Verify the available date is correctly extracted
            onView(withHint("Start Date"))
                    .check(matches(withText("2027-01-20")));

            // Verify the missing date remains empty
            onView(withHint("End Date"))
                    .check(matches(withText("")));

            // Attempt to save with an incomplete date range
            onView(withText("SAVE CHANGES"))
                    .perform(scrollTo(), click());

            // Verify the incomplete trip is rejected
            onView(withText("Please fill out all required fields."))
                    .check(matches(withEffectiveVisibility(
                            Visibility.VISIBLE)));
        }
    }
}