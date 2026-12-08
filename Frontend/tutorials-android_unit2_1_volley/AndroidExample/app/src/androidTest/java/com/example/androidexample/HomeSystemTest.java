package com.example.androidexample;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.*;
import static androidx.test.espresso.assertion.ViewAssertions.*;
import static androidx.test.espresso.matcher.ViewMatchers.*;
import static org.junit.Assert.*;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.SystemClock;

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.androidexample.auth.LoginActivity;

import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class HomeSystemTest {

    @Test
    public void testAnnouncementExpansion() throws InterruptedException {

        // JWT stuff
        Context context = ApplicationProvider.getApplicationContext();

        SharedPreferences prefs =
                context.getSharedPreferences("TripMate", Context.MODE_PRIVATE);

        prefs.edit().remove("jwt").remove("userId").commit();

        ActivityScenario<LoginActivity> loginScenario =
                ActivityScenario.launch(LoginActivity.class);

        onView(withHint("Username"))
                .perform(typeText("stud6"), closeSoftKeyboard());

        onView(withHint("Password"))
                .perform(typeText("123456!"), closeSoftKeyboard());

        onView(withText("Log in")).perform(click());

        long endTime = System.currentTimeMillis() + 15000;

        String token = "";
        long myUserId = -1;

        while (System.currentTimeMillis() < endTime) {

            token = prefs.getString("jwt", "");
            myUserId = prefs.getLong("userId", -1);

            if (!token.isEmpty() && myUserId != -1) {
                break;
            }

            SystemClock.sleep(250);
        }

        assertTrue("Login failed or user ID was not retrieved",
                !token.isEmpty() && myUserId != -1);

        loginScenario.close();

        try (ActivityScenario<HomeActivity> scenario =
                     ActivityScenario.launch(HomeActivity.class)) {

            Thread.sleep(5000);

            // Expand older announcements
            onView(withText("View older announcements ▼"))
                    .perform(scrollTo(), click());

            // Verify expanded state
            onView(withText("Hide older announcements ▲"))
                    .perform(scrollTo())
                    .check(matches(isDisplayed()));

            onView(withText("View older announcements ▼"))
                    .check(doesNotExist());

            // Collapse older announcements
            onView(withText("Hide older announcements ▲"))
                    .perform(scrollTo(), click());

            // Verify collapsed state
            onView(withText("View older announcements ▼"))
                    .perform(scrollTo())
                    .check(matches(isDisplayed()));

            onView(withText("Hide older announcements ▲"))
                    .check(doesNotExist());
        }
    }

    @Test
    public void testMainLoginNavigation() {

        try (ActivityScenario<MainActivity> scenario =
                     ActivityScenario.launch(MainActivity.class)) {

            // Verify welcome screen
            onView(withText("TripMate"))
                    .check(matches(isDisplayed()));

            onView(withText("Plan together. Travel together."))
                    .check(matches(isDisplayed()));

            // Navigate to login
            onView(withText("Let's Go!")).perform(click());

            // Verify login screen opened
            onView(withText("Welcome back"))
                    .check(matches(isDisplayed()));

            onView(withHint("Username"))
                    .check(matches(isDisplayed()));

            onView(withHint("Password"))
                    .check(matches(isDisplayed()));

            // Attempt login without credentials
            onView(withText("Log in"))
                    .perform(scrollTo(), click());

            // Verify validation
            onView(withText("Please enter your username and password."))
                    .perform(scrollTo())
                    .check(matches(isDisplayed()));
        }
    }
}