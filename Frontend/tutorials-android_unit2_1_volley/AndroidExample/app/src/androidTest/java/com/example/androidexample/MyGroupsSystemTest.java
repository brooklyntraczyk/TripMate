package com.example.androidexample;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.*;
import static androidx.test.espresso.assertion.ViewAssertions.*;
import static androidx.test.espresso.matcher.ViewMatchers.*;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.SystemClock;

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.espresso.NoMatchingViewException;

import com.example.androidexample.auth.LoginActivity;
import com.example.androidexample.trips.MyGroupsActivity;

import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class MyGroupsSystemTest {

    @Test
    public void testLoadAndOpenGroup() throws InterruptedException {

        // JWT stuff
        Context context = ApplicationProvider.getApplicationContext();

        SharedPreferences prefs =
                context.getSharedPreferences("TripMate", Context.MODE_PRIVATE);

        prefs.edit().remove("jwt").remove("userId").commit();

        ActivityScenario<LoginActivity> loginScenario =
                ActivityScenario.launch(LoginActivity.class);

        onView(withHint("Username"))
                .perform(typeText("stud2"), closeSoftKeyboard());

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

        try (ActivityScenario<MyGroupsActivity> scenario =
                     ActivityScenario.launch(MyGroupsActivity.class)) {

            Thread.sleep(5000);

            // Verify our existing group loaded
            onView(withText("InvitecodeGroup"))
                    .perform(scrollTo())
                    .check(matches(isDisplayed()));

            // Verify group details were displayed
            onView(allOf(
                    withText(startsWith("Members: ")),
                    hasSibling(withText("InvitecodeGroup"))
            )).check(matches(withText(containsString("Privacy: "))));

            // Open the group
            onView(withText("InvitecodeGroup"))
                    .perform(scrollTo(), click());

            Thread.sleep(3000);

            // Verify the correct group opened
            onView(withText("InvitecodeGroup"))
                    .check(matches(isDisplayed()));

            onView(withText("Group Trips"))
                    .perform(scrollTo())
                    .check(matches(isDisplayed()));

            // Verify group owner permissions
            onView(withText("CREATE TRIP"))
                    .perform(scrollTo())
                    .check(matches(isDisplayed()));

            onView(withText("EDIT GROUP"))
                    .perform(scrollTo())
                    .check(matches(isDisplayed()));

            pressBack();

            Thread.sleep(3000);

            // Verify group list refreshes when returning
            onView(withText("InvitecodeGroup"))
                    .perform(scrollTo())
                    .check(matches(isDisplayed()));
        }
    }

    @Test
    public void testOpenCreateGroup() {

        try (ActivityScenario<MyGroupsActivity> scenario =
                     ActivityScenario.launch(MyGroupsActivity.class)) {

            // Open the create group page
            onView(withText("CREATE GROUP"))
                    .perform(scrollTo(), click());

            // Verify the form loaded correctly
            onView(withHint("Group Name"))
                    .check(matches(isDisplayed()));

            onView(withHint("Maximum Members"))
                    .check(matches(isDisplayed()));

            onView(withHint("Invite Code"))
                    .check(matches(isDisplayed()));

            // Enter temporary information
            onView(withHint("Group Name"))
                    .perform(replaceText("Temporary Group"),
                            closeSoftKeyboard());

            // Cancel without creating a group
            onView(withText("CANCEL"))
                    .perform(scrollTo(), click());

            // Verify we returned to My Groups
            onView(withText("My Groups"))
                    .check(matches(isDisplayed()));

            // Verify the canceled group was not created
            onView(withText("Temporary Group"))
                    .check(doesNotExist());
        }
    }
}