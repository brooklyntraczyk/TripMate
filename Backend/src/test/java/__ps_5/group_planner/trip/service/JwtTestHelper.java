package __ps_5.group_planner.trip.service;

import __ps_5.group_planner.account.entity.Account;
import __ps_5.group_planner.account.enums.Role;
import __ps_5.group_planner.account.repository.AccountRepository;
import __ps_5.group_planner.account.request.AccountLoginRequest;
import __ps_5.group_planner.account.request.CreateAccountRequest;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.*;

public class JwtTestHelper {
    public static final String DEFAULT_PASSWORD = "Password123!";

    private final AccountRepository accountRepository;
    private final Set<String> guideUsernames;

    public JwtTestHelper(AccountRepository accountRepository, String... guideUsernames) {
        this.accountRepository = accountRepository;
        this.guideUsernames = new HashSet<>(Arrays.asList(guideUsernames));
    }

    public String obtainJwt(String username) throws JSONException {
        return obtainJwt(username, DEFAULT_PASSWORD, guideUsernames.contains(username));
    }

    public String obtainJwtWithRole(String username, Role role) throws JSONException {
        return obtainJwtWithRole(username, DEFAULT_PASSWORD, role);
    }

    public String obtainJwtWithRole(String username, String password, Role role) throws JSONException {
        String token = obtainJwt(username, password, false);
        return ensureRoleAndLogin(username, password, role, token);
    }

    public String obtainJwt(String username, String password, boolean promoteToGuide) throws JSONException {
        AccountLoginRequest loginRequest = buildLoginRequest(username, password);
        String existingToken = extractToken(postLogin(loginRequest));
        if (!existingToken.isEmpty()) {
            return promoteToGuide ? ensureRoleAndLogin(username, password, Role.GUIDE, existingToken) : existingToken;
        }

        CreateAccountRequest registerRequest = new CreateAccountRequest();
        registerRequest.setUsername(username);
        registerRequest.setPassword(password);
        registerRequest.setEmail(username + "@example.com");

        String suffix = String.format("%04d", Math.abs(username.hashCode()) % 10000);
        registerRequest.setPhoneNumber("+1515555" + suffix);

        Response registerResponse = given()
                .contentType(ContentType.JSON)
                .body(registerRequest)
                .when()
                .post("/auth/register");

        assertTrue(
                registerResponse.getStatusCode() == 200 || registerResponse.getStatusCode() == 409,
                "Expected 200 or 409 from /auth/register, got " + registerResponse.getStatusCode()
                        + " with body: " + registerResponse.getBody().asString()
        );

        String registerToken = extractToken(registerResponse);
        if (promoteToGuide) {
            return ensureRoleAndLogin(username, password, Role.GUIDE, registerToken);
        }
        if (!registerToken.isEmpty()) {
            return registerToken;
        }

        String loginToken = extractToken(postLogin(loginRequest));
        assertFalse(loginToken.isEmpty(), "Could not extract JWT token from response");
        return loginToken;
    }

    public Response postLogin(String username, String password) {
        return postLogin(buildLoginRequest(username, password));
    }

    private Response postLogin(AccountLoginRequest loginRequest) {
        return given()
                .contentType(ContentType.JSON)
                .body(loginRequest)
                .when()
                .post("/auth/login");
    }

    private AccountLoginRequest buildLoginRequest(String username, String password) {
        AccountLoginRequest req = new AccountLoginRequest();
        req.setUsername(username);
        req.setPassword(password);
        return req;
    }

    private String ensureRoleAndLogin(String username, String password, Role targetRole, String currentToken)
            throws JSONException {
        Account account = accountRepository.findByUsername(username)
                .orElseThrow(() -> new AssertionError("Account not found: " + username));

        if (account.getRole() != targetRole) {
            account.setRole(targetRole);
            accountRepository.save(account);
        }

        Response refreshedLogin = postLogin(username, password);
        assertEquals(200, refreshedLogin.getStatusCode(),
                "Role-refresh login failed: " + refreshedLogin.getBody().asString());

        String token = extractToken(refreshedLogin);
        return token.isEmpty() ? currentToken : token;
    }

    public String extractToken(Response response) throws JSONException {
        if (response.getStatusCode() != 200) {
            return "";
        }
        JSONObject root = new JSONObject(response.getBody().asString());
        JSONObject data = root.optJSONObject("data");
        if (data == null) {
            return "";
        }
        String token = data.optString("token", "");
        if (token.isEmpty()) {
            token = data.optString("accessToken", data.optString("jwt", ""));
        }
        return token;
    }
}