package com.example.androidexample;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withHint;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.junit.Assert.assertFalse;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.example.androidexample.settings.DeleteProfileActivity;
import com.example.androidexample.settings.EditProfileActivity;
import com.example.androidexample.settings.PrefActivity;
import com.example.androidexample.settings.SettingsActivity;

import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * Instrumented Espresso system tests for Home page activity, Profile page,
 * User Info updates, and Preference updates.
 * Exercises input validation, settings workflows, logout data persistence, and UI state changes.
 */
@RunWith(AndroidJUnit4.class)
public class UserAndSettingsSystemTest {

    // Test Origin: AI-Assisted (Tool: Gemini in Android Studio)
    @Test
    public void testEditProfileEmptyEmailValidation() {
        try (ActivityScenario<EditProfileActivity> ignored = ActivityScenario.launch(EditProfileActivity.class)) {
            // Leave email empty and click UPDATE
            onView(withText("UPDATE")).perform(click());

            // Verify status text requires email input
            onView(withText("Enter an email.")).check(matches(isDisplayed()));
        }
    }

    // Test Origin: AI-Assisted (Tool: Gemini in Android Studio)
    @Test
    public void testEditProfileEmptyPhoneValidation() {
        try (ActivityScenario<EditProfileActivity> ignored = ActivityScenario.launch(EditProfileActivity.class)) {
            // Type email but leave phone empty
            onView(withHint("Email")).perform(typeText("testuser@example.com"), closeSoftKeyboard());
            onView(withText("UPDATE")).perform(click());

            // Verify status text requires phone number
            onView(withText("Enter a phone number.")).check(matches(isDisplayed()));
        }
    }

    // Test Origin: AI-Assisted (Tool: Gemini in Android Studio)
    @Test
    public void testEditProfileFormSubmissionWorkflow() {
        try (ActivityScenario<EditProfileActivity> ignored = ActivityScenario.launch(EditProfileActivity.class)) {
            // Fill out profile edit form
            onView(withHint("Email")).perform(replaceText("validuser@example.com"));
            onView(withHint("Phone Number")).perform(replaceText("555-123-4567"));
            onView(withHint("Birthday")).perform(replaceText("05/15/1998"));
            onView(withText("Female")).perform(click());
            onView(withHint("Bio")).perform(replaceText("Outdoor enthusiast & runner"));
            onView(withHint("Activities (hiking, swimming, sightseeing)")).perform(replaceText("hiking, kayaking"), closeSoftKeyboard());

            // Click UPDATE to submit changes
            onView(withText("UPDATE")).perform(click());
        }
    }

    // Test Origin: AI-Assisted (Tool: Gemini in Android Studio)
    @Test
    public void testPrefActivitySequentialValidationWorkflow() {
        try (ActivityScenario<PrefActivity> ignored = ActivityScenario.launch(PrefActivity.class)) {
            // Enter countries list and submit
            onView(withId(R.id.countries_list)).perform(replaceText("USA, Japan"), closeSoftKeyboard());
            onView(withId(R.id.submit_button)).perform(click());

            // Verify next required field validation triggers
            onView(withId(R.id.submit_warning)).check(matches(withText("Please enter preferred states")));

            // Enter states list and submit
            onView(withId(R.id.states_list)).perform(replaceText("Iowa, California"), closeSoftKeyboard());
            onView(withId(R.id.submit_button)).perform(click());

            // Verify activities validation triggers
            onView(withId(R.id.submit_warning)).check(matches(withText("Please enter preferred activities")));

            // Enter activities and submit
            onView(withId(R.id.activities_pref)).perform(replaceText("sightseeing, food tours"), closeSoftKeyboard());
            onView(withId(R.id.submit_button)).perform(click());

            // Verify group size selection validation triggers
            onView(withId(R.id.submit_warning)).check(matches(withText("Please select a group size")));
        }
    }


    // Test Origin: AI-Assisted (Tool: Gemini in Android Studio)
    @Test
    public void testDeleteProfileValidationAndCancellation() {
        try (ActivityScenario<DeleteProfileActivity> ignored = ActivityScenario.launch(DeleteProfileActivity.class)) {
            // Click DELETE ACCOUNT without entering username
            onView(withText("DELETE ACCOUNT")).perform(click());

            // Verify validation error status message
            onView(withText("Enter your username.")).check(matches(isDisplayed()));

            // Enter username and click CANCEL
            onView(withHint("Username")).perform(typeText("testUserToDelete"), closeSoftKeyboard());
            onView(withText("CANCEL")).perform(click());
        }
    }


    // Test Origin: AI-Assisted (Tool: Gemini in Android Studio)
    @Test
    public void testHomeActivityTitleAndAnnouncementsHeader() {
        try (ActivityScenario<HomeActivity> ignored = ActivityScenario.launch(HomeActivity.class)) {
            // Verify main title and announcements section header are displayed
            onView(withText("TripMate")).check(matches(isDisplayed()));
            onView(withText("Welcome to TripMate!")).check(matches(isDisplayed()));
            onView(withText("Announcements")).check(matches(isDisplayed()));
        }
    }
}
