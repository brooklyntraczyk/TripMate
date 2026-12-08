package com.example.androidexample;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.isEnabled;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.hamcrest.CoreMatchers.containsString;
import static org.hamcrest.CoreMatchers.not;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static androidx.test.espresso.action.ViewActions.scrollTo;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.SystemClock;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.example.androidexample.guide.CreateMapPin;
import com.example.androidexample.guide.GuideLocationActivity;
import com.example.androidexample.guide.GuideLocationForm;
import com.example.androidexample.guide.GuideSettings;
import com.example.androidexample.guide.ListAllLocations;
import com.example.androidexample.guide.MapActivity;
import com.example.androidexample.guide.TravellerLocationActivity;

import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * Instrumented Espresso system tests for all classes in the guide package:
 * CreateMapPin, GuideLocationActivity, GuideLocationForm, GuideSettings,
 * ListAllLocations, MapActivity, and TravellerLocationActivity.
 */
@RunWith(AndroidJUnit4.class)
public class GuideSystemTest {

    // Test Origin: AI-Assisted (Tool: Gemini in Android Studio)
    @Test
    public void testGuideLocationFormCancelNavigation() {
        try (ActivityScenario<GuideLocationForm> ignored = ActivityScenario.launch(GuideLocationForm.class)) {
            // Click cancel button on location form
            onView(withId(R.id.cancel_loc_form)).perform(click());

            // Verify navigation to GuideSettings screen
            onView(withText("Manage your TripMate account")).check(matches(isDisplayed()));
        }
    }

    // Test Origin: AI-Assisted (Tool: Gemini in Android Studio)
    @Test
    public void testGuideLocationDeletePinWithoutPinError() {
        try (ActivityScenario<GuideLocationActivity> ignored =
                     ActivityScenario.launch(GuideLocationActivity.class)) {

            // Scroll to the delete button and click it
            onView(withText("DELETE MAP PIN"))
                    .perform(scrollTo(), click());

            // Verify error message
            onView(withText("No map pin was found to delete."))
                    .check(matches(isDisplayed()));
        }
    }

    // Test Origin: AI-Assisted (Tool: Gemini in Android Studio)
    @Test
    public void testGuideSettingsNavigationToGuideFeatures() {
        try (ActivityScenario<GuideSettings> ignored = ActivityScenario.launch(GuideSettings.class)) {
            // Click CREATE/EDIT LOCATION
            onView(withText("CREATE/EDIT LOCATION"))
                    .perform(scrollTo(), click());
            onView(withId(R.id.title_loc)).check(matches(isDisplayed()));
        }

        try (ActivityScenario<GuideSettings> ignored = ActivityScenario.launch(GuideSettings.class)) {
            // Click VIEW LOCATION
            onView(withText("VIEW LOCATION")).perform(scrollTo(), click());
            onView(withText("YOUR GUIDE LOCATION")).check(matches(isDisplayed()));
        }

        try (ActivityScenario<GuideSettings> ignored = ActivityScenario.launch(GuideSettings.class)) {
            // Click LIST ALL LOCATIONS
            onView(withText("LIST ALL LOCATIONS")).perform(scrollTo(), click());
            onView(withText("EXPLORE LOCATIONS")).check(matches(isDisplayed()));
        }
    }

    // Test Origin: AI-Assisted (Tool: Gemini in Android Studio)
    @Test
    public void testGuideSettingsLogoutClearsPreferences() {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        SharedPreferences prefs = context.getSharedPreferences("TripMate", Context.MODE_PRIVATE);

        // Pre-set user session credentials
        prefs.edit()
                .putString("jwt", "sample_guide_jwt")
                .putString("username", "guideUserTest")
                .putLong("userId", 707L)
                .commit();

        try (ActivityScenario<GuideSettings> ignored = ActivityScenario.launch(GuideSettings.class)) {
            // Click LOG OUT
            onView(withText("LOG OUT")).perform(scrollTo(), click());

            // Verify JWT, username, and userId are purged from SharedPreferences
            assertFalse("JWT token should be removed", prefs.contains("jwt"));
            assertFalse("Username should be removed", prefs.contains("username"));
            assertFalse("UserId should be removed", prefs.contains("userId"));
        }
    }

    // Test Origin: AI-Assisted (Tool: Gemini in Android Studio)
    @Test
    public void testListAllLocationsUIAndBackNavigation() {
        try (ActivityScenario<ListAllLocations> ignored = ActivityScenario.launch(ListAllLocations.class)) {
            // Verify screen header
            onView(withText("EXPLORE LOCATIONS")).check(matches(isDisplayed()));

            // Click BACK button
            onView(withText("BACK")).perform(click());

            // Verify return to GuideSettings
            onView(withText("Manage your TripMate account")).check(matches(isDisplayed()));
        }
    }

    // Test Origin: AI-Assisted (Tool: Gemini in Android Studio)
    @Test
    public void testTravellerLocationActivityInvalidGuideIdError() {
        Context context = InstrumentationRegistry.getInstrumentation()
                .getTargetContext();

        Intent intent = new Intent(context, TravellerLocationActivity.class);
        intent.putExtra("guideId", -9999);

        try (ActivityScenario<TravellerLocationActivity> ignored =
                     ActivityScenario.launch(intent)) {

            long startTime = System.currentTimeMillis();

            while (System.currentTimeMillis() - startTime < 15000) {
                try {
                    onView(withText("Location Page Unavailable"))
                            .check(matches(isDisplayed()));
                    return;
                } catch (Throwable e) {
                    // Keep waiting for the GET request.
                }

                try {
                    onView(withText("Could not retrieve location information."))
                            .check(matches(isDisplayed()));
                    return;
                } catch (Throwable e) {
                    // Request has not completed yet.
                }

                SystemClock.sleep(250);
            }

            fail("Expected an error message for the invalid guide ID");
        }
    }
}
