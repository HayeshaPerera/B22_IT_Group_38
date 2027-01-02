package com.group38.pages.M3_225119J;

import com.group38.support.M3_225119J.Config;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

public class AdminPlantsListPage {
    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By addPlantButton = By.cssSelector("[data-testid='add-plant']");
    private final By searchInput = By.cssSelector("[data-testid='plant-search']");
    private final By searchButton = By.cssSelector("[data-testid='plant-search-button']");
    private final By categoryFilter = By.cssSelector("[data-testid='plant-category-filter']");
    private final By pageAlertText = By.cssSelector("[data-testid='page-alert'] .alert-text");
    private final By tableRows = By.cssSelector("#plants-body tr");
    private final By emptyRow = By.cssSelector("[data-testid='plants-empty']");
    private final By priceSortHeader = By.cssSelector("th[data-sort='price']");
    private final By confirmDialog = By.cssSelector("[data-testid='confirm-dialog'].show");
    private final By confirmOkButton = By.cssSelector("[data-testid='confirm-ok']");
    private final By paginationNav = By.cssSelector("[data-testid='pagination']");

    public AdminPlantsListPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public void open() {
        driver.get(Config.baseUrl() + "/admin/plants");
        waitForTableLoaded();
    }

    public void waitForTableLoaded() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("[data-testid='plants-table']")));
        wait.until(d -> {
            List<WebElement> rows = d.findElements(tableRows);
            if (rows.isEmpty()) return false;
            String text = rows.get(0).getText();
            return !text.contains("Loading");
        });
    }

    public void clickAddPlant() {
        wait.until(ExpectedConditions.elementToBeClickable(addPlantButton)).click();
        wait.until(ExpectedConditions.urlContains("/admin/plants/add"));
    }

    public void searchByName(String text) {
        WebElement input = wait.until(ExpectedConditions.visibilityOfElementLocated(searchInput));
        input.clear();
        input.sendKeys(text);
        driver.findElement(searchButton).click();
        sleepShort();
        waitForTableLoaded();
    }

    public void selectCategoryByVisibleText(String label) {
        wait.until(d -> new Select(d.findElement(categoryFilter)).getOptions().stream()
                .anyMatch(o -> o.getText().trim().equals(label)));
        new Select(driver.findElement(categoryFilter)).selectByVisibleText(label);
        sleepShort();
        waitForTableLoaded();
    }

    public void clickSortByPrice() {
        WebElement header = wait.until(ExpectedConditions.visibilityOfElementLocated(priceSortHeader));
        String beforeDir = header.getAttribute("aria-sort");
        WebElement sortBtn = wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("th[data-sort='price'] button.sort-link")));
        sortBtn.click();
        wait.until(d -> {
            String afterDir = d.findElement(priceSortHeader).getAttribute("aria-sort");
            return afterDir != null && !afterDir.equals(beforeDir);
        });
        sleepMs(700);
        waitForTableLoaded();
    }

    public List<WebElement> getPlantRows() {
        waitForTableLoaded();
        if (!driver.findElements(emptyRow).isEmpty()) {
            return List.of();
        }
        return driver.findElements(tableRows);
    }

    public WebElement findRowByPlantName(String plantName) {
        for (WebElement row : getPlantRows()) {
            List<WebElement> names = row.findElements(By.cssSelector(".plant-name"));
            if (!names.isEmpty() && names.get(0).getText().trim().equals(plantName)) {
                return row;
            }
        }
        return null;
    }

    public List<String> getVisiblePlantNames() {
        List<String> names = new ArrayList<>();
        for (WebElement row : getPlantRows()) {
            List<WebElement> cell = row.findElements(By.cssSelector(".plant-name"));
            if (!cell.isEmpty()) {
                names.add(cell.get(0).getText().trim());
            }
        }
        return names;
    }

    public List<Double> getVisiblePlantPrices() {
        List<Double> prices = new ArrayList<>();
        for (WebElement row : getPlantRows()) {
            List<WebElement> cell = row.findElements(By.cssSelector(".plant-price"));
            if (!cell.isEmpty()) {
                String raw = cell.get(0).getText().trim().replace(",", "");
                prices.add(Double.parseDouble(raw));
            }
        }
        return prices;
    }

    public String getRowPriceText(WebElement row) {
        return row.findElement(By.cssSelector(".plant-price")).getText().trim();
    }

    public String getRowQuantityText(WebElement row) {
        return row.findElement(By.cssSelector(".quantity-value")).getText().trim();
    }

    public String getRowCategoryText(WebElement row) {
        return row.findElement(By.cssSelector(".plant-category")).getText().trim();
    }

    public boolean rowHasLowBadge(WebElement row) {
        return !row.findElements(By.cssSelector(".badge-low")).isEmpty();
    }

    public void clickEditOnRow(WebElement row) {
        row.findElement(By.cssSelector(".btn-edit")).click();
        wait.until(ExpectedConditions.urlContains("/admin/plants/edit/"));
    }

    public void clickDeleteAndConfirm(WebElement row) {
        WebElement deleteBtn = row.findElement(By.cssSelector(".btn-delete"));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", deleteBtn);
        deleteBtn.click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(confirmDialog));
        sleepMs(350); // let Bootstrap fade-in transition complete
        WebElement okBtn = wait.until(ExpectedConditions.elementToBeClickable(confirmOkButton));
        okBtn.click();
        wait.until(ExpectedConditions.invisibilityOfElementLocated(confirmDialog));
        wait.until(ExpectedConditions.visibilityOfElementLocated(pageAlertText));
        waitForTableLoaded();
    }

    public String getAlertMessage() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(pageAlertText)).getText().trim();
    }

    public String getEmptyTableMessage() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(emptyRow)).getText().trim();
    }

    public void goToPage(int pageNumber) {
        WebElement nav = wait.until(ExpectedConditions.visibilityOfElementLocated(paginationNav));
        WebElement pageBtn = nav.findElement(By.xpath(".//button[normalize-space()='" + pageNumber + "'] | .//a[normalize-space()='" + pageNumber + "']"));
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", pageBtn);
        sleepMs(250);
        wait.until(ExpectedConditions.elementToBeClickable(pageBtn)).click();
        sleepMs(700);
        waitForTableLoaded();
    }

    private void sleepShort() {
        sleepMs(400);
    }

    private void sleepMs(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException ignored) {
            Thread.currentThread().interrupt();
        }
    }
}
