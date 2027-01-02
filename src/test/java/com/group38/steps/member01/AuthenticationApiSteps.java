package com.group38.steps.member01;

import com.group38.api.CategoryApi;
import com.group38.support.Config;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.response.Response;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.*;

public class AuthenticationApiSteps {
    private final Map<String, String> account = RegistrationData.valid();
    private Response response;
    private String clientToken;

    private Response post(String action, Map<String, String> body) {
        return given().baseUri(Config.BASE_URL).contentType("application/json")
                .body(body).post("/api/client/public/auth/" + action);
    }

    @When("a guest registers a new client through the API")
    public void register() {
        response = post("register", account);
    }

    private void checkResponse(int status, boolean success, String message) {
        assertEquals(status, response.statusCode(), () -> response.jsonPath().getString("message"));
        assertEquals(Boolean.valueOf(success), response.jsonPath().get("success"));
        assertEquals(message, response.jsonPath().getString("message"));
    }

    @Then("the API creates an active client without signing them in")
    public void created() {
        checkResponse(201, true, "Registration successful. Please log in.");
        var json = response.jsonPath();
        for (String field : new String[]{"username", "fullName", "email"}) {
            assertEquals(account.get(field), json.getString("data." + field));
        }
        assertEquals("CLIENT", json.getString("data.role"));
        assertEquals("ACTIVE", json.getString("data.status"));
        assertTrue(json.getLong("data.id") > 0);
        assertEquals(ZoneOffset.UTC, OffsetDateTime.parse(json.getString("data.registeredAt")).getOffset());
        assertNull(json.get("data.token"));
        assertNull(json.get("token"));
    }

    @When("a guest registers through the API with {word} set to {string}")
    public void invalidRegistration(String field, String value) {
        RegistrationData.setField(account, field, value);
        register();
    }

    @Then("registration returns {int} with {word} error {string}")
    public void rejected(int status, String field, String error) {
        checkResponse(status, false, "Validation failed");
        assertEquals(error, response.jsonPath().getString("errors." + field));
        RegistrationData.verifyAbsent(account, field);
    }

    @When("the {word} requests the client profile")
    public void profile(String role) {
        String token = switch (role) {
            case "guest" -> null;
            case "administrator" -> CategoryApi.adminLogin();
            default -> throw new IllegalArgumentException(role);
        };
        response = CategoryApi.send("GET", "/api/client/me", token, null);
    }

    @Then("the profile is withheld with {int} and {string}")
    public void denied(int status, String message) {
        checkResponse(status, false, message);
        assertNull(response.jsonPath().get("data"));
    }

    @When("a signed-in client logs out through the API")
    public void logout() {
        clientToken = CategoryApi.clientLogin();
        CategoryApi.send("GET", "/api/client/me", clientToken, null).then().statusCode(200);
        response = CategoryApi.send("POST", "/api/client/auth/logout", clientToken, null);
    }

    @Then("logout succeeds and the same token is rejected")
    public void revoked() {
        checkResponse(200, true, "You have been logged out successfully.");
        response = CategoryApi.send("GET", "/api/client/me", clientToken, null);
        denied(401, "Invalid or expired token");
    }

    @Then("the newly registered client can sign in through the API")
    public void signIn() {
        response = post("login", Map.of("username", account.get("username"),
                "password", account.get("password")));
        checkResponse(200, true, "Login successful");
        assertFalse(response.jsonPath().getString("data.token").isBlank());
    }
}
