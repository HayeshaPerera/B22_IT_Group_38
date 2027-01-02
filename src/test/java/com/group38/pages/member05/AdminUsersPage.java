package com.group38.pages.member05;

import com.group38.pages.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;

import java.util.List;

/** Page Object for the Admin User Management page (/admin/users). */
public class AdminUsersPage extends BasePage {
    private final By table = By.cssSelector("[data-testid='users-table']");
    private final By headers = By.cssSelector("#users-table thead th");
    private final By bodyRows = By.cssSelector("#users-body tr");
    private final By emptyCell = By.cssSelector("[data-testid='users-empty']");
    private final By searchInput = By.cssSelector("[data-testid='user-search']");
    private final By searchButton = By.cssSelector("[data-testid='user-search-button']");
    private final By statusFilter = By.cssSelector("[data-testid='user-status-filter']");
    private final By usernameSortButton = By.cssSelector("th[data-sort='username'] button.sort-link");
    private final By usernameSortHeader = By.cssSelector("th[data-sort='username']");
    private final By pagination = By.cssSelector("[data-testid='pagination']");
    private final By nextPageButton = By.cssSelector("[data-testid='pagination'] button[aria-label='Next page']");
    private final By summary = By.cssSelector("[data-testid='list-summary']");
    private final By confirmDialog = By.cssSelector("[data-testid='confirm-dialog'].show");
    private final By confirmCancelButton = By.cssSelector("[data-testid='confirm-cancel']");
    private final By confirmOkButton = By.cssSelector("[data-testid='confirm-ok']");
    private final By brandTitle = By.cssSelector(".navbar-brand span");

    public AdminUsersPage(WebDriver driver) {
        super(driver);
    }

    public void openUsersPage() {
        open("/admin/users");
        waitForLoaded();
    }

    public void waitForLoaded() {
        visible(table);
        waitFor(d -> {
            List<WebElement> rows = d.findElements(bodyRows);
            if (rows.isEmpty()) {
                return false;
            }
            String text = rows.get(0).getText();
            return !text.contains("Loading");
        });
    }

    public List<String> getHeaderTexts() {
        waitForLoaded();
        return driver.findElements(headers).stream()
                .map(h -> h.getText().trim())
                .toList();
    }

    public String getBrandTitle() {
        return visible(brandTitle).getText().trim();
    }

    public List<String> getDisplayedUsernames() {
        waitForLoaded();
        if (!driver.findElements(emptyCell).isEmpty()) {
            return List.of();
        }
        return driver.findElements(bodyRows).stream()
                .map(r -> r.findElement(By.cssSelector(".user-username")).getText().trim())
                .toList();
    }

    public List<String> getDisplayedEmails() {
        waitForLoaded();
        if (!driver.findElements(emptyCell).isEmpty()) {
            return List.of();
        }
        return driver.findElements(bodyRows).stream()
                .map(r -> r.findElement(By.cssSelector(".user-email")).getText().trim())
                .toList();
    }

    public List<String> getDisplayedStatuses() {
        waitForLoaded();
        if (!driver.findElements(emptyCell).isEmpty()) {
            return List.of();
        }
        return driver.findElements(bodyRows).stream()
                .map(r -> r.findElement(By.cssSelector(".user-status .badge")).getText().trim())
                .toList();
    }

    public String getStatusForUser(String username) {
        return findRowByUsername(username)
                .findElement(By.cssSelector(".user-status .badge"))
                .getText().trim();
    }

    public WebElement findRowByUsername(String username) {
        return waitFor(d -> {
            if (!d.findElements(emptyCell).isEmpty()) {
                return null;
            }
            for (WebElement row : d.findElements(bodyRows)) {
                List<WebElement> cells = row.findElements(By.cssSelector(".user-username"));
                if (!cells.isEmpty() && cells.get(0).getText().trim().equalsIgnoreCase(username)) {
                    return row;
                }
            }
            return null;
        });
    }

    public void search(String keyword) {
        type(searchInput, keyword);
        visible(searchButton).click();
        waitFor(d -> d.getCurrentUrl().contains("search="));
        waitForLoaded();
    }

    public String getSelectedStatusFilter() {
        return new Select(visible(statusFilter)).getFirstSelectedOption().getDomAttribute("value");
    }

    public void filterByStatus(String value) {
        new Select(visible(statusFilter)).selectByValue(value);
        waitFor(d -> {
            if ("ALL".equals(value)) {
                return !d.getCurrentUrl().contains("status=");
            }
            return d.getCurrentUrl().contains("status=" + value);
        });
        waitForLoaded();
    }

    public void sortByUsernameAscending() {
        String ariaBefore = visible(usernameSortHeader).getAttribute("aria-sort");
        visible(usernameSortButton).click();
        waitFor(d -> {
            String ariaAfter = d.findElement(usernameSortHeader).getAttribute("aria-sort");
            return "ascending".equals(ariaAfter) && !ariaAfter.equals(ariaBefore);
        });
        waitForLoaded();
    }

    public boolean isNextPageAvailable() {
        List<WebElement> buttons = driver.findElements(nextPageButton);
        return !buttons.isEmpty() && buttons.get(0).isEnabled();
    }

    public void clickNextPage() {
        String firstBefore = getDisplayedUsernames().isEmpty() ? "" : getDisplayedUsernames().get(0);
        WebElement nextBtn = visible(nextPageButton);
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block: 'center'});", nextBtn);
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", nextBtn);
        waitFor(d -> d.getCurrentUrl().contains("page=2"));
        waitFor(d -> {
            List<String> current = getDisplayedUsernames();
            return !current.isEmpty() && !current.get(0).equals(firstBefore);
        });
    }

    public String getEmptyMessage() {
        return visible(emptyCell).getText().trim();
    }

    public String getSummaryText() {
        return visible(summary).getText().trim();
    }

    public void clickDeactivateAndCancel(String username) {
        WebElement row = findRowByUsername(username);
        row.findElement(By.cssSelector(".btn-deactivate")).click();
        visible(confirmDialog);
        visible(confirmCancelButton).click();
        waitFor(d -> d.findElements(confirmDialog).isEmpty());
        // Wait for the buggy background PATCH + reload (BUG-008) to settle if present
        waitForLoaded();
        try {
            Thread.sleep(600);
        } catch (InterruptedException ignored) {
            Thread.currentThread().interrupt();
        }
        waitForLoaded();
    }

    public boolean isPaginationDisplayed() {
        List<WebElement> els = driver.findElements(pagination);
        return !els.isEmpty() && els.get(0).isDisplayed();
    }
}
