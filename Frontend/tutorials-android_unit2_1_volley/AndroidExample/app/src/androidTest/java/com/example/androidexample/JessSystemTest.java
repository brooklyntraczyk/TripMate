package com.example.androidexample;

import androidx.test.core.app.ActivityScenario;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.espresso.NoMatchingViewException;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.ext.junit.rules.ActivityScenarioRule;
import androidx.test.platform.app.InstrumentationRegistry;

import org.json.JSONObject;
import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.example.androidexample.auth.LoginActivity;
import com.example.androidexample.auth.SignUpActivity;
import com.example.androidexample.guide.CreateMapPin;
import com.example.androidexample.settings.PrefActivity;

import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.scrollTo;
import static androidx.test.espresso.action.ViewActions.swipeUp;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.isEnabled;
import static androidx.test.espresso.matcher.ViewMatchers.isRoot;
import static androidx.test.espresso.matcher.ViewMatchers.withHint;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.hamcrest.CoreMatchers.containsString;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.SystemClock;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ScrollView;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Instrumented test, which will execute on an Android device.
 *
 * @see <a href="http://d.android.com/tools/testing">Testing documentation</a>
 */
@RunWith(AndroidJUnit4.class)
public class JessSystemTest {

    // TEST ORIGIN: Manually Written (@author Jessica Kabat)
    @Test
    public void testEmptyFormValidation() {

        ActivityScenario<SignUpActivity> signUpScenario =
                ActivityScenario.launch(SignUpActivity.class);

        // Click submit without filling in any fields
        onView(withId(R.id.submit_button))
                .perform(click());

        // Verify the warning message appears
        onView(withText("Please Complete Entire Form"))
                .check(matches(isDisplayed()));

        signUpScenario.close();
    }

    // TEST 2: Log in as GUIDE and Create Map Pin
    // TEST ORIGIN: Manually Written (@author Jessica Kabat)
    @Test
    public void testCreateMapPin() {

        // Get the app's SharedPreferences
        Context context =
                InstrumentationRegistry.getInstrumentation().getTargetContext();

        SharedPreferences prefs =
                context.getSharedPreferences("TripMate", Context.MODE_PRIVATE);

        // Remove any previously saved login token
        prefs.edit().remove("jwt").commit();

        ActivityScenario<LoginActivity> loginScenario =
                ActivityScenario.launch(LoginActivity.class);

        // Enter GUIDE username
        onView(withHint("Username"))
                .perform(typeText("guide123"), closeSoftKeyboard());

        // Enter GUIDE password
        onView(withHint("Password"))
                .perform(typeText("Bruh@1234"), closeSoftKeyboard());

        // Click login
        onView(withText("Log in"))
                .perform(click());

        // Wait for LoginActivity to save the JWT
        long loginStartTime = System.currentTimeMillis();

        String token = "";

        while (System.currentTimeMillis() - loginStartTime < 15000) {

            token = prefs.getString("jwt", "");

            if (!token.isEmpty()) {
                break;
            }

            SystemClock.sleep(250);
        }

        // Verify login succeeded
        assertFalse("Login failed. No JWT token was saved.", token.isEmpty());

        loginScenario.close();

        ActivityScenario<CreateMapPin> mapScenario =
                ActivityScenario.launch(CreateMapPin.class);

        // Make sure CreateMapPin actually opened
        onView(withId(R.id.map_form_title))
                .check(matches(isDisplayed()));

        // Wait until the GET request finishes and Create button is enabled
        long startTime = System.currentTimeMillis();

        boolean buttonEnabled = false;

        while (System.currentTimeMillis() - startTime < 15000) {

            try {
                onView(withId(R.id.map_form_create))
                        .check(matches(isEnabled()));

                buttonEnabled = true;
                break;

            } catch (AssertionError | NoMatchingViewException e) {
                SystemClock.sleep(250);
            }
        }

        // Make sure the existing-pin check succeeded
        assertFalse("Map pin form did not finish checking for an existing pin.",
                !buttonEnabled);

        // Enter map pin information
        onView(withId(R.id.location_title))
                .perform(typeText("Test Pin"));

        onView(withId(R.id.location_description))
                .perform(typeText("Testing pin creation"));

        onView(withId(R.id.location_lat))
                .perform(typeText("42.0267"));

        onView(withId(R.id.location_long))
                .perform(typeText("-93.6465"));

        closeSoftKeyboard();

        // Select category
        onView(withId(R.id.cat_other))
                .perform(scrollTo(), click());

        // Submit map pin
        onView(withId(R.id.map_form_create))
                .perform(scrollTo(), click());

        // Wait for the map pin request to finish
        long saveStartTime = System.currentTimeMillis();
        boolean pinSaved = false;

        while (System.currentTimeMillis() - saveStartTime < 15000) {
            try {
                onView(withId(R.id.map_form_title))
                        .check(matches(withText(containsString("Map pin saved!"))));

                pinSaved = true;
                break;

            } catch (AssertionError e) {
                SystemClock.sleep(250);
            }
        }

// Verify map pin was saved
        assertFalse("Map pin was not saved successfully.", !pinSaved);

        mapScenario.close();
    }

    // TEST 3: Preference Form Empty Validation
    // TEST ORIGIN: Manually Written (@author Jessica Kabat)
    @Test
    public void testPrefFormRequiresAllFields() {

        // Open Preference Activity directly
        ActivityScenario<PrefActivity> prefScenario =
                ActivityScenario.launch(PrefActivity.class);

        // Make sure the Preference Activity opened
        onView(withId(R.id.submit_button))
                .check(matches(isDisplayed()));

        // Click submit WITHOUT filling anything out
        onView(withId(R.id.submit_button))
                .perform(click());

        // Verify the first required-field warning appears
        onView(withId(R.id.submit_warning))
                .check(matches(withText("Please enter preferred countries")));

        // Verify the submit button is still displayed
        onView(withId(R.id.submit_button))
                .check(matches(isDisplayed()));

        // Verify the warning is still displayed
        onView(withId(R.id.submit_warning))
                .check(matches(isDisplayed()));

        prefScenario.close();
    }

    // TEST ORIGIN: Manually Written (@author Jessica Kabat)
    @Test
    public void testSendDirectMessage() throws Exception {

        // Log in
        ActivityScenario<LoginActivity> loginScenario =
                ActivityScenario.launch(LoginActivity.class);

        onView(withHint("Username"))
                .perform(typeText("guide123"));

        onView(withHint("Password"))
                .perform(typeText("Bruh@1234"));

        onView(withText("Log in"))
                .perform(click());

        // Wait for login and account information to be saved
        Context context = ApplicationProvider.getApplicationContext();

        android.content.SharedPreferences prefs =
                context.getSharedPreferences("TripMate", Context.MODE_PRIVATE);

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

        // Create or retrieve the direct conversation with stud67
        int conversationId = createDirectConversation(token, "stud67");

        assertTrue("Could not retrieve direct conversation ID",
                conversationId != -1);

        // Open ChatActivity
        ActivityScenario<ChatActivity> chatScenario =
                ActivityScenario.launch(
                        new android.content.Intent(context, ChatActivity.class)
                                .putExtra("conversationId", conversationId)
                                .putExtra("myUserId", (int) myUserId)
                                .putExtra("token", token)
                                .putExtra("username", "stud67")
                );

        // Wait for WebSocket connection before sending
        endTime = System.currentTimeMillis() + 15000;

        boolean connected = false;

        while (System.currentTimeMillis() < endTime) {
            try {
                onView(withId(R.id.send_chat_button))
                        .check(matches(isEnabled()));

                connected = true;
                break;

            } catch (AssertionError e) {
                SystemClock.sleep(250);
            }
        }

        assertTrue("Chat WebSocket did not connect", connected);

        // Send a unique test message
        String testMessage =
                "Espresso DM test " + System.currentTimeMillis();

        onView(withId(R.id.chat_input))
                .perform(typeText(testMessage));

        onView(withId(R.id.send_chat_button))
                .perform(click());

        // Wait for the sent message to appear in the conversation
        endTime = System.currentTimeMillis() + 15000;

        boolean messageReceived = false;

        while (System.currentTimeMillis() < endTime) {
            try {
                onView(withText(testMessage))
                        .check(matches(isDisplayed()));

                messageReceived = true;
                break;

            } catch (AssertionError | NoMatchingViewException e) {
                SystemClock.sleep(500);
            }
        }

        assertTrue("Direct message was not received in the chat",
                messageReceived);

        chatScenario.close();
    }
    private ScrollView findScrollView(ViewGroup parent) {
        if (parent instanceof ScrollView) {
            return (ScrollView) parent;
        }

        for (int i = 0; i < parent.getChildCount(); i++) {
            View child = parent.getChildAt(i);

            if (child instanceof ViewGroup) {
                ScrollView result = findScrollView((ViewGroup) child);

                if (result != null) {
                    return result;
                }
            }
        }

        return null;
    }
    private int createDirectConversation(String token, String recipient)
            throws Exception {

        String baseURL =
                "http://coms-3090-044.class.las.iastate.edu:8080";

        JSONObject body = new JSONObject();
        body.put("username", recipient);

        AtomicInteger conversationId = new AtomicInteger(-1);
        AtomicReference<String> errorMessage = new AtomicReference<>("");

        CountDownLatch latch = new CountDownLatch(1);

        Context context = ApplicationProvider.getApplicationContext();

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.POST,
                baseURL + "/chats/direct",
                body,

                response -> {
                    try {
                        JSONObject data = response.getJSONObject("data");

                        conversationId.set(data.getInt("id"));

                    } catch (Exception e) {
                        errorMessage.set(e.getMessage());
                    }

                    latch.countDown();
                },

                error -> {
                    errorMessage.set(error.toString());
                    latch.countDown();
                }
        ) {
            @Override
            public Map<String, String> getHeaders() {
                Map<String, String> headers = new HashMap<>();

                headers.put("Authorization", "Bearer " + token);

                return headers;
            }
        };

        Volley.newRequestQueue(context).add(request);

        assertTrue("Direct conversation request timed out",
                latch.await(15, TimeUnit.SECONDS));

        assertTrue("Could not create direct conversation: " + errorMessage.get(),
                conversationId.get() != -1);

        return conversationId.get();
    }
}
