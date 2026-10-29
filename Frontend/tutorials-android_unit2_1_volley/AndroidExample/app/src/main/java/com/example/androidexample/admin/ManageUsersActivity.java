package com.example.androidexample.admin;

import android.app.AlertDialog;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import android.app.AlertDialog;
import android.content.Intent;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.toolbox.JsonObjectRequest;
import com.example.androidexample.VolleySingleton;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

/** Admin interface for viewing and managing TripMate accounts.
 * @author Brooklyn Traczyk
 */
public class ManageUsersActivity extends AppCompatActivity {
    private static final String URL = "http://coms-3090-044.class.las.iastate.edu:8080/admin/users";
    private final int green = Color.rgb(55, 95, 79);
    private final int cream = Color.rgb(255, 247, 235);
    private final int sage = Color.rgb(150, 170, 160);
    private LinearLayout usersList;
    private TextView statusText;

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density);
    }

    private GradientDrawable rounded(int color) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(dp(14));
        return drawable;
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        if (bold) view.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return view;
    }

    private Button button(String value) {
        Button button = new Button(this);
        button.setText(value);
        button.setTextSize(12);
        button.setTextColor(cream);
        button.setBackgroundTintList(ColorStateList.valueOf(green));
        return button;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(sage);
        root.setPadding(dp(16), dp(20), dp(16), dp(12));

        TextView title = text("Manage Users", 28, Color.WHITE, true);
        title.setGravity(Gravity.CENTER);
        root.addView(title);

        statusText = text("Loading users...", 15, cream, false);
        statusText.setPadding(0, dp(12), 0, dp(12));
        root.addView(statusText);

        ScrollView scroll = new ScrollView(this);
        usersList = new LinearLayout(this);
        usersList.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(usersList);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

        Button refresh = button("REFRESH USERS");
        refresh.setOnClickListener(v -> loadUsers());
        root.addView(refresh);
        Button back = button("BACK TO DASHBOARD");
        back.setOnClickListener(v -> finish());
        root.addView(back);
        setContentView(root);
        loadUsers();
    }

    private Map<String, String> headers() {
        String token = getSharedPreferences("TripMate", MODE_PRIVATE).getString("jwt", "");
        Map<String, String> headers = new HashMap<>();
        headers.put("Authorization", "Bearer " + token);
        return headers;
    }

    private void loadUsers() {
        statusText.setText("Loading users...");
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, URL, null,
                response -> {
                    JSONArray users = extractUsers(response);
                    if (users == null) {
                        statusText.setText("Unexpected user response format. Check Logcat/backend JSON.");
                        return;
                    }
                    showUsers(users);
                },
                error -> statusText.setText("Could not load users: " + errorCode(error))) {
            @Override
            public Map<String, String> getHeaders() { return headers(); }
        };
        VolleySingleton.getInstance(this).addToRequestQueue(request);
    }

    private JSONArray extractUsers(JSONObject response) {
        JSONArray array = response.optJSONArray("data");
        if (array != null) {
            return array;
        }
        array = response.optJSONArray("users");
        if (array != null) {
            return array;
        }
        array = response.optJSONArray("content");
        if (array != null) {
            return array;
        }
        JSONObject data = response.optJSONObject("data");
        if (data != null) {
            array = data.optJSONArray("users");
            if (array == null) {
                array = data.optJSONArray("content");
            }
        }
        return array;
    }

    private void showUsers(JSONArray users) {
        usersList.removeAllViews();
        statusText.setText(users.length() + " users found");
        for (int i = 0; i < users.length(); i++) {
            JSONObject user = users.optJSONObject(i);
            if (user == null) {
                continue;
            }
            long id = user.optLong("id", user.optLong("userId", -1));
            String name = user.optString("username", user.optString("name", "User"));
            String role = user.optString("role", "Unknown");
            String status = user.optString("status", "Unknown");
            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(dp(14), dp(12), dp(14), dp(12));
            card.setBackground(rounded(cream));
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
            params.bottomMargin = dp(12);
            card.addView(text(name + " (ID: " + id + ")", 18, green, true));
            card.addView(text("Role: " + role + "   Status: " + status, 14, Color.DKGRAY, false));

            Button details = button("VIEW DETAILS");
            Button changeRole = button("CHANGE ROLE");
            Button changeStatus = button("CHANGE STATUS");
            Button chat = button("CHAT");
            Button delete = button("DELETE USER");

            boolean validId = id >= 0;
            details.setOnClickListener(v -> loadUserDetails(id));
            changeRole.setOnClickListener(v -> chooseRole(id));
            changeStatus.setOnClickListener(v -> chooseStatus(id));

            chat.setOnClickListener(v -> {
                Intent intent = new Intent(ManageUsersActivity.this, com.example.androidexample.ChatMainActivity.class);

                intent.putExtra("chatUsername", name);
                intent.putExtra("fromAdmin", true);

                startActivity(intent);
            });

            delete.setOnClickListener(v -> confirmDelete(id, name));
            details.setOnClickListener(v -> loadUserDetails(id));
            changeRole.setOnClickListener(v -> chooseRole(id));
            changeStatus.setOnClickListener(v -> chooseStatus(id));
            delete.setOnClickListener(v -> confirmDelete(id, name));

            card.addView(details);
            card.addView(changeRole);
            card.addView(changeStatus);
            card.addView(chat);
            card.addView(delete);
            usersList.addView(card, params);
        }
    }

    private void loadUserDetails(long id) {
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, URL + "/" + id, null,
                response -> {
                    JSONObject detail = response.optJSONObject("data");
                    final JSONObject shownUser = detail == null ? response : detail;
                    new AlertDialog.Builder(this).setTitle("User Details")
                            .setMessage(shownUser.toString()).setPositiveButton("OK", null).show();
                }, error -> showError("Load details", error)) {
            @Override
            public Map<String, String> getHeaders() {
                return headers();
            }
        };
        VolleySingleton.getInstance(this).addToRequestQueue(request);
    }

    private void chooseRole(long id) {
        String[] roles = {"TRAVELER", "GUIDE", "ADMIN"};
        new AlertDialog.Builder(this).setTitle("Change User Role").setItems(roles, (dialog, which) ->
                        confirmPatch(id, "role", roles[which])).setNegativeButton("CANCEL", null).show();
    }

    private void chooseStatus(long id) {
        String[] statuses = {"ACTIVE", "SUSPENDED"};
        new AlertDialog.Builder(this).setTitle("Change Account Status").setItems(statuses, (dialog, which) ->
                        confirmPatch(id, "status", statuses[which])).setNegativeButton("CANCEL", null).show();
    }

    private void confirmPatch(long id, String field, String value) {
        new AlertDialog.Builder(this).setTitle("Confirm Change").setMessage("Change user " + id + " " + field + " to " + value + "?")
                .setPositiveButton("CONFIRM", (dialog, which) -> patchUser(id, field, value))
                .setNegativeButton("CANCEL", null).show();
    }

    private void patchUser(long id, String field, String value) {
        JSONObject body = new JSONObject();
        try {
            body.put(field, value);
        }
        catch (JSONException e) {
            Toast.makeText(this, "Invalid request", Toast.LENGTH_SHORT).show(); return;
        }
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.PATCH, URL + "/" + id + "/" + field, body,
                response -> { Toast.makeText(this, "User updated", Toast.LENGTH_SHORT).show(); loadUsers(); },
                error -> showError("Update user", error)) {
            @Override
            public Map<String, String> getHeaders() { return headers(); }
        };
        VolleySingleton.getInstance(this).addToRequestQueue(request);
    }

    private void confirmDelete(long id, String name) {
        new AlertDialog.Builder(this).setTitle("Delete User").setMessage("Permanently delete " + name + " (ID " + id + ")? This cannot be undone.")
                .setPositiveButton("DELETE", (dialog, which) -> deleteUser(id)).setNegativeButton("CANCEL", null).show();
    }

    private void deleteUser(long id) {

        String url = URL + "/" + id;

        com.android.volley.toolbox.StringRequest request =
                new com.android.volley.toolbox.StringRequest(
                        Request.Method.DELETE,
                        url,
                        response -> {
                            Toast.makeText(this, "User deleted", Toast.LENGTH_SHORT).show();

                            loadUsers();
                        },
                        error -> {
                            int code = errorCode(error);

                            String message = "";

                            if (error.networkResponse != null && error.networkResponse.data != null) {
                                message = new String(error.networkResponse.data, java.nio.charset.StandardCharsets.UTF_8);
                            }

                            android.util.Log.e("ADMIN_DELETE", "HTTP " + code + ": " + message);

                            if (code == 409) {
                                new AlertDialog.Builder(this)
                                        .setTitle("Cannot Delete User")
                                        .setMessage("This user still owns groups, pins, or messages. Suspend the account instead.")
                                        .setPositiveButton("OK", null)
                                        .show();
                            } else {
                                Toast.makeText(this, "Delete failed: HTTP " + code, Toast.LENGTH_LONG).show();
                            }
                        }
                ) {
                    @Override
                    public Map<String, String> getHeaders() {
                        return headers();
                    }
                };

        VolleySingleton.getInstance(this).addToRequestQueue(request);
    }

    private int errorCode(com.android.volley.VolleyError error) {
        return error.networkResponse == null ? -1 : error.networkResponse.statusCode;
    }

    private void showError(String action, com.android.volley.VolleyError error) {
        Toast.makeText(this, action + " failed: " + errorCode(error), Toast.LENGTH_LONG).show();
    }
}
