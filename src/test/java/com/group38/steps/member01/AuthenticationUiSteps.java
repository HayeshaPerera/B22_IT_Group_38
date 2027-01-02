package com.group38.steps.member01;

import com.group38.pages.ClientRegistrationPage;
import com.group38.support.World;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;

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
}
