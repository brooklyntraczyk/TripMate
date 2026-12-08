package com.example.androidexample;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.*;
import static androidx.test.espresso.assertion.ViewAssertions.*;
import static androidx.test.espresso.matcher.ViewMatchers.*;

import static org.junit.Assert.*;

import android.content.Context;
import android.content.SharedPreferences;
import com.example.androidexample.settings.DeleteProfileActivity;

import androidx.lifecycle.Lifecycle;
import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.androidexample.settings.EditProfileActivity;
import com.example.androidexample.settings.SettingsActivity;

import org.junit.Test;
import org.junit.runner.RunWith;

@RunWith(AndroidJUnit4.class)
public class SettingsSystemTest {

    // Test required profile fields
    @Test
    public void testEditProfileValidation() {

        try (ActivityScenario<EditProfileActivity> scenario =
                     ActivityScenario.launch(EditProfileActivity.class)) {

            onView(withText("UPDATE"))
                    .perform(scrollTo(), click());

            onView(withText("Enter an email."))
                    .perform(scrollTo())
                    .check(matches(isDisplayed()));

            onView(withHint("Email"))
                    .perform(scrollTo(),
                            replaceText("test@example.com"),
                            closeSoftKeyboard());

            onView(withText("UPDATE"))
                    .perform(scrollTo(), click());

            onView(withText("Enter a phone number."))
                    .perform(scrollTo())
                    .check(matches(isDisplayed()));
        }
    }

    // Test that only one gender can be selected
    @Test
    public void testGenderSelection() {

        try (ActivityScenario<EditProfileActivity> scenario =
                     ActivityScenario.launch(EditProfileActivity.class)) {

            onView(withText("Male"))
                    .perform(scrollTo(), click())
                    .check(matches(isChecked()));

            onView(withText("Female"))
                    .perform(scrollTo(), click())
                    .check(matches(isChecked()));

            onView(withText("Male"))
                    .check(matches(isNotChecked()));

            onView(withText("Other"))
                    .perform(scrollTo(), click())
                    .check(matches(isChecked()));

            onView(withText("Female"))
                    .check(matches(isNotChecked()));

            onView(withText("Male"))
                    .check(matches(isNotChecked()));
        }
    }

    // Verify logging out removes saved account information
    @Test
    public void testLogoutClearsSession() {

        Context context =
                ApplicationProvider.getApplicationContext();

        SharedPreferences prefs = context.getSharedPreferences(
                "TripMate", Context.MODE_PRIVATE);

        // Save original login information
        String oldToken = prefs.getString("jwt", null);
        String oldUsername = prefs.getString("username", null);
        long oldUserId = prefs.getLong("userId", -1L);
        boolean hadUserId = prefs.contains("userId");

        // Create temporary session information
        prefs.edit()
                .putString("jwt", "test-token")
                .putString("username", "test-user")
                .putLong("userId", 123L)
                .commit();

        try (ActivityScenario<SettingsActivity> scenario =
                     ActivityScenario.launch(SettingsActivity.class)) {

            onView(withText("LOG OUT"))
                    .perform(scrollTo(), click());

            // Verify all login information was removed
            assertFalse(prefs.contains("jwt"));
            assertFalse(prefs.contains("username"));
            assertFalse(prefs.contains("userId"));

            onView(withHint("Username"))
                    .check(matches(isDisplayed()));

        } finally {

            // Restore the original session for other tests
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
    @Test
    public void testDeleteAccountMissingUsername() {

        try (ActivityScenario<DeleteProfileActivity> scenario =
                     ActivityScenario.launch(DeleteProfileActivity.class)) {

            onView(withText("DELETE ACCOUNT"))
                    .perform(click());

            onView(withText("Enter your username."))
                    .check(matches(isDisplayed()));
        }
    }
    @Test
    public void testDeleteNonexistentAccount()
            throws InterruptedException {

        try (ActivityScenario<DeleteProfileActivity> scenario =
                     ActivityScenario.launch(DeleteProfileActivity.class)) {

            String username = "missing_" + System.currentTimeMillis();

            onView(withHint("Username"))
                    .perform(replaceText(username),
                            closeSoftKeyboard());

            onView(withText("DELETE ACCOUNT"))
                    .perform(click());

            boolean errorReceived = false;

            for (int i = 0; i < 30; i++) {
                try {
                    onView(withText(
                            org.hamcrest.Matchers.startsWith("Delete failed:")))
                            .check(matches(isDisplayed()));

                    errorReceived = true;
                    break;

                } catch (AssertionError |
                         androidx.test.espresso.NoMatchingViewException e) {

                    Thread.sleep(500);
                }
            }

            assertTrue("Deleting a nonexistent account should fail",
                    errorReceived);
        }
    }

    @Test
    public void testCancelAccountDeletion() {

        try (ActivityScenario<DeleteProfileActivity> scenario =
                     ActivityScenario.launch(DeleteProfileActivity.class)) {

            onView(withHint("Username"))
                    .perform(replaceText("temporary_test_user"),
                            closeSoftKeyboard());

            onView(withText("CANCEL"))
                    .perform(click());

            assertEquals(Lifecycle.State.DESTROYED,
                    scenario.getState());
        }

        try (ActivityScenario<DeleteProfileActivity> scenario =
                     ActivityScenario.launch(DeleteProfileActivity.class)) {

            onView(withHint("Username"))
                    .check(matches(withText("")));
        }
    }
}