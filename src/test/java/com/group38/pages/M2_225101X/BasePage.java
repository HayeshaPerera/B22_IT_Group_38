package com.group38.pages.M2_225101X;

import com.group38.support.M2_225101X.Config;
import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/** Helpers every page uses. We use explicit waits, never Thread.sleep. */
public class BasePage {
    protected final WebDriver driver;

    public BasePage(WebDriver driver) {
        this.driver = driver;
    }

    public void open(String path) {
        driver.get(Config.BASE_URL + path);
    }

    public <T> T waitFor(ExpectedCondition<T> condition) {
        return new WebDriverWait(driver, Duration.ofSeconds(10))
                .ignoring(StaleElementReferenceException.class)
                .until(condition);
    }

    /** First VISIBLE element matching the locator. */
    protected WebElement visible(By locator) {
        return waitFor(d -> d.findElements(locator).stream().filter(WebElement::isDisplayed)
                .findFirst().orElse(null));
    }

    protected void type(By locator, String text) {
        WebElement box = visible(locator);
        box.clear();
        box.sendKeys(text);
    }

    protected static By button(String text) {
        return By.xpath("//button[normalize-space()='" + text + "'] | //a[normalize-space()='" + text + "']"
                + " | //input[@value='" + text + "']");
    }

    public String pageText() {
        return driver.findElement(By.tagName("body")).getText();
    }

    public void waitForText(String text) {
        waitFor(d -> pageText().contains(text));
    }

    public void waitForUrl(String part) {
        waitFor(d -> d.getCurrentUrl().contains(part));
    }
}
