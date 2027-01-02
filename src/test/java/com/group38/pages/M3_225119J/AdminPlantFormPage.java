package com.group38.pages.M3_225119J;

import com.group38.support.M3_225119J.Config;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class AdminPlantFormPage {
    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By formCard = By.id("form-card");
    private final By nameInput = By.cssSelector("[data-testid='plant-name']");
    private final By nameError = By.cssSelector("[data-testid='plant-name-error']");
    private final By categorySelect = By.cssSelector("[data-testid='plant-category']");
    private final By priceInput = By.cssSelector("[data-testid='plant-price']");
    private final By priceError = By.cssSelector("[data-testid='plant-price-error']");
    private final By quantityInput = By.cssSelector("[data-testid='plant-quantity']");
    private final By saveButton = By.cssSelector("[data-testid='plant-save']");
    private final By notFoundMessage = By.cssSelector("[data-testid='plant-not-found']");

    public AdminPlantFormPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public void openEditPage(int plantId) {
        driver.get(Config.baseUrl() + "/admin/plants/edit/" + plantId);
    }

    public void waitForFormVisible() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(formCard));
        wait.until(ExpectedConditions.visibilityOfElementLocated(nameInput));
    }

    public void enterName(String name) {
        WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(nameInput));
        el.clear();
        if (name != null && !name.isEmpty()) {
            el.sendKeys(name);
        }
    }

    public void selectCategoryByVisibleText(String subCategoryName) {
        wait.until(d -> new Select(d.findElement(categorySelect)).getOptions().stream()
                .anyMatch(o -> o.getText().trim().equals(subCategoryName)));
        new Select(driver.findElement(categorySelect)).selectByVisibleText(subCategoryName);
    }

    public void enterPrice(String price) {
        WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(priceInput));
        el.clear();
        if (price != null && !price.isEmpty()) {
            el.sendKeys(price);
        }
    }

    public void enterQuantity(String quantity) {
        WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(quantityInput));
        el.clear();
        if (quantity != null && !quantity.isEmpty()) {
            el.sendKeys(quantity);
        }
    }

    public void clickSave() {
        wait.until(ExpectedConditions.elementToBeClickable(saveButton)).click();
    }

    public String getNameError() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(nameError)).getText().trim();
    }

    public String getPriceError() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(priceError)).getText().trim();
    }

    public String getNotFoundMessage() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(notFoundMessage)).getText().trim();
    }
}
