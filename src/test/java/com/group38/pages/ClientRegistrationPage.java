package com.group38.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.net.URI;
import java.util.Map;

public class ClientRegistrationPage extends BasePage {
    public ClientRegistrationPage(WebDriver driver) {
        super(driver);
    }

    public void openRegistration() {
        open("/client/register");
    }

    public void fill(Map<String, String> fields) {
        fields.forEach((name, value) -> type(By.id(name), value));
    }

    public void register() {
        WebElement submit = visible(By.id("register-submit"));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center', behavior:'instant'})", submit);
        submit.click();
    }

    public WebElement input(String field) {
        return visible(By.id(field));
    }

    public void awaitPath(String path) {
        waitFor(d -> URI.create(d.getCurrentUrl()).getPath().equals(path));
    }

    public String notice() {
        return visible(By.cssSelector("#page-alert .alert")).getText().trim();
    }

    public boolean hasSession() {
        return (boolean) ((JavascriptExecutor) driver).executeScript(
                "return localStorage.getItem('qa.client.session') !== null");
    }

    public WebElement errorFor(String field) {
        return visible(By.id(field + "-error"));
    }
}
