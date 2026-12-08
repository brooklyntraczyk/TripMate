

package com.example.androidexample;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.withHint;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assume.assumeTrue;

import android.content.Context;
import android.content.SharedPreferences;
import android.view.View;
import android.widget.EditText;

import androidx.lifecycle.Lifecycle;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.example.androidexample.trips.CreateGroupActivity;

import org.hamcrest.Description;
import org.hamcrest.TypeSafeMatcher;
import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

@RunWith(AndroidJUnit4.class)
public class MoreTripTests {

    private static final String BASE_URL =
            "http://coms-3090-044.class.las.iastate.edu:8080";

    private static final String GROUPS_URL =
            BASE_URL + "/group/my-groups";

    private SharedPreferences getPreferences() {
        Context context = InstrumentationRegistry
                .getInstrumentation()
                .getTargetContext();

        return context.getSharedPreferences(
                "TripMate",
                Context.MODE_PRIVATE
        );
    }

    private String getToken() {
        return getPreferences().getString("jwt", "");
    }

    private void enterValidGroupInformation() {
        onView(withHint("Group Name"))
                .perform(replaceText("Espresso Test Group"),
                        closeSoftKeyboard());

        onView(withHint("Maximum Members"))
                .perform(replaceText("5"),
                        closeSoftKeyboard());

        onView(withHint("Invite Code"))
                .perform(replaceText("ABC12345"),
                        closeSoftKeyboard());
    }

    // Sends an authenticated request to the backend.
    private String sendRequest(
            String url,
            String method,
            String token
    ) throws Exception {

        HttpURLConnection connection =
                (HttpURLConnection) new URL(url).openConnection();

        connection.setRequestMethod(method);
        connection.setConnectTimeout(10000);
        connection.setReadTimeout(10000);
        connection.setRequestProperty(
                "Authorization",
                "Bearer " + token
        );

        int responseCode = connection.getResponseCode();

        InputStream stream;

        if (responseCode >= 200 && responseCode < 400) {
            stream = connection.getInputStream();
        } else {
            stream = connection.getErrorStream();
        }

        StringBuilder response = new StringBuilder();

        if (stream != null) {
            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(
                            stream,
                            StandardCharsets.UTF_8
                    )
            );

            String line;

            while ((line = reader.readLine()) != null) {
                response.append(line);
            }

            reader.close();
        }

        connection.disconnect();

        if (responseCode < 200 || responseCode >= 300) {
            throw new AssertionError(
                    "Backend request failed with HTTP "
                            + responseCode + ": " + response
            );
        }

