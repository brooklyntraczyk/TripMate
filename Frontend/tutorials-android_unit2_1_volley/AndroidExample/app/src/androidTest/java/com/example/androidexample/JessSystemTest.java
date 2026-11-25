package com.example.androidexample;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.ext.junit.rules.ActivityScenarioRule;

import org.junit.Rule;
import org.junit.Test;
import org.junit.runner.RunWith;

import com.example.androidexample.auth.SignUpActivity;
import com.example.androidexample.guide.CreateMapPin;

import static androidx.test.espresso.Espresso.closeSoftKeyboard;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.scrollTo;
import static androidx.test.espresso.action.ViewActions.typeText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.isEnabled;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static org.hamcrest.CoreMatchers.containsString;

/**
 * Instrumented test, which will execute on an Android device.
 *
 * @see <a href="http://d.android.com/tools/testing">Testing documentation</a>
 */
@RunWith(AndroidJUnit4.class)
public class JessSystemTest {
    @Rule
    public ActivityScenarioRule<SignUpActivity> activityRule =
            new ActivityScenarioRule<>(SignUpActivity.class);

    // TEST 1: Empty Sign Up Form Validation
    @Test
    public void testEmptyFormValidation() {

        // Click submit without filling in any fields
        onView(withId(R.id.submit_button))
                .perform(click());

        // Verify the warning message appears
        onView(withText("Please Complete Entire Form"))
                .check(matches(isDisplayed()));
    }

    // TEST 2: Create Map Pin
    @Test
    public void testCreateMapPin() {

        ActivityScenario.launch(CreateMapPin.class);

        // Wait until the Create button is enabled
        long startTime = System.currentTimeMillis();

        while (System.currentTimeMillis() - startTime < 15000) {

            try {
                onView(withId(R.id.map_form_create))
                        .check(matches(isEnabled()));

                break;

            } catch (AssertionError e) {
                try {
                    Thread.sleep(250);
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                }
            }
        }

        onView(withId(R.id.location_title))
                .perform(typeText("Test Pin"));

        onView(withId(R.id.location_description))
                .perform(typeText("Testing pin creation"));

        onView(withId(R.id.location_lat))
                .perform(typeText("42.0267"));

        onView(withId(R.id.location_long))
                .perform(typeText("-93.6465"));

        closeSoftKeyboard();

    // Select category after closing keyboard
        onView(withId(R.id.cat_other))
                .perform(scrollTo(), click());

        onView(withId(R.id.map_form_create)).perform(click());

        onView(withId(R.id.map_form_title))
                .check(matches(withText(containsString("Map pin saved!"))));
    }

}
