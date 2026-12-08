package com.example.androidexample;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.*;
import static androidx.test.espresso.matcher.ViewMatchers.*;
import static org.junit.Assert.*;

import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Spinner;

import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.example.androidexample.trips.MyTrips;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.text.SimpleDateFormat;
import java.util.Locale;

@RunWith(AndroidJUnit4.class)
public class MyTripsSystemTest {

    // Get the trip cards currently displayed
    private LinearLayout getTripsLayout(MyTrips activity) {
        try {
            Field field = MyTrips.class
                    .getDeclaredField("tripsLayout");

            field.setAccessible(true);

            return (LinearLayout) field.get(activity);

        } catch (Exception e) {
            throw new AssertionError(e);
        }
    }

    // Read trip names in their displayed order
    private ArrayList<String> getNames(
            ActivityScenario<MyTrips> scenario) {

        ArrayList<String> names = new ArrayList<>();

        scenario.onActivity(activity -> {

            LinearLayout layout = getTripsLayout(activity);

            for (int i = 0; i < layout.getChildCount(); i++) {

                LinearLayout card =
                        (LinearLayout) layout.getChildAt(i);

                TextView name =
                        (TextView) card.getChildAt(0);

                names.add(name.getText().toString());
            }
        });

        return names;
    }

    // Wait for trips to load from the backend
    private void waitForTrips(
            ActivityScenario<MyTrips> scenario)
            throws InterruptedException {

        for (int i = 0; i < 30; i++) {

            if (getNames(scenario).size() >= 2) {
                return;
            }

            Thread.sleep(500);
        }

        fail("At least two trips are required for sorting tests");
    }

    // Select a sorting option
    private void selectSort(String option) {

        onView(isAssignableFrom(Spinner.class))
                .perform(click());

        onView(withText(option))
                .perform(click());
    }

    @Test
    public void testSortNamesAscending()
            throws InterruptedException {

        try (ActivityScenario<MyTrips> scenario =
                     ActivityScenario.launch(MyTrips.class)) {

            waitForTrips(scenario);

            ArrayList<String> expected = getNames(scenario);

            expected.sort(String.CASE_INSENSITIVE_ORDER);

            selectSort("Name A-Z");

            assertEquals(expected, getNames(scenario));
        }
    }

    @Test
    public void testSortNamesDescending()
            throws InterruptedException {

        try (ActivityScenario<MyTrips> scenario =
                     ActivityScenario.launch(MyTrips.class)) {

            waitForTrips(scenario);

            ArrayList<String> expected = getNames(scenario);

            expected.sort(Collections.reverseOrder(
                    String.CASE_INSENSITIVE_ORDER));

            selectSort("Name Z-A");

            assertEquals(expected, getNames(scenario));
        }
    }

    // Read the first date from every trip card
    private ArrayList<Date> getDates(
            ActivityScenario<MyTrips> scenario) {

        ArrayList<Date> dates = new ArrayList<>();

        scenario.onActivity(activity -> {

            LinearLayout layout = getTripsLayout(activity);

            SimpleDateFormat format =
                    new SimpleDateFormat("MM/dd/yyyy", Locale.US);

            format.setLenient(false);

            for (int i = 0; i < layout.getChildCount(); i++) {

                LinearLayout card =
                        (LinearLayout) layout.getChildAt(i);

                TextView dateView =
                        (TextView) card.getChildAt(2);

                String dateText = dateView.getText()
                        .toString()
                        .replaceFirst("^Dates: ", "");

                String firstDate = dateText.split(" - ")[0];

                try {
                    dates.add(format.parse(firstDate));

                } catch (Exception e) {
                    dates.add(new Date(Long.MAX_VALUE));
                }
            }
        });

        return dates;
    }

    @Test
    public void testSortEarliestFirst()
            throws InterruptedException {

        try (ActivityScenario<MyTrips> scenario =
                     ActivityScenario.launch(MyTrips.class)) {

            waitForTrips(scenario);

            ArrayList<Date> expected = getDates(scenario);

            Collections.sort(expected);

            selectSort("Date: Earliest First");

            assertEquals(expected, getDates(scenario));
        }
    }

    @Test
    public void testSortLatestFirst()
            throws InterruptedException {

        try (ActivityScenario<MyTrips> scenario =
                     ActivityScenario.launch(MyTrips.class)) {

            waitForTrips(scenario);

            ArrayList<Date> expected = getDates(scenario);

            expected.sort(Collections.reverseOrder());

            selectSort("Date: Latest First");

            assertEquals(expected, getDates(scenario));
        }
    }

    @Test
    public void testDefaultSortRestoresOriginalOrder()
            throws InterruptedException {

        try (ActivityScenario<MyTrips> scenario =
                     ActivityScenario.launch(MyTrips.class)) {

            waitForTrips(scenario);

            ArrayList<String> original = getNames(scenario);

            selectSort("Name Z-A");
            selectSort("Default");

            assertEquals(original, getNames(scenario));
        }
    }
}