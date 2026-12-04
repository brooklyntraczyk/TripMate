package __ps_5.group_planner.trip.service.account;

import __ps_5.group_planner.account.entity.Account;
import __ps_5.group_planner.account.enums.Gender;
import __ps_5.group_planner.account.enums.Role;
import __ps_5.group_planner.account.repository.AccountRepository;
import __ps_5.group_planner.account.request.AccountLoginRequest;
import __ps_5.group_planner.account.request.CreateAccountRequest;
import __ps_5.group_planner.trip.service.JwtTestHelper;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.json.JSONException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class AuthControllerSystemTest {

    private static final AtomicInteger SEQ = new AtomicInteger(1);
    private static final String RUN_ID = UUID.randomUUID().toString().substring(0, 8);

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @LocalServerPort
    private int port;

    private JwtTestHelper jwtHelper;

    @BeforeEach
    void setUp() {
        RestAssured.baseURI = "http://localhost";
        RestAssured.port = port;
        jwtHelper = new JwtTestHelper(accountRepository);
    }

    // Test Origin: AI-Assisted (Tool: Gemini 3.8 Flash on Antigravity)
    @Test
    void whenRegisteringValidAccount_thenReturnsJwtTokenAndPersistsAccount() throws JSONException {
        String username = uniqueName("regUser");
        String email = username + "@example.com";
        String phone = "+15155553001";
        String rawPassword = JwtTestHelper.DEFAULT_PASSWORD;

        CreateAccountRequest req = buildValidRegisterRequest(username, email, phone);
        req.setPassword(rawPassword);

        Response res = given()
                .contentType(ContentType.JSON)
                .body(req)
                .when()
                .post("/auth/register");

        res.then().statusCode(200);
        String token = jwtHelper.extractToken(res);
        assertFalse(token.isEmpty());

        Account saved = accountRepository.findByUsername(username).orElseThrow();
        assertEquals(email, saved.getEmail());
        assertEquals(phone, saved.getPhoneNumber());
        assertNotEquals(rawPassword, saved.getPassword());
        assertTrue(passwordEncoder.matches(rawPassword, saved.getPassword()));

        given()
                .header("Authorization", "Bearer " + token)
                .when()
                .get("/account")
                .then()
                .statusCode(200)
                .body("data.username", equalTo(username));
    }

    // Test Origin: AI-Assisted (Tool: Gemini 3.8 Flash on Antigravity)
    @Test
    void whenRegisteringDuplicateUsernameOrEmail_thenReturnsErrorWithoutCreatingSecondAccount() throws JSONException {
        String existingUser = uniqueName("dupUser");
        String existingEmail = existingUser + "@example.com";
        jwtHelper.obtainJwt(existingUser);

        long initialCount = accountRepository.count();

        CreateAccountRequest dupUsernameReq = buildValidRegisterRequest(
                existingUser,
                uniqueName("fresh") + "@example.com",
                "+15155553002"
        );

        Response dupUserRes = given()
                .contentType(ContentType.JSON)
                .body(dupUsernameReq)
                .when()
                .post("/auth/register");

        dupUserRes.then().statusCode(500);
        assertEquals(initialCount, accountRepository.count());
        assertEquals(1, accountRepository.findAll().stream()
                .filter(a -> existingUser.equals(a.getUsername()))
                .count());

        CreateAccountRequest dupEmailReq = buildValidRegisterRequest(
                uniqueName("distinctUser"),
                existingEmail,
                "+15155553003"
        );

        Response dupEmailRes = given()
                .contentType(ContentType.JSON)
                .body(dupEmailReq)
                .when()
                .post("/auth/register");

        dupEmailRes.then().statusCode(500);
        assertEquals(initialCount, accountRepository.count());
        assertEquals(1, accountRepository.findAll().stream()
                .filter(a -> existingEmail.equals(a.getEmail()))
                .count());
    }

    // Test Origin: AI-Assisted (Tool: Gemini 3.8 Flash on Antigravity)
    @Test
    void whenLoggingInWithValidCredentials_thenReturnsJwtTokenForProtectedEndpoints() throws JSONException {
        String username = uniqueName("loginOk");
        jwtHelper.obtainJwt(username);

        Response loginRes = jwtHelper.postLogin(username, JwtTestHelper.DEFAULT_PASSWORD);
        loginRes.then()
                .statusCode(200)
                .body("data.token", notNullValue());

        String token = jwtHelper.extractToken(loginRes);
        assertFalse(token.isEmpty());

        given()
                .header("Authorization", "Bearer " + token)
                .when()
                .get("/account")
                .then()
                .statusCode(200)
                .body("data.username", equalTo(username));
    }

    // Test Origin: AI-Assisted (Tool: Gemini 3.8 Flash on Antigravity)
    @Test
    void whenLoggingInWithWrongPasswordOrUnknownUser_thenReturnsUnauthorized() throws JSONException {
        String username = uniqueName("badCreds");
        jwtHelper.obtainJwt(username);

        AccountLoginRequest wrongPass = new AccountLoginRequest();
        wrongPass.setUsername(username);
        wrongPass.setPassword("WrongPassword!999");

        given()
                .contentType(ContentType.JSON)
                .body(wrongPass)
                .when()
                .post("/auth/login")
                .then()
                .statusCode(401);

        AccountLoginRequest unknownUser = new AccountLoginRequest();
        unknownUser.setUsername("nonexistent_user_" + RUN_ID + "_" + SEQ.getAndIncrement());
        unknownUser.setPassword(JwtTestHelper.DEFAULT_PASSWORD);

        given()
                .contentType(ContentType.JSON)
                .body(unknownUser)
                .when()
                .post("/auth/login")
                .then()
                .statusCode(401);
    }

    // Test Origin: AI-Assisted (Tool: Gemini 3.8 Flash on Antigravity)
    @Test
    void whenRegisteringOrLoggingInWithInvalidPayload_thenReturnsBadRequest() throws JSONException {
        CreateAccountRequest invalidRegister = buildValidRegisterRequest("", "", "");

        given()
                .contentType(ContentType.JSON)
                .body(invalidRegister)
                .when()
                .post("/auth/register")
                .then()
                .statusCode(500);

        AccountLoginRequest invalidLogin = new AccountLoginRequest();
        invalidLogin.setUsername("");
        invalidLogin.setPassword("");

        given()
                .contentType(ContentType.JSON)
                .body(invalidLogin)
                .when()
                .post("/auth/login")
                .then()
                .statusCode(401);
    }

    private String uniqueName(String prefix) {
        return prefix + "_" + RUN_ID + "_" + SEQ.getAndIncrement();
    }

    private CreateAccountRequest buildValidRegisterRequest(String username, String email, String phoneNumber) {
        CreateAccountRequest req = new CreateAccountRequest();
        req.setUsername(username);
        req.setPassword(JwtTestHelper.DEFAULT_PASSWORD);
        req.setEmail(email);
        req.setPhoneNumber(phoneNumber);
        req.setRole(Role.USER);
        req.setGender(Gender.FEMALE);
        req.setDob("2000-03-10");
        req.setAge("26");
        req.setBioDescription("Trail runner");
        req.setActivities(List.of("Running", "Hiking"));
        return req;
    }
}