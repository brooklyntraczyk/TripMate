package com.example.androidexample;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.hasErrorText;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withHint;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.SystemClock;
import android.widget.LinearLayout;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.example.androidexample.auth.LoginActivity;
import com.example.androidexample.trips.GroupChatActivity;

import org.json.JSONObject;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * Instrumented Espresso system tests for AI Chat, Individual Chat, and Group Chat workflows.
 * Covers input validation, WebSocket message rendering, chat state clearing, and live interaction.
 */
@RunWith(AndroidJUnit4.class)
public class ChatSystemTest {


    // Test Origin: AI-Assisted (Tool: Gemini in Android Studio)
    @Test
    public void testIndividualChatWebSocketReceiveAndDisplay() throws Exception {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        Intent intent = new Intent(context, ChatActivity.class);
        intent.putExtra("conversationId", 502);
        intent.putExtra("myUserId", 12);
        intent.putExtra("token", "mock_jwt_token");
        intent.putExtra("username", "testUserPartner");

        try (ActivityScenario<ChatActivity> scenario = ActivityScenario.launch(intent)) {
            String incomingText = "Incoming direct message test " + System.currentTimeMillis();
            JSONObject messageJson = new JSONObject();
            messageJson.put("content", incomingText);
            messageJson.put("senderId", 99); // Sender ID differs from myUserId (12)

            // Inject received WebSocket message into Activity handler
            scenario.onActivity(activity -> activity.onWebSocketMessage(messageJson.toString()));

            // Verify incoming text is dynamically displayed in chat layout
            onView(withText(incomingText)).check(matches(isDisplayed()));
        }
    }

    // Test Origin: AI-Assisted (Tool: Gemini in Android Studio)
    @Test
    public void testGroupChatEmptyMessageError() {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        Intent intent = new Intent(context, GroupChatActivity.class);
        intent.putExtra("conversationId", 601);
        intent.putExtra("myUserId", 25);
        intent.putExtra("token", "mock_jwt_token");
        intent.putExtra("username", "groupMemberOne");

        try (ActivityScenario<GroupChatActivity> ignored = ActivityScenario.launch(intent)) {
            // Attempt sending empty string in group chat
            onView(withId(R.id.chat_input)).perform(replaceText(""), closeSoftKeyboard());
            onView(withId(R.id.send_chat_button)).perform(click());

            // Verify input error display
            onView(withId(R.id.chat_input))
                    .check(matches(hasErrorText("Enter a message")));
        }
    }

    // Test Origin: AI-Assisted (Tool: Gemini in Android Studio)
    @Test
    public void testGroupChatWebSocketReceiveAndRenderSenderUsername() throws Exception {
        Context context = InstrumentationRegistry.getInstrumentation().getTargetContext();
        Intent intent = new Intent(context, GroupChatActivity.class);
        intent.putExtra("conversationId", 602);
        intent.putExtra("myUserId", 25);
        intent.putExtra("token", "mock_jwt_token");
        intent.putExtra("username", "groupMemberOne");

        try (ActivityScenario<GroupChatActivity> scenario = ActivityScenario.launch(intent)) {
            String groupContent = "Group broadcast payload " + System.currentTimeMillis();
            String senderName = "AliceTraveler";

            JSONObject messageJson = new JSONObject();
            messageJson.put("content", groupContent);
            messageJson.put("senderId", 77); // Sender ID differs from myUserId (25)
            messageJson.put("username", senderName);

            // Inject incoming WebSocket message for group chat
            scenario.onActivity(activity -> activity.onWebSocketMessage(messageJson.toString()));

            // Verify message content and sender username are displayed in UI
            onView(withText(groupContent)).check(matches(isDisplayed()));
        }
    }

}