        return response.toString();
    }

    private JSONArray extractGroups(JSONObject response)
            throws Exception {

        Object data = response.opt("data");

        if (data instanceof JSONArray) {
            return (JSONArray) data;
        }

        if (data instanceof JSONObject) {
            JSONObject object = (JSONObject) data;

            JSONArray groups = object.optJSONArray("groups");

            if (groups == null) {
                groups = object.optJSONArray("content");
            }

            if (groups != null) {
                return groups;
            }
        }

        throw new AssertionError(
                "Could not read groups from backend response: "
                        + response
        );
    }

    private JSONObject findGroup(
            String groupName,
            String token
    ) throws Exception {

        JSONObject response = new JSONObject(
                sendRequest(GROUPS_URL, "GET", token)
        );

        JSONArray groups = extractGroups(response);

        for (int i = 0; i < groups.length(); i++) {
            JSONObject group = groups.getJSONObject(i);

            if (groupName.equals(
                    group.optString("groupName"))) {
                return group;
            }
        }

        return null;
    }

    private void deleteTestGroup(
            long groupId,
            String token
    ) throws Exception {

        sendRequest(
                BASE_URL + "/group/" + groupId,
                "DELETE",
                token
        );
    }

    // Test Origin: AI-Assisted (Tool: ChatGPT)
    @Test
    public void testCreateGroupRequiresGroupName() {

        try (ActivityScenario<CreateGroupActivity> scenario =
                     ActivityScenario.launch(CreateGroupActivity.class)) {

            onView(withHint("Maximum Members"))
                    .perform(replaceText("5"),
                            closeSoftKeyboard());

            onView(withHint("Invite Code"))
                    .perform(replaceText("ABC12345"),
                            closeSoftKeyboard());

            onView(withText("CREATE GROUP")).perform(click());

            onView(withText("Enter a group name."))
                    .check(matches(withText("Enter a group name.")));
        }
    }

    // Test Origin: AI-Assisted (Tool: ChatGPT)
    @Test
    public void testCreateGroupRequiresMaximumMembers() {

        try (ActivityScenario<CreateGroupActivity> scenario =
                     ActivityScenario.launch(CreateGroupActivity.class)) {

            onView(withHint("Group Name"))
                    .perform(replaceText("Weekend Trip"),
                            closeSoftKeyboard());

            onView(withHint("Invite Code"))
                    .perform(replaceText("ABC12345"),
                            closeSoftKeyboard());

            onView(withText("CREATE GROUP")).perform(click());

            onView(withText(
                    "Enter the maximum number of members."))
                    .check(matches(withText(
                            "Enter the maximum number of members.")));
        }
    }

    // Test Origin: AI-Assisted (Tool: ChatGPT)
    @Test
    public void testCreateGroupRequiresInviteCode() {

        try (ActivityScenario<CreateGroupActivity> scenario =
                     ActivityScenario.launch(CreateGroupActivity.class)) {

            onView(withHint("Group Name"))
                    .perform(replaceText("Weekend Trip"),
                            closeSoftKeyboard());

            onView(withHint("Maximum Members"))
                    .perform(replaceText("5"),
                            closeSoftKeyboard());

            onView(withText("CREATE GROUP")).perform(click());

            onView(withText("Enter an invite code."))
                    .check(matches(withText("Enter an invite code.")));
        }
    }

    // Test Origin: AI-Assisted (Tool: ChatGPT)
    @Test
    public void testCreateGroupRejectsZeroMaximumMembers() {

        try (ActivityScenario<CreateGroupActivity> scenario =
                     ActivityScenario.launch(CreateGroupActivity.class)) {

            onView(withHint("Group Name"))
                    .perform(replaceText("Weekend Trip"),
                            closeSoftKeyboard());

            onView(withHint("Maximum Members"))
                    .perform(replaceText("0"),
                            closeSoftKeyboard());

            onView(withHint("Invite Code"))
                    .perform(replaceText("ABC12345"),
                            closeSoftKeyboard());

            onView(withText("CREATE GROUP")).perform(click());

            onView(withText(
                    "Maximum members must be at least 1."))
                    .check(matches(withText(
                            "Maximum members must be at least 1.")));
        }
    }

    // Test Origin: AI-Assisted (Tool: ChatGPT)
    @Test
    public void testGenerateInviteCodeCreatesEightAlphanumericCharacters() {

        try (ActivityScenario<CreateGroupActivity> scenario =
                     ActivityScenario.launch(CreateGroupActivity.class)) {

            onView(withText("GENERATE CODE")).perform(click());

            onView(withHint("Invite Code"))
                    .check(matches(new TypeSafeMatcher<View>() {

                        @Override
                        protected boolean matchesSafely(View view) {

                            if (!(view instanceof EditText)) {
                                return false;
                            }

                            String code = ((EditText) view)
                                    .getText()
                                    .toString();

                            return code.matches("[A-Za-z0-9]{8}");
                        }

                        @Override
                        public void describeTo(Description description) {
                            description.appendText(
                                    "an eight-character alphanumeric invite code"
                            );
                        }
                    }));
        }
    }

    // Test Origin: AI-Assisted (Tool: ChatGPT)
    @Test
    public void testCreateGroupRequiresLoginBeforeSendingRequest() {

        SharedPreferences preferences = getPreferences();

        String originalToken = getToken();

        preferences.edit()
                .remove("jwt")
                .commit();

        try (ActivityScenario<CreateGroupActivity> scenario =
                     ActivityScenario.launch(CreateGroupActivity.class)) {

            enterValidGroupInformation();

            onView(withText("CREATE GROUP")).perform(click());

            onView(withText("Please log in again."))
                    .check(matches(withText("Please log in again.")));

        } finally {

            preferences.edit()
                    .putString("jwt", originalToken)
                    .commit();
        }
    }

}
