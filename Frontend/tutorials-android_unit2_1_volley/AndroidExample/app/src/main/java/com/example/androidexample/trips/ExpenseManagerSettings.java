
package com.example.androidexample.trips;

import androidx.appcompat.app.AppCompatActivity;

import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.graphics.Typeface;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.util.Log;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.example.androidexample.R;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class ExpenseManagerSettings extends AppCompatActivity {

    private String token;
    private long groupId;

    private String baseURL =
            "http://coms-3090-044.class.las.iastate.edu:8080/";

    private EditText budgetInput;
    private Button saveBudget;
    private Button clearExpenses;
    private Button clearSummary;
    private Button back;

    private boolean clearingExpenses = false;
    private int remainingDeletes = 0;
    private final int green = Color.rgb(55, 95, 79);
    private final int cream = Color.rgb(255, 247, 235);
    private final int sage = Color.rgb(150, 170, 160);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SharedPreferences prefs =
                getSharedPreferences("TripMate", MODE_PRIVATE);

        token = prefs.getString("jwt", null);
        // Retrieve groupId as a long
        groupId = getIntent().getLongExtra("groupId", -1L);

        Log.d("EXPENSE_SETTINGS", "Received group ID: " + groupId);

        if (groupId == -1L) {
            Toast.makeText(this, "Invalid group ID.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        createLayout();


        saveBudget.setOnClickListener(view -> setBudget());

        clearExpenses.setOnClickListener(view -> confirmClearExpenses());

        clearSummary.setOnClickListener(view -> confirmClearSummary());

        back.setOnClickListener(view -> finish());
    }


    // Create the screen without needing an XML layout
    private void createLayout() {

        LinearLayout main = new LinearLayout(this);
        main.setOrientation(LinearLayout.VERTICAL);
        main.setPadding(35, 35, 35, 35);
        main.setBackgroundColor(sage);

        TextView title = new TextView(this);
        title.setText("Expense Settings");
        title.setTextSize(25);
        title.setTextColor(cream);
        title.setTypeface(null, Typeface.BOLD);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, 20, 0, 35);

        main.addView(title);

        TextView budgetLabel = new TextView(this);
        budgetLabel.setText("Group Budget");
        budgetLabel.setTextSize(18);
        budgetLabel.setTextColor(0xFF375F4F);

        main.addView(budgetLabel);

        budgetInput = new EditText(this);
        budgetInput.setHint("Enter new budget");
        budgetInput.setSingleLine(true);
        budgetInput.setInputType(
                android.text.InputType.TYPE_CLASS_NUMBER
                        | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);

        main.addView(budgetInput);

        saveBudget = new Button(this);
        saveBudget.setText("Save Budget");
        saveBudget.setBackgroundColor(green);
        saveBudget.setTextColor(cream);
        main.addView(saveBudget);

        TextView expenseLabel = new TextView(this);
        expenseLabel.setText("Expense Records");
        expenseLabel.setTextSize(18);
        expenseLabel.setTypeface(null, Typeface.BOLD);
        expenseLabel.setTextColor(0xFF375F4F);
        expenseLabel.setPadding(0, 35, 0, 10);

        main.addView(expenseLabel);

        clearExpenses = new Button(this);
        clearExpenses.setBackgroundColor(Color.RED);
        clearExpenses.setText("Clear All Expenses");
        clearExpenses.setTextColor(cream);
        main.addView(clearExpenses);

        TextView summaryLabel = new TextView(this);
        summaryLabel.setText("Group Summary");
        summaryLabel.setTextSize(18);
        summaryLabel.setTypeface(null, Typeface.BOLD);
        summaryLabel.setTextColor(0xFF375F4F);
        summaryLabel.setPadding(0, 35, 0, 10);

        main.addView(summaryLabel);

        clearSummary = new Button(this);
        clearSummary.setText("Clear Summary");
        clearSummary.setBackgroundColor(Color.RED);
        clearSummary.setTextColor(cream);
        main.addView(clearSummary);

        back = new Button(this);
        back.setText("Back");
        back.setBackgroundColor(green);
        back.setTextColor(cream);
        back.setOnClickListener(view -> finish());

        LinearLayout.LayoutParams backParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT);

        backParams.topMargin = 35;
        main.addView(back, backParams);

        setContentView(main);
    }

    // JWT headers
    private Map<String, String> getHeaders() {
        Map<String, String> headers = new HashMap<>();
        headers.put("Authorization", "Bearer " + token);
        headers.put("Content-Type", "application/json");
        return headers;
    }

    // PUT: Set or update group budget
    private void setBudget() {

        String value = budgetInput.getText().toString().trim();

        if (value.isEmpty()) {
            Toast.makeText(this,
                    "Enter a budget first.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        double budget;

        try {
            budget = Double.parseDouble(value);
        } catch (NumberFormatException e) {
            Toast.makeText(this,
                    "Enter a valid budget.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (budget <= 0) {
            Toast.makeText(this,
                    "Budget must be greater than zero.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        JSONObject body = new JSONObject();

        try {
            body.put("groupBudget",
                    String.format(java.util.Locale.US, "%.2f", budget));
        } catch (JSONException e) {
            return;
        }

        String url = baseURL + "group/" + groupId + "/expenses/summary";

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.PUT,
                url,
                body,

                response -> {
                    Toast.makeText(this,
                            "Budget updated!",
                            Toast.LENGTH_SHORT).show();

                    budgetInput.setText("");
                },

                error -> {
                    Log.e("EXPENSE_SETTINGS",
                            "Budget update failed", error);

                    Toast.makeText(this,
                            "Could not update budget.",
                            Toast.LENGTH_SHORT).show();
                }
        ) {
            @Override
            public Map<String, String> getHeaders()
                    throws AuthFailureError {
                return ExpenseManagerSettings.this.getHeaders();
            }
        };

        Volley.newRequestQueue(this).add(request);
    }

    // Confirm before deleting all owing records
    private void confirmClearExpenses() {

        new android.app.AlertDialog.Builder(this)
                .setTitle("Clear Expenses")
                .setMessage("Are you sure you want to delete all owing records for this group?")
                .setPositiveButton("Clear", (dialog, which) ->
                        getExpensesToDelete())
                .setNegativeButton("Cancel", null)
                .show();
    }

    // GET: Retrieve expense IDs before deleting
    private void getExpensesToDelete() {

        if (clearingExpenses) {
            return;
        }

        clearingExpenses = true;

        String url = baseURL + "group/" + groupId + "/expenses";

        JsonArrayRequest request = new JsonArrayRequest(
                Request.Method.GET,
                url,
                null,

                response -> {

                    remainingDeletes = response.length();

                    if (remainingDeletes == 0) {
                        clearingExpenses = false;

                        Toast.makeText(this,
                                "No expenses to clear.",
                                Toast.LENGTH_SHORT).show();
                        return;
                    }

                    for (int i = 0; i < response.length(); i++) {

                        JSONObject expense =
                                response.optJSONObject(i);

                        if (expense == null) {
                            remainingDeletes--;

                            if (remainingDeletes == 0) {
                                finishDeletingExpenses();
                            }
                            continue;
                        }

                        int id = expense.optInt("id", -1);

                        if (id == -1) {
                            remainingDeletes--;

                            if (remainingDeletes == 0) {
                                finishDeletingExpenses();
                            }
                            continue;
                        }

                        deleteExpense(id);
                    }
                },

                error -> {
                    clearingExpenses = false;

                    Log.e("EXPENSE_SETTINGS",
                            "Could not retrieve expenses", error);

                    Toast.makeText(this,
                            "Could not retrieve expenses.",
                            Toast.LENGTH_SHORT).show();
                }
        ) {
            @Override
            public Map<String, String> getHeaders()
                    throws AuthFailureError {
                return ExpenseManagerSettings.this.getHeaders();
            }
        };

        Volley.newRequestQueue(this).add(request);
    }

    // DELETE: Delete one expense record
    private void deleteExpense(int id) {

        String url = baseURL + "group/" + groupId
                + "/expenses/" + id;

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.DELETE,
                url,
                null,

                response -> {
                    remainingDeletes--;

                    if (remainingDeletes == 0) {
                        finishDeletingExpenses();
                    }
                },

                error -> {
                    Log.e("EXPENSE_SETTINGS",
                            "Delete failed for expense " + id, error);

                    remainingDeletes--;

                    if (remainingDeletes == 0) {
                        finishDeletingExpenses();
                    }
                }
        ) {
            @Override
            public Map<String, String> getHeaders()
                    throws AuthFailureError {
                return ExpenseManagerSettings.this.getHeaders();
            }
        };

        Volley.newRequestQueue(this).add(request);
    }

    private void finishDeletingExpenses() {

        clearingExpenses = false;

        Toast.makeText(this,
                "Finished clearing expense records.",
                Toast.LENGTH_SHORT).show();
    }

    // Confirm before resetting summary
    private void confirmClearSummary() {

        new android.app.AlertDialog.Builder(this)
                .setTitle("Clear Summary")
                .setMessage("Are you sure you want to reset total spent to zero? The group budget will remain unchanged.")
                .setPositiveButton("Clear", (dialog, which) ->
                        resetSummary())
                .setNegativeButton("Cancel", null)
                .show();
    }

    // PUT: Reset total spent without changing budget
    private void resetSummary() {

        JSONObject body = new JSONObject();

        try {
            body.put("totalSpent", "0.00");
        } catch (JSONException e) {
            return;
        }

        String url = baseURL + "group/" + groupId
                + "/expenses/summary";

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.PUT,
                url,
                body,

                response -> {
                    Toast.makeText(this,
                            "Summary cleared!",
                            Toast.LENGTH_SHORT).show();
                },

                error -> {
                    Log.e("EXPENSE_SETTINGS",
                            "Summary reset failed", error);

                    Toast.makeText(this,
                            "Could not clear summary.",
                            Toast.LENGTH_SHORT).show();
                }
        ) {
            @Override
            public Map<String, String> getHeaders()
                    throws AuthFailureError {
                return ExpenseManagerSettings.this.getHeaders();
            }
        };

        Volley.newRequestQueue(this).add(request);
    }


}

