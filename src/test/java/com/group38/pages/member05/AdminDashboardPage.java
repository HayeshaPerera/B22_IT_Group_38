package com.group38.pages.member05;

import com.group38.pages.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/** Page Object for the Admin Dashboard (/admin/dashboard). */
public class AdminDashboardPage extends BasePage {
    private final By pageTitle = By.cssSelector("[data-testid='page-title']");
    private final By brandTitle = By.cssSelector(".navbar-brand span");
    private final By mainCategories = By.cssSelector("[data-testid='dashboard-main-categories']");
    private final By subCategories = By.cssSelector("[data-testid='dashboard-sub-categories']");
    private final By totalPlants = By.cssSelector("[data-testid='dashboard-total-plants']");
    private final By lowStock = By.cssSelector("[data-testid='dashboard-low-stock']");
    private final By totalSales = By.cssSelector("[data-testid='dashboard-total-sales']");
    private final By totalRevenue = By.cssSelector("[data-testid='dashboard-total-revenue']");
    private final By totalUsers = By.cssSelector("[data-testid='dashboard-total-users']");
    private final By activeUsers = By.cssSelector("[data-testid='dashboard-active-users']");
    private final By inactiveUsers = By.cssSelector("[data-testid='dashboard-inactive-users']");
    private final By viewUsersLink = By.cssSelector("[data-testid='dashboard-link-users']");

    public AdminDashboardPage(WebDriver driver) {
        super(driver);
    }

    public void openDashboard() {
        open("/admin/dashboard");
        waitForLoaded();
    }

    public void waitForLoaded() {
        waitForUrl("/admin/dashboard");
        waitFor(d -> {
            String title = visible(pageTitle).getText().trim();
            String totalU = visible(totalUsers).getText().trim();
            return title.equals("Dashboard") && !totalU.equals("…") && !totalU.isEmpty();
        });
    }

    public String getPageTitle() {
        return visible(pageTitle).getText().trim();
    }

    public String getBrandTitle() {
        return visible(brandTitle).getText().trim();
    }

    public int getMainCategoriesCount() {
        return parseInt(visible(mainCategories).getText());
    }

    public int getSubCategoriesCount() {
        return parseInt(visible(subCategories).getText());
    }

    public int getTotalPlantsCount() {
        return parseInt(visible(totalPlants).getText());
    }

    public int getLowStockCount() {
        return parseInt(visible(lowStock).getText());
    }

    public int getTotalSalesCount() {
        return parseInt(visible(totalSales).getText());
    }

    public String getTotalRevenueText() {
        return visible(totalRevenue).getText().trim().replace(",", "");
    }

    public int getTotalUsersCount() {
        return parseInt(visible(totalUsers).getText());
    }

    public int getActiveUsersCount() {
        return parseInt(visible(activeUsers).getText());
    }

    public int getInactiveUsersCount() {
        return parseInt(visible(inactiveUsers).getText());
    }

    public String getViewUsersHref() {
        return visible(viewUsersLink).getDomAttribute("href");
    }

    public void clickViewUsers() {
        visible(viewUsersLink).click();
        waitFor(d -> !d.getCurrentUrl().endsWith("/admin/dashboard"));
    }

    private int parseInt(String text) {
        return Integer.parseInt(text.trim().replace(",", ""));
    }
}
