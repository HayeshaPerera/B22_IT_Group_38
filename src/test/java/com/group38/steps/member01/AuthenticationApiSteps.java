package com.group38.steps.member01;

import com.group38.support.Config;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.response.Response;

import java.time.Instant;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.junit.jupiter.api.Assertions.*;

public class AuthenticationApiSteps {
    private final Map<String, String> account = RegistrationData.valid();
    private Response response;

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
        assertEquals(success, response.jsonPath().getBoolean("success"));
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
        Instant.parse(json.getString("data.registeredAt"));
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
}
