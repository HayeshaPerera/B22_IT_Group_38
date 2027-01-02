package com.group38.steps.member01;

import com.group38.pages.ClientRegistrationPage;
import com.group38.support.Config;
import com.group38.support.World;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

import org.openqa.selenium.support.Color;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class AuthenticationUiSteps {
    private final ClientRegistrationPage page;
    private final Map<String, String> account = RegistrationData.valid();

    public AuthenticationUiSteps(World world) {
        page = new ClientRegistrationPage(world.driver);
    }

    @Given("a guest opens client registration")
    public void open() {
        page.openRegistration();
    }

    @Then("all five fields are visible and both passwords are masked")
    public void fields() {
        page.fill(account);
        account.forEach((name, value) -> assertEquals(value, page.input(name).getDomProperty("value"), name));
        assertEquals("password", page.input("password").getDomProperty("type"));
        assertEquals("password", page.input("confirmPassword").getDomProperty("type"));
    }

    @When("the guest submits valid client details")
    public void submit() {
        page.fill(account);
        page.register();
    }

    @Then("the guest sees registration confirmation on the login page")
    public void confirmation() {
        page.awaitPath("/client/login");
        assertEquals("Registration successful. Please log in.", page.notice());
        assertFalse(page.hasSession());
    }

    @When("the guest submits the form with {word} set to {string}")
    public void invalid(String field, String value) {
        RegistrationData.setField(account, field, value);
        submit();
    }

    @Then("a red {word} error reads {string} on the registration form")
    public void error(String field, String message) {
        var error = page.errorFor(field);
        assertEquals(message, error.getText());
        var color = Color.fromString(error.getCssValue("color")).getColor();
        assertTrue(color.getRed() > color.getGreen() && color.getRed() > color.getBlue(),
                "Expected red feedback, found " + color);
        assertTrue(error.getRect().getY() >= page.input(field).getRect().getY()
                + page.input(field).getRect().getHeight(), "Feedback should be below the field");
        page.awaitPath("/client/register");
        RegistrationData.verifyAbsent(account, field);
    }

    @Given("the seeded client is signed in on the catalog")
    public void login() {
        page.signIn(Config.CLIENT_USER, Config.CLIENT_PASSWORD);
    }

    @When("the client opens registration directly")
    public void revisit() {
        page.openRegistration();
    }

    @Then("the catalog replaces the registration form")
    public void redirected() {
        page.awaitPath("/client/plants");
        assertFalse(page.registrationDisplayed());
        assertTrue(page.hasSession());
    }

    @When("the client selects Logout in the header")
    public void logout() {
        page.logout();
    }

    @Then("the catalog confirms logout and shows guest links")
    public void guest() {
        page.awaitPath("/client/plants");
        assertEquals("You have been logged out successfully.", page.notice());
        assertTrue(page.guestHeader());
        assertFalse(page.hasSession());
    }
}
