package com.example.androidexample.trips;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.EditText;
import android.app.AlertDialog;
import android.text.InputType;
import android.graphics.Typeface;
import android.util.Log;
import com.android.volley.toolbox.StringRequest;

import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;

import com.example.androidexample.R;
import com.android.volley.Request;
import com.android.volley.toolbox.JsonArrayRequest;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.android.volley.AuthFailureError;
import com.google.android.material.textfield.TextInputEditText;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;


public class ExpenseManager extends AppCompatActivity {
    private String token;
    private Button back;
    private Button send_request;
    private Button add;
    private Button subtract;
    private TextView title;
    private TextView summary;
    private ScrollView scroll;
    private TextInputEditText user_input;
    private TextInputEditText owe_input;
    private TextInputEditText total_input;
    private LinearLayout info;
    private LinearLayout expense_right;
    private LinearLayout expense_left;
    private ConstraintLayout background;
    private long groupId;
    private String baseURL = "http://coms-3090-044.class.las.iastate.edu:8080/";
    private JSONArray expenses = new JSONArray();

    private double groupBudget = 0;
    private double totalSpent = 0;
    private String username;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.expense_manager_layout);

        // JWT stuff
        SharedPreferences prefs =
                getSharedPreferences("TripMate", MODE_PRIVATE);

        token = prefs.getString("jwt", null);

        groupId = getIntent().getLongExtra("groupId", -1);

        //UI initialization
        back = findViewById(R.id.expense_back);
        send_request = findViewById(R.id.expense_owe_button);
        add = findViewById(R.id.add_button);
        subtract = findViewById(R.id.subtract_button);
        title = findViewById(R.id.expense_title);
        summary = findViewById(R.id.expense_summary);
        scroll = findViewById(R.id.expense_scroll);
        user_input = findViewById(R.id.expense_input_user);
        owe_input = findViewById(R.id.expense_input_owe);
        total_input = findViewById(R.id.expense_budget_amt);
        info = findViewById(R.id.expense_info);
        expense_right = findViewById(R.id.expense_right);
        expense_left = findViewById(R.id.expense_left);
        background = findViewById(R.id.expense_background);

        title.setGravity(Gravity.CENTER);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        //setupLayout();

        //back button
        back.setOnClickListener(view -> {
           finish();
        });

        send_request.setOnClickListener(view -> createExpense());

        add.setOnClickListener(view -> {
            updateTotalSpent(true);
        });

        subtract.setOnClickListener(view -> {
            updateTotalSpent(false);
        });


        if (token == null) {
            Toast.makeText(this,
                    "Please log in first.",
                    Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        if (groupId == -1) {
            Toast.makeText(this,
                    "Could not find group ID.",
                    Toast.LENGTH_SHORT).show();
            finish();
            return;
        }


        getAccount();
    }

    // JWT headers for every request
    private Map<String, String> getHeaders() {
        Map<String, String> headers = new HashMap<>();
        headers.put("Authorization", "Bearer " + token);
        headers.put("Content-Type", "application/json");
        return headers;
    }

    private void updateTotalSpent(boolean isAdding) {

        if (!hasBudget()) {
            Toast.makeText(this,
                    "Budget must be added first!",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        String input = total_input.getText().toString().trim();

        if (input.isEmpty()) {
            Toast.makeText(this,
                    "Enter an amount.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        double amount;

        try {
            amount = Double.parseDouble(input);
        } catch (NumberFormatException e) {
            Toast.makeText(this,
                    "Enter a valid amount.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (amount <= 0) {
            Toast.makeText(this,
                    "Amount must be greater than zero.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        double newTotal = totalSpent;

        if (isAdding) {
            newTotal += amount;
        } else {
            newTotal -= amount;
        }

        // Never allow total spent below zero
        if (newTotal < 0) {
            newTotal = 0;
        }

        JSONObject body = new JSONObject();

        try {
            body.put("totalSpent",
                    String.format(java.util.Locale.US,
                            "%.2f", newTotal));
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
                            isAdding ? "Spending added!" : "Spending subtracted!",
                            Toast.LENGTH_SHORT).show();

                    total_input.setText("");

                    // Retrieve the actual saved summary
                    getSummary();
                },

                error -> {
                    Log.e("EXPENSE", "Update total failed", error);

                    Toast.makeText(this,
                            "Could not update total spent.",
                            Toast.LENGTH_SHORT).show();
                }
        ) {
            @Override
            public Map<String, String> getHeaders()
                    throws AuthFailureError {
                return ExpenseManager.this.getHeaders();
            }
        };

        Volley.newRequestQueue(this).add(request);
    }

    // GET: Retrieve the currently logged-in user's account

    private void getAccount() {

        String url = baseURL + "account";

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET,
                url,
                null,

                response -> {
                    Log.d("EXPENSE", "Account response: " + response);

                    JSONObject account = response.optJSONObject("data");

                    if (account == null) {
                        account = response;
                    }

                    username = account.optString("username", "");

                    Log.d("EXPENSE", "Retrieved username: " + username);

                    if (username.isEmpty()) {
                        Toast.makeText(this,
                                "Could not retrieve username.",
                                Toast.LENGTH_SHORT).show();
                        return;
                    }

                    getSummary();
                    getExpenses();
                },

                error -> {
                    Log.e("EXPENSE", "GET account failed", error);

                    Toast.makeText(this,
                            "Could not retrieve account.",
                            Toast.LENGTH_SHORT).show();
                }
        ) {
            @Override
            public Map<String, String> getHeaders()
                    throws AuthFailureError {
                return ExpenseManager.this.getHeaders();
            }
        };

        Volley.newRequestQueue(this).add(request);
    }


    // GET: Retrieve group budget and total spent
    private void getSummary() {

        String url = baseURL + "group/" + groupId
                + "/expenses/summary";

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET,
                url,
                null,

                response -> {
                    try {
                        JSONObject summaryData = response.optJSONObject("data");

                        if (summaryData == null) {
                            summaryData = response;
                        }

                        groupBudget = Double.parseDouble(
                                summaryData.optString("groupBudget", "0"));

                        totalSpent = Double.parseDouble(
                                summaryData.optString("totalSpent", "0"));

                        if (totalSpent < 0) {
                            totalSpent = 0;
                        }

                        updateSummary();

                    } catch (Exception e) {
                        Log.e("EXPENSE", "Summary parsing error", e);
                    }
                },

                error -> {
                    Log.e("EXPENSE", "GET summary failed",
                            error);

                    Toast.makeText(this,
                            "Could not load expense summary.",
                            Toast.LENGTH_SHORT).show();
                }
        ) {
            @Override
            public Map<String, String> getHeaders()
                    throws AuthFailureError {
                return ExpenseManager.this.getHeaders();
            }
        };

        Volley.newRequestQueue(this).add(request);
    }

    // GET: Retrieve all expenses for this group

    private void getExpenses() {

        String url = baseURL + "group/" + groupId + "/expenses";

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET,
                url,
                null,

                response -> {
                    Log.d("EXPENSE", "Expenses response: " + response);

                    expenses = response.optJSONArray("data");

                    if (expenses == null) {
                        expenses = new JSONArray();
                    }

                    displayExpenses();
                },

                error -> {
                    Log.e("EXPENSE", "GET expenses failed", error);

                    Toast.makeText(this,
                            "Could not load expenses.",
                            Toast.LENGTH_SHORT).show();
                }
        ) {
            @Override
            public Map<String, String> getHeaders()
                    throws AuthFailureError {
                return ExpenseManager.this.getHeaders();
            }
        };

        Volley.newRequestQueue(this).add(request);
    }


    // POST: Create a new expense (one person owing another)
    private void createExpense() {

        String receiver = user_input.getText().toString().trim();
        String amountText = owe_input.getText().toString().trim();

        if (receiver.isEmpty() || amountText.isEmpty()) {
            Toast.makeText(this,
                    "Enter a username and amount.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        double amount;

        try {
            amount = Double.parseDouble(amountText);
        } catch (NumberFormatException e) {
            Toast.makeText(this,
                    "Enter a valid amount.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (amount <= 0) {
            Toast.makeText(this,
                    "Amount must be greater than zero.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        checkGroupMember(receiver, amount);
    }


    // PUT: Edit an existing expense
    private void updateExpense(int expenseId,
                               String sender,
                               String receiver,
                               double amount) {

        if (amount <= 0) {
            Toast.makeText(this,
                    "Amount must be greater than zero.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        JSONObject body = new JSONObject();

        try {
            body.put("groupId", groupId);
            body.put("sender", sender);
            body.put("receiver", receiver);
            body.put("amount", amount);
        } catch (JSONException e) {
            Log.e("EXPENSE", "PUT JSON error", e);
            return;
        }

        String url = baseURL + "group/" + groupId
                + "/expenses/" + expenseId;

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.PUT,
                url,
                body,

                response -> {
                    Toast.makeText(this,
                            "Expense updated!",
                            Toast.LENGTH_SHORT).show();

                    getExpenses();
                    getSummary();
                },

                error -> {
                    Log.e("EXPENSE", "PUT failed", error);

                    Toast.makeText(this,
                            "Could not update expense.",
                            Toast.LENGTH_SHORT).show();
                }
        ) {
            @Override
            public Map<String, String> getHeaders()
                    throws AuthFailureError {
                return ExpenseManager.this.getHeaders();
            }
        };

        Volley.newRequestQueue(this).add(request);
    }

    // DELETE: Remove an expense
    private void deleteExpense(int expenseId) {

        String url = baseURL + "group/" + groupId
                + "/expenses/" + expenseId;

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.DELETE,
                url,
                null,

                response -> {
                    Toast.makeText(this,
                            "Expense deleted!",
                            Toast.LENGTH_SHORT).show();

                    getExpenses();
                    getSummary();
                },

                error -> {
                    Log.e("EXPENSE", "DELETE failed", error);

                    Toast.makeText(this,
                            "Could not delete expense.",
                            Toast.LENGTH_SHORT).show();
                }
        ) {
            @Override
            public Map<String, String> getHeaders()
                    throws AuthFailureError {
                return ExpenseManager.this.getHeaders();
            }
        };

        Volley.newRequestQueue(this).add(request);
    }

    // Display budget and total spent
    private void updateSummary() {

        String budgetText = String.format(
                java.util.Locale.US, "%.2f", groupBudget);

        String spentText = String.format(
                java.util.Locale.US, "%.2f", totalSpent);

        summary.setText(
                "Group Budget: $" + budgetText
                        + " Total Spent: $" + spentText
                        + " Remaining: $" +
                        String.format(java.util.Locale.US,
                                "%.2f",
                                Math.max(0, groupBudget - totalSpent))
        );
        summary.setTextSize(15);

        if (total_input != null) {
            total_input.setText(spentText);
        }
    }

    // Check whether the group has a budget
    private boolean hasBudget() {
        return groupBudget > 0;
    }

    // Display all owing records
    private void displayExpenses() {

        info.removeAllViews();

        for (int i = 0; i < expenses.length(); i++) {

            JSONObject expense = expenses.optJSONObject(i);

            if (expense == null) {
                continue;
            }

            int id = expense.optInt("id");
            String sender = expense.optString("sender");
            String receiver = expense.optString("receiver");
            double amount = expense.optDouble("amount", 0);

            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.VERTICAL);
            row.setPadding(20, 15, 20, 15);

            TextView expenseText = new TextView(this);

            expenseText.setText(
                    sender + " owes " + receiver
                            + "\n$" + String.format(
                            java.util.Locale.US, "%.2f", amount)
            );

            expenseText.setTextSize(16);
            expenseText.setPadding(5, 5, 5, 5);

            row.addView(expenseText);

            Button editButton = new Button(this);
            editButton.setText("Edit");

            editButton.setOnClickListener(view ->
                    showEditDialog(id, sender, receiver, amount));

            Button deleteButton = new Button(this);
            deleteButton.setText("Delete");

            deleteButton.setOnClickListener(view -> {
                new AlertDialog.Builder(this)
                        .setTitle("Delete Expense")
                        .setMessage("Are you sure you want to delete this expense?")
                        .setPositiveButton("Delete",
                                (dialog, which) -> deleteExpense(id))
                        .setNegativeButton("Cancel", null)
                        .show();
            });

            row.addView(editButton);
            row.addView(deleteButton);

            info.addView(row);
        }
    }

    // Allow the user to edit an existing owing record
    private void showEditDialog(int id,
                                String sender,
                                String receiver,
                                double amount) {

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(40, 10, 40, 10);

        EditText receiverInput = new EditText(this);
        receiverInput.setHint("Receiver username");
        receiverInput.setText(receiver);

        EditText amountInput = new EditText(this);
        amountInput.setHint("Amount");
        amountInput.setInputType(
                InputType.TYPE_CLASS_NUMBER
                        | InputType.TYPE_NUMBER_FLAG_DECIMAL);

        amountInput.setText(String.valueOf(amount));

        layout.addView(receiverInput);
        layout.addView(amountInput);

        new AlertDialog.Builder(this)
                .setTitle("Edit Expense")
                .setView(layout)
                .setPositiveButton("Save", (dialog, which) -> {

                    String newReceiver =
                            receiverInput.getText().toString().trim();

                    String newAmountText =
                            amountInput.getText().toString().trim();

                    if (newReceiver.isEmpty()
                            || newAmountText.isEmpty()) {

                        Toast.makeText(this,
                                "Complete all fields.",
                                Toast.LENGTH_SHORT).show();
                        return;
                    }

                    try {
                        double newAmount =
                                Double.parseDouble(newAmountText);

                        updateExpense(id, sender,
                                newReceiver, newAmount);

                    } catch (NumberFormatException e) {
                        Toast.makeText(this,
                                "Enter a valid amount.",
                                Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }


    private void checkGroupMember(String receiver, double amount) {

        String url = baseURL + "group/" + groupId + "/accounts";

        StringRequest request = new StringRequest(
                Request.Method.GET,
                url,

                response -> {
                    try {
                        JSONArray accounts;

                        // Handle either a raw array or a wrapped response
                        if (response.trim().startsWith("[")) {
                            accounts = new JSONArray(response);
                        } else {
                            JSONObject result = new JSONObject(response);
                            accounts = result.optJSONArray("data");
                        }

                        if (accounts == null) {
                            Toast.makeText(this,
                                    "Could not retrieve group members.",
                                    Toast.LENGTH_SHORT).show();
                            return;
                        }

                        boolean found = false;

                        for (int i = 0; i < accounts.length(); i++) {

                            JSONObject account = accounts.optJSONObject(i);

                            if (account == null) {
                                continue;
                            }

                            String groupUsername =
                                    account.optString("username", "").trim();

                            if (groupUsername.equalsIgnoreCase(receiver)) {
                                found = true;
                                break;
                            }
                        }

                        if (found) {
                            postExpense(receiver, amount);
                        } else {
                            Toast.makeText(this,
                                    "That user is not in this group!",
                                    Toast.LENGTH_SHORT).show();
                        }

                    } catch (JSONException e) {
                        Log.e("EXPENSE", "Member parsing failed", e);

                        Toast.makeText(this,
                                "Could not verify group members.",
                                Toast.LENGTH_SHORT).show();
                    }
                },

                error -> {
                    Log.e("EXPENSE", "GET group accounts failed", error);

                    Toast.makeText(this,
                            "Could not check group members.",
                            Toast.LENGTH_SHORT).show();
                }
        ) {
            @Override
            public Map<String, String> getHeaders()
                    throws AuthFailureError {
                return ExpenseManager.this.getHeaders();
            }
        };

        Volley.newRequestQueue(this).add(request);
    }

    //POST: update expenses

    private void postExpense(String receiver, double amount) {

        JSONObject body = new JSONObject();

        try {
            body.put("groupId", groupId);
            body.put("sender", username);
            body.put("receiver", receiver);
            body.put("amount", amount);
        } catch (JSONException e) {
            Log.e("EXPENSE", "POST JSON error", e);
            return;
        }

        String url = baseURL + "group/" + groupId + "/expenses";

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.POST,
                url,
                body,

                response -> {
                    Toast.makeText(this,
                            "Expense added!",
                            Toast.LENGTH_SHORT).show();

                    user_input.setText("");
                    owe_input.setText("");

                    getExpenses();
                    getSummary();
                },

                error -> {
                    Log.e("EXPENSE", "POST failed", error);

                    Toast.makeText(this,
                            "Could not add expense.",
                            Toast.LENGTH_SHORT).show();
                }
        ) {
            @Override
            public Map<String, String> getHeaders()
                    throws AuthFailureError {
                return ExpenseManager.this.getHeaders();
            }
        };

        Volley.newRequestQueue(this).add(request);
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (token != null && groupId != -1) {
            getSummary();
            getExpenses();
        }
    }



}
