package com.group38.pages.M2_225101X;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;

import java.util.List;

/** The Add Category and Edit Category pages. */
public class CategoryFormPage extends BasePage {
    // If a test cannot find an element: press F12 in Chrome, inspect it and change the locator here.
    private final By name = By.cssSelector("#name, input[name='name'], form input[type='text']");
    private final By parent = By.cssSelector("#parentId, select[name='parentId'], form select");

    public CategoryFormPage(WebDriver driver) {
        super(driver);
    }

    public void enterName(String value) {
        type(name, value);
    }

    /** Waits until the Edit page has filled in the current name. */
    public void waitForName(String current) {
        waitFor(d -> current.equals(visible(name).getDomProperty("value")));
    }

    public void selectParent(String parentName) {
        waitFor(d -> parentOptions().contains(parentName));
        new Select(visible(parent)).selectByVisibleText(parentName);
    }

    public List<String> parentOptions() {
        return new Select(visible(parent)).getOptions().stream()
                .map(WebElement::getText).map(String::trim).toList();
    }

    public void save() {
        visible(button("Save")).click();
    }
}
