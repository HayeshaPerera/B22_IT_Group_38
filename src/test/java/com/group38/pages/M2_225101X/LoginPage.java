package com.group38.pages.M2_225101X;

import com.group38.support.M2_225101X.Config;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class LoginPage extends BasePage {
    private final By username = By.cssSelector("#username, input[name='username'], input[type='text']");
    private final By password = By.cssSelector("input[type='password']");
    private final By submit = By.cssSelector("button[type='submit']");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public void loginAsAdmin() {
        open("/admin/login");
        type(username, Config.ADMIN_USER);
        type(password, Config.ADMIN_PASSWORD);
        visible(submit).click();
        waitFor(d -> !d.getCurrentUrl().contains("/login"));
    }
}
