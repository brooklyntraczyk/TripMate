
package com.example.androidexample;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.ext.junit.rules.ActivityScenarioRule;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import com.example.androidexample.auth.LoginActivity;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

@RunWith(AndroidJUnit4.class)
public class BrooklynSystemTest {

    @Rule
    public ActivityScenarioRule<LoginActivity> activityRule = new ActivityScenarioRule<>(LoginActivity.class);

    @Test
    public void emptyLoginShowsError() {

        // Attempt to log in without credentials
        onView(withText("Log in")).perform(click());

        // Verify the expected validation message appears
        onView(withText("Please enter your username and password.")).check(matches(androidx.test.espresso.matcher.ViewMatchers.isDisplayed()));
    }
}
