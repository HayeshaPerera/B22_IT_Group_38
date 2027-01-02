package com.group38.pages.M3_225119J;

import com.group38.support.M3_225119J.Config;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class AdminLoginPage {
    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By usernameInput = By.cssSelector("[data-testid='login-username']");
    private final By passwordInput = By.cssSelector("[data-testid='login-password']");
    private final By submitButton = By.cssSelector("[data-testid='login-submit']");

    public AdminLoginPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public void loginAsAdmin() {
        driver.get(Config.baseUrl() + "/admin/login");
        wait.until(ExpectedConditions.visibilityOfElementLocated(usernameInput)).clear();
        driver.findElement(usernameInput).sendKeys(Config.adminUsername());
        driver.findElement(passwordInput).clear();
        driver.findElement(passwordInput).sendKeys(Config.adminPassword());
        driver.findElement(submitButton).click();
        wait.until(ExpectedConditions.urlContains("/admin/dashboard"));
    }
}
