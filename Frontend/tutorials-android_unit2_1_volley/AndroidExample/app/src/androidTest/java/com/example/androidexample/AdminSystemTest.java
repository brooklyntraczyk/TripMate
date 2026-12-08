package com.example.androidexample;

import static androidx.test.espresso.Espresso.onView;
<<<<<<< Frontend/tutorials-android_unit2_1_volley/AndroidExample/app/src/androidTest/java/com/example/androidexample/AdminSystemTest.java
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
=======
import static androidx.test.espresso.action.ViewActions.*;
import static androidx.test.espresso.assertion.ViewAssertions.*;
import static androidx.test.espresso.matcher.ViewMatchers.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.allOf;

import android.content.Context;
import android.content.SharedPreferences;
import android.view.View;
import android.widget.TextView;

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.androidexample.auth.LoginActivity;
import com.example.androidexample.admin.AdminActivity;

import org.hamcrest.Description;
import org.hamcrest.TypeSafeMatcher;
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

    // Matcher for a nonnegative numerical statistic
    private TypeSafeMatcher<View> isNumericText() {

        return new TypeSafeMatcher<View>() {

            @Override
            protected boolean matchesSafely(View view) {

                if (!(view instanceof TextView)) {
                    return false;
                }

                String text = ((TextView) view)
                        .getText().toString();

                return text.matches("[0-9]+");
            }

            @Override
            public void describeTo(Description description) {
                description.appendText("a numeric statistic");
            }
        };
    }

    // Test successful admin authentication and dashboard data
    @Test
    public void testAdminLoginAndStatistics()
            throws InterruptedException {

        Context context =
                ApplicationProvider.getApplicationContext();

        SharedPreferences prefs = context.getSharedPreferences(
                "TripMate", Context.MODE_PRIVATE);

        String oldToken = prefs.getString("jwt", null);
        String oldUsername = prefs.getString("username", null);
        long oldUserId = prefs.getLong("userId", -1L);
        boolean hadUserId = prefs.contains("userId");

        try {

            prefs.edit()
                    .remove("jwt")
                    .remove("username")
                    .remove("userId")
                    .commit();

            try (ActivityScenario<LoginActivity> scenario =
                         ActivityScenario.launch(LoginActivity.class)) {

                onView(withHint("Username"))
                        .perform(scrollTo(),
                                replaceText("stud3"),
                                closeSoftKeyboard());

                onView(withHint("Password"))
                        .perform(scrollTo(),
                                replaceText("123456!"),
                                closeSoftKeyboard());

                onView(withText("Log in"))
                        .perform(scrollTo(), click());

                // Wait for authentication and account ID
                for (int i = 0; i < 30; i++) {

                    if (!prefs.getString("jwt", "").isEmpty()
                            && prefs.getLong("userId", -1L) != -1L) {
                        break;
                    }

                    Thread.sleep(500);
                }

                assertFalse("JWT should be saved",
                        prefs.getString("jwt", "").isEmpty());

                assertEquals("stud3",
                        prefs.getString("username", ""));

                assertTrue("Account ID should be saved",
                        prefs.getLong("userId", -1L) != -1L);

                // Verify admin role routing
                boolean adminOpened = false;

                for (int i = 0; i < 30; i++) {
                    try {
                        onView(withText("Admin Dashboard"))
                                .check(matches(isDisplayed()));

                        adminOpened = true;
                        break;

                    } catch (AssertionError |
                             androidx.test.espresso.NoMatchingViewException |
                             androidx.test.espresso.NoActivityResumedException e) {

                        Thread.sleep(500);
                    }
                }

                assertTrue("Admin dashboard should open",
                        adminOpened);
            }

            // Verify dashboard statistics
            try (ActivityScenario<AdminActivity> scenario =
                         ActivityScenario.launch(AdminActivity.class)) {

                checkStatistic("Total Users");
                checkStatistic("Total Trips");
                checkStatistic("Total Groups");
            }

        } finally {

            // Restore original session
            SharedPreferences.Editor editor = prefs.edit();

            editor.putString("jwt", oldToken);
            editor.putString("username", oldUsername);

            if (hadUserId) {
                editor.putLong("userId", oldUserId);
            } else {
                editor.remove("userId");
            }

            editor.commit();
        }
    }

    // Wait for a statistic to load from the backend
    private void checkStatistic(String label)
            throws InterruptedException {

        boolean loaded = false;

        for (int i = 0; i < 30; i++) {

            try {

                onView(allOf(
                        hasSibling(withText(label)),
                        isNumericText()))
                        .check(matches(isDisplayed()));

                loaded = true;
                break;

            } catch (AssertionError |
                     androidx.test.espresso.NoMatchingViewException e) {

                Thread.sleep(500);
            }
        }

        assertTrue(label + " should load a numeric value",
                loaded);
    }
}

