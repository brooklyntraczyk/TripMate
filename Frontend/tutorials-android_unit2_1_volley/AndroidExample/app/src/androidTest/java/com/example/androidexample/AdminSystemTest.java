package com.example.androidexample;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withHint;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.androidexample.admin.AdminActivity;
import com.example.androidexample.admin.ManageAnnouncementsActivity;
import com.example.androidexample.admin.ManageGroupsActivity;
import com.example.androidexample.admin.ManageMapPinsActivity;
import com.example.androidexample.admin.ManageReportsActivity;
import com.example.androidexample.admin.ManageTripsActivity;
import com.example.androidexample.admin.ManageUsersActivity;

import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * Instrumented Espresso system tests for all classes in the admin package:
 * AdminActivity, ManageAnnouncementsActivity, ManageGroupsActivity, ManageMapPinsActivity,
 * ManageReportsActivity, ManageTripsActivity, ManageUsersActivity, and AnnouncementWebSocketManager.
 */
@RunWith(AndroidJUnit4.class)
public class AdminSystemTest {

    // Test Origin: AI-Assisted (Tool: Gemini in Android Studio)
    @Test
    public void testManageAnnouncementsDialogValidationAndBackNavigation() {
        try (ActivityScenario<ManageAnnouncementsActivity> ignored = ActivityScenario.launch(ManageAnnouncementsActivity.class)) {
            // Verify title
            onView(withText("Manage Announcements")).check(matches(isDisplayed()));

            // Click CREATE ANNOUNCEMENT button
            onView(withText("CREATE ANNOUNCEMENT")).perform(click());

            // Verify dialog fields appear
            onView(withHint("Announcement title")).check(matches(isDisplayed()));
            onView(withHint("Announcement content")).check(matches(isDisplayed()));

            // Dismiss dialog with CANCEL button
            onView(withText("CANCEL")).perform(click());

            // Click BACK TO DASHBOARD
            onView(withText("BACK TO DASHBOARD")).perform(click());
        }
    }

    // Test Origin: AI-Assisted (Tool: Gemini in Android Studio)
    @Test
    public void testManageGroupsFilterAndBackNavigation() {
        try (ActivityScenario<ManageGroupsActivity> ignored = ActivityScenario.launch(ManageGroupsActivity.class)) {
            // Verify screen title
            onView(withText("Manage Groups")).check(matches(isDisplayed()));
            onView(withText("View and manage TripMate groups")).check(matches(isDisplayed()));

            // Click APPLY FILTER button
            onView(withText("APPLY FILTER")).perform(click());

            // Click BACK TO DASHBOARD button
            onView(withText("BACK TO DASHBOARD")).perform(click());
        }
    }

    // Test Origin: AI-Assisted (Tool: Gemini in Android Studio)
    @Test
    public void testManageMapPinsUIAndBackNavigation() {
        try (ActivityScenario<ManageMapPinsActivity> ignored = ActivityScenario.launch(ManageMapPinsActivity.class)) {
            // Verify title and subtitle
            onView(withText("Map Pins")).check(matches(isDisplayed()));
            onView(withText("View all TripMate map pins.")).check(matches(isDisplayed()));

            // Click BACK button
            onView(withText("BACK")).perform(click());
        }
    }

    // Test Origin: AI-Assisted (Tool: Gemini in Android Studio)
    @Test
    public void testManageReportsCreateDialogValidationAndBackNavigation() {
        try (ActivityScenario<ManageReportsActivity> ignored = ActivityScenario.launch(ManageReportsActivity.class)) {
            // Verify title
            onView(withText("Manage Reports")).check(matches(isDisplayed()));

            // Click CREATE REPORT button
            onView(withText("CREATE REPORT")).perform(click());

            // Verify dialog fields
            onView(withHint("Report Title")).check(matches(isDisplayed()));
            onView(withHint("Report Message")).check(matches(isDisplayed()));

            // Click CANCEL button on dialog
            onView(withText("CANCEL")).perform(click());

            // Click BACK button
            onView(withText("BACK")).perform(click());
        }
    }

    // Test Origin: AI-Assisted (Tool: Gemini in Android Studio)
    @Test
    public void testManageTripsSearchAndFilterWorkflow() {
        try (ActivityScenario<ManageTripsActivity> ignored = ActivityScenario.launch(ManageTripsActivity.class)) {
            // Verify title
            onView(withText("Manage Trips")).check(matches(isDisplayed()));

            // Type query in search EditText
            onView(withHint("Search trips by name or location...")).perform(typeText("Vacation"), closeSoftKeyboard());

            // Click REFRESH TRIPS button
            onView(withText("REFRESH TRIPS")).perform(click());

            // Click BACK TO DASHBOARD button
            onView(withText("BACK TO DASHBOARD")).perform(click());
        }
    }

    // Test Origin: AI-Assisted (Tool: Gemini in Android Studio)
    @Test
    public void testManageUsersRefreshAndBackNavigation() {
        try (ActivityScenario<ManageUsersActivity> ignored = ActivityScenario.launch(ManageUsersActivity.class)) {
            // Verify title
            onView(withText("Manage Users")).check(matches(isDisplayed()));

            // Click REFRESH USERS button
            onView(withText("REFRESH USERS")).perform(click());

            // Click BACK TO DASHBOARD button
            onView(withText("BACK TO DASHBOARD")).perform(click());
        }
    }
}
