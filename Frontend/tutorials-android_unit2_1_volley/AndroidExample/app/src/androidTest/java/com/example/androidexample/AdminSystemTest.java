package com.example.androidexample;

import static androidx.test.espresso.Espresso.onView;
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

@RunWith(AndroidJUnit4.class)
public class AdminSystemTest {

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