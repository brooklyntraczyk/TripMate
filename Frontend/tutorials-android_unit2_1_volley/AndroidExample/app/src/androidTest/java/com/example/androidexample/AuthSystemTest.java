package com.example.androidexample;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.*;
import static androidx.test.espresso.assertion.ViewAssertions.*;
import static androidx.test.espresso.matcher.ViewMatchers.*;

import static org.junit.Assert.*;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.androidexample.auth.LoginActivity;

import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class AuthSystemTest {

    // Test login with both fields missing
    @Test
    public void testEmptyLogin() {

        try (ActivityScenario<LoginActivity> scenario =
                     ActivityScenario.launch(LoginActivity.class)) {

            onView(withText("Log in"))
                    .perform(scrollTo(), click());

            onView(withText(
                    "Please enter your username and password."))
                    .perform(scrollTo())
                    .check(matches(isDisplayed()));
        }
    }

    // Test login with a missing password
    @Test
    public void testMissingPassword() {

        try (ActivityScenario<LoginActivity> scenario =
                     ActivityScenario.launch(LoginActivity.class)) {

            onView(withHint("Username"))
                    .perform(scrollTo(),
                            replaceText("stud3"),
                            closeSoftKeyboard());

            onView(withText("Log in"))
                    .perform(scrollTo(), click());

            onView(withText(
                    "Please enter your username and password."))
                    .perform(scrollTo())
                    .check(matches(isDisplayed()));
        }
    }

    // Test that whitespace usernames are rejected
    @Test
    public void testWhitespaceUsername() {

        try (ActivityScenario<LoginActivity> scenario =
                     ActivityScenario.launch(LoginActivity.class)) {

            onView(withHint("Username"))
                    .perform(scrollTo(),
                            replaceText("   "),
                            closeSoftKeyboard());

            onView(withHint("Password"))
                    .perform(scrollTo(),
                            replaceText("123456!"),
                            closeSoftKeyboard());

            onView(withText("Log in"))
                    .perform(scrollTo(), click());

            onView(withText(
                    "Please enter your username and password."))
                    .perform(scrollTo())
                    .check(matches(isDisplayed()));
        }
    }

    // Test invalid login credentials
    @Test
    public void testInvalidLogin()
            throws InterruptedException {

        try (ActivityScenario<LoginActivity> scenario =
                     ActivityScenario.launch(LoginActivity.class)) {

            onView(withHint("Username"))
                    .perform(scrollTo(),
                            replaceText("nonexistent_test_user"),
                            closeSoftKeyboard());

            onView(withHint("Password"))
                    .perform(scrollTo(),
                            replaceText("wrongpassword"),
                            closeSoftKeyboard());

            onView(withText("Log in"))
                    .perform(scrollTo(), click());

            boolean errorReceived = false;

            for (int i = 0; i < 30; i++) {
                try {
                    onView(withText("Invalid username or password."))
                            .perform(scrollTo())
                            .check(matches(isDisplayed()));

                    errorReceived = true;
                    break;

                } catch (AssertionError |
                         androidx.test.espresso.NoMatchingViewException e) {

                    Thread.sleep(500);
                }
            }

            assertTrue("Invalid login should be rejected",
                    errorReceived);
        }
    }
}