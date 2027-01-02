package com.group38.steps.M2_225101X;

import com.group38.api.M2_225101X.CategoryApi;
import com.group38.support.M2_225101X.World;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

public class ApiSteps {
    private final World world;

    public ApiSteps(World world) {
        this.world = world;
    }

    @Given("I have an Admin token")
    public void adminToken() {
        world.token = CategoryApi.adminLogin();
    }

    @Given("I have a Client token")
    public void clientToken() {
        world.token = CategoryApi.clientLogin();
    }

    @Given("I have no token")
    public void noToken() {
        world.token = null;
    }

    @When("I send {word} {string}")
    public void send(String method, String path) {
        world.response = CategoryApi.send(method, world.fill(path), world.token, null);
    }

    @When("I send {word} {string} with body:")
    public void sendWithBody(String method, String path, String body) {
        world.response = CategoryApi.send(method, world.fill(path), world.token, world.fill(body));
    }

    @Then("the response status is {int}")
    public void status(int expected) {
        assertEquals(expected, world.response.statusCode(), world.response.asString());
    }

    @Then("the response success is {word}")
    public void success(String expected) {
        assertEquals(Boolean.parseBoolean(expected), world.response.jsonPath().getBoolean("success"));
    }

    @Then("the response field {string} is {string}")
    public void field(String path, String expected) {
        assertEquals(world.fill(expected), world.response.jsonPath().getString(path), world.response.asString());
    }

    @Then("the response field {string} is null")
    public void fieldIsNull(String path) {
        assertNull(world.response.jsonPath().get(path), world.response.asString());
    }

    @Then("the response field {string} is present")
    public void fieldPresent(String path) {
        assertNotNull(world.response.jsonPath().get(path), world.response.asString());
    }

    @Then("the number of categories has not changed")
    public void countUnchanged() {
        assertEquals(world.countBefore, new CategoryApi().count());
    }
}
