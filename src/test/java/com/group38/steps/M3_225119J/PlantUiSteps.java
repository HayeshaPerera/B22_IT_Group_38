package com.group38.steps.M3_225119J;

import com.group38.api.M3_225119J.ApiHelper;
import com.group38.pages.M3_225119J.AdminLoginPage;
import com.group38.pages.M3_225119J.AdminPlantFormPage;
import com.group38.pages.M3_225119J.AdminPlantsListPage;
import com.group38.support.M3_225119J.DriverManager;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import static org.junit.jupiter.api.Assertions.*;

public class PlantUiSteps {

    private WebDriver driver;
    private AdminLoginPage loginPage;
    private AdminPlantsListPage listPage;
    private AdminPlantFormPage formPage;

    private int mainCatId;
    private String mainCatName;
    private int subCatId;
    private String subCatName;

    private String testPlantName;
    private String subCat1PlantName;
    private String subCat2PlantName;
    private String otherMainCatPlantName;
    private String uniqueSearchPrefix;

    private String suffix() {
        return String.valueOf(ThreadLocalRandom.current().nextInt(1000, 9999));
    }

    private void ensureUiCategory() {
        if (subCatId == 0) {
            String s = suffix();
            mainCatName = "UIMain" + s;
            subCatName = "UISub" + s;
            mainCatId = ApiHelper.createMainCategory(mainCatName);
            subCatId = ApiHelper.createSubCategory(subCatName, mainCatId);
        }
    }

    @Given("admin is logged into the Admin Web App")
    public void adminIsLoggedIntoTheAdminWebApp() {
        driver = DriverManager.getDriver();
        loginPage = new AdminLoginPage(driver);
        listPage = new AdminPlantsListPage(driver);
        formPage = new AdminPlantFormPage(driver);
        loginPage.loginAsAdmin();
    }

    @Given("a UI test sub-category exists")
    public void aUiTestSubCategoryExists() {
        ensureUiCategory();
    }

    @Given("3 UI test plants exist including one with price 25.00")
    public void threeUiTestPlantsExistIncludingOneWithPrice25() {
        ensureUiCategory();
        String s = suffix();
        testPlantName = "Price25Pl" + s;
        ApiHelper.createPlant(testPlantName, subCatId, 25.00, 10);
        ApiHelper.createPlant("ListPlA" + s, subCatId, 15.50, 7);
        ApiHelper.createPlant("ListPlB" + s, subCatId, 40.00, 12);
    }

    @Given("a UI test plant with prefix {string} and quantity {int} exists")
    public void aUiTestPlantWithPrefixAndQuantityExists(String prefix, int quantity) {
        ensureUiCategory();
        testPlantName = prefix + " " + suffix();
        ApiHelper.createPlant(testPlantName, subCatId, 20.00, quantity);
    }

    @Given("a UI test main category with two sub-categories and plants exists alongside another main category plant")
    public void aUiTestMainCategoryWithTwoSubCategoriesAndPlantsExists() {
        String s = suffix();
        mainCatName = "Indoor" + s;
        mainCatId = ApiHelper.createMainCategory(mainCatName);
        int sub1 = ApiHelper.createSubCategory("Ferns" + s, mainCatId);
        int sub2 = ApiHelper.createSubCategory("Cacti" + s, mainCatId);

        subCat1PlantName = "Sub1Pl" + s;
        subCat2PlantName = "Sub2Pl" + s;
        ApiHelper.createPlant(subCat1PlantName, sub1, 15.00, 6);
        ApiHelper.createPlant(subCat2PlantName, sub2, 22.00, 8);

        int otherMain = ApiHelper.createMainCategory("Outdr" + s);
        int otherSub = ApiHelper.createSubCategory("Trees" + s, otherMain);
        otherMainCatPlantName = "OtherPl" + s;
        ApiHelper.createPlant(otherMainCatPlantName, otherSub, 30.00, 9);
    }

    @Given("3 UI test plants exist with different prices {double}, {double}, and {double}")
    public void threeUiTestPlantsExistWithDifferentPrices(double p1, double p2, double p3) {
        ensureUiCategory();
        String s = suffix();
        ApiHelper.createPlant("SortA" + s, subCatId, p1, 6);
        ApiHelper.createPlant("SortB" + s, subCatId, p2, 6);
        ApiHelper.createPlant("SortC" + s, subCatId, p3, 6);
    }

    @Given("a UI test plant with sales records exists")
    public void aUiTestPlantWithSalesRecordsExists() {
        ensureUiCategory();
        testPlantName = "SoldPl" + suffix();
        int plantId = ApiHelper.createPlant(testPlantName, subCatId, 30.00, 10);
        ApiHelper.createSale(plantId, 1);
    }

    @Given("12 UI test plants exist under a unique search prefix")
    public void twelveUiTestPlantsExistUnderAUniqueSearchPrefix() {
        ensureUiCategory();
        uniqueSearchPrefix = "UiPg" + suffix();
        for (int i = 1; i <= 12; i++) {
            String name = String.format("%s-%02d", uniqueSearchPrefix, i);
            ApiHelper.createPlant(name, subCatId, 10.00 + i, 10);
        }
    }

    @When("admin opens the Admin Plants page and searches for the price 25 plant")
    public void adminOpensTheAdminPlantsPageAndSearchesForThePrice25Plant() {
        listPage.open();
        listPage.searchByName(testPlantName);
    }

    @When("admin opens the Admin Plants page and searches for that UI test plant")
    public void adminOpensTheAdminPlantsPageAndSearchesForThatUiTestPlant() {
        listPage.open();
        listPage.searchByName(testPlantName);
    }

    @When("admin opens the Admin Plants page and searches for {string}")
    public void adminOpensTheAdminPlantsPageAndSearchesFor(String text) {
        listPage.open();
        listPage.searchByName(text);
    }

    @When("admin opens the Admin Plants page and filters by the test main category")
    public void adminOpensTheAdminPlantsPageAndFiltersByTheTestMainCategory() {
        listPage.open();
        listPage.selectCategoryByVisibleText("All " + mainCatName);
    }

    @When("admin opens the Admin Plants page and sorts by Price ascending")
    public void adminOpensTheAdminPlantsPageAndSortsByPriceAscending() {
        listPage.open();
        listPage.clickSortByPrice();
    }

    @When("admin sorts by Price descending")
    public void adminSortsByPriceDescending() {
        listPage.clickSortByPrice();
    }

    @When("admin adds a new plant via UI with prefix {string}, price {string}, and quantity {string}")
    public void adminAddsANewPlantViaUi(String prefix, String price, String quantity) {
        testPlantName = prefix + " " + suffix();
        listPage.open();
        listPage.clickAddPlant();
        formPage.waitForFormVisible();
        formPage.enterName(testPlantName);
        formPage.selectCategoryByVisibleText(subCatName);
        formPage.enterPrice(price);
        formPage.enterQuantity(quantity);
        formPage.clickSave();
    }

    @When("admin submits the Add Plant form with empty name, price {string}, and quantity {string}")
    public void adminSubmitsAddPlantFormWithEmptyName(String price, String quantity) {
        listPage.open();
        listPage.clickAddPlant();
        formPage.waitForFormVisible();
        formPage.enterName("");
        formPage.selectCategoryByVisibleText(subCatName);
        formPage.enterPrice(price);
        formPage.enterQuantity(quantity);
        formPage.clickSave();
    }

    @When("admin submits the Add Plant form with valid name, price {string}, and quantity {string}")
    public void adminSubmitsAddPlantFormWithValidName(String price, String quantity) {
        testPlantName = "FormPl" + suffix();
        listPage.open();
        listPage.clickAddPlant();
        formPage.waitForFormVisible();
        formPage.enterName(testPlantName);
        formPage.selectCategoryByVisibleText(subCatName);
        formPage.enterPrice(price);
        formPage.enterQuantity(quantity);
        formPage.clickSave();
    }

    @When("admin submits the Add Plant form with the same plant name in uppercase, price {string}, and quantity {string}")
    public void adminSubmitsAddPlantFormWithDuplicateNameInUppercase(String price, String quantity) {
        listPage.open();
        listPage.clickAddPlant();
        formPage.waitForFormVisible();
        formPage.enterName(testPlantName.toUpperCase());
        formPage.selectCategoryByVisibleText(subCatName);
        formPage.enterPrice(price);
        formPage.enterQuantity(quantity);
        formPage.clickSave();
    }

    @When("admin edits that UI test plant to price {string} and quantity {string}")
    public void adminEditsThatUiTestPlant(String newPrice, String newQuantity) {
        listPage.open();
        listPage.searchByName(testPlantName);
        WebElement row = listPage.findRowByPlantName(testPlantName);
        assertNotNull(row, "Plant row should exist before editing: " + testPlantName);
        listPage.clickEditOnRow(row);
        formPage.waitForFormVisible();
        formPage.enterPrice(newPrice);
        formPage.enterQuantity(newQuantity);
        formPage.clickSave();
    }

    @When("admin deletes that UI test plant from the list and confirms")
    public void adminDeletesThatUiTestPlantFromTheListAndConfirms() {
        listPage.open();
        listPage.searchByName(testPlantName);
        WebElement row = listPage.findRowByPlantName(testPlantName);
        assertNotNull(row, "Plant row should exist before deleting: " + testPlantName);
        listPage.clickDeleteAndConfirm(row);
    }

    @When("admin navigates directly to the edit page for unknown plant ID {int}")
    public void adminNavigatesDirectlyToEditPageForUnknownId(int id) {
        formPage.openEditPage(id);
    }

    @When("admin opens the Admin Plants page, searches for that unique prefix, and navigates to page 2")
    public void adminOpensPlantsPageSearchesAndNavigatesToPage2() {
        listPage.open();
        listPage.searchByName(uniqueSearchPrefix);
        listPage.goToPage(2);
    }

    @Then("the plant row should show its name, category, price {string}, and quantity")
    public void thePlantRowShouldShowDetails(String expectedPrice) {
        WebElement row = listPage.findRowByPlantName(testPlantName);
        assertNotNull(row, "Plant row should be visible: " + testPlantName);
        assertTrue(listPage.getRowCategoryText(row).contains(subCatName), "Category should contain " + subCatName);
        assertEquals(expectedPrice, listPage.getRowPriceText(row));
        assertEquals("10", listPage.getRowQuantityText(row));
    }

    @Then("the UI test plant row should display the {string} stock badge")
    public void theUiTestPlantRowShouldDisplayLowBadge(String badgeText) {
        WebElement row = listPage.findRowByPlantName(testPlantName);
        assertNotNull(row, "Plant row should be visible: " + testPlantName);
        assertTrue(listPage.rowHasLowBadge(row), "Expected '" + badgeText + "' badge to be displayed");
    }

    @Then("the UI test plant row should NOT display the {string} stock badge")
    public void theUiTestPlantRowShouldNotDisplayLowBadge(String badgeText) {
        WebElement row = listPage.findRowByPlantName(testPlantName);
        assertNotNull(row, "Plant row should be visible: " + testPlantName);
        assertFalse(listPage.rowHasLowBadge(row),
                "BUG-011: Plant with quantity 5 should NOT display '" + badgeText + "' badge");
    }

    @Then("the UI test plant should be listed in the search results")
    public void theUiTestPlantShouldBeListedInTheSearchResults() {
        List<String> names = listPage.getVisiblePlantNames();
        assertTrue(names.contains(testPlantName),
                "Expected search results to contain '" + testPlantName + "', got: " + names);
    }

    @Then("the table should display the empty message {string}")
    public void theTableShouldDisplayTheEmptyMessage(String expectedMessage) {
        assertEquals(expectedMessage, listPage.getEmptyTableMessage());
    }

    @Then("plants from both sub-categories should be listed and the other main category plant should not be listed")
    public void plantsFromBothSubCategoriesShouldBeListed() {
        List<String> names = listPage.getVisiblePlantNames();
        assertTrue(names.contains(subCat1PlantName), "Expected plant from sub-category 1: " + subCat1PlantName);
        assertTrue(names.contains(subCat2PlantName), "Expected plant from sub-category 2: " + subCat2PlantName);
        assertFalse(names.contains(otherMainCatPlantName), "Other main category plant should not be listed");
    }

    @Then("the displayed plant prices should be in ascending order")
    public void theDisplayedPlantPricesShouldBeInAscendingOrder() {
        List<Double> prices = listPage.getVisiblePlantPrices();
        assertTrue(prices.size() >= 3, "Expected at least 3 plants");
        for (int i = 1; i < prices.size(); i++) {
            assertTrue(prices.get(i - 1) <= prices.get(i),
                    "Expected ascending prices, found " + prices.get(i - 1) + " before " + prices.get(i));
        }
    }

    @Then("the displayed plant prices should be in descending order")
    public void theDisplayedPlantPricesShouldBeInDescendingOrder() {
        List<Double> prices = listPage.getVisiblePlantPrices();
        assertTrue(prices.size() >= 3, "Expected at least 3 plants");
        for (int i = 1; i < prices.size(); i++) {
            assertTrue(prices.get(i - 1) >= prices.get(i),
                    "Expected descending prices, found " + prices.get(i - 1) + " before " + prices.get(i));
        }
    }

    @Then("admin should be redirected to the plant list with alert {string}")
    public void adminShouldBeRedirectedToThePlantListWithAlert(String expectedAlert) {
        new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.urlContains("/admin/plants"));
        Integer createdId = ApiHelper.findPlantIdByName(testPlantName);
        if (createdId != null) {
            ApiHelper.trackPlantId(createdId);
        }
        assertEquals(expectedAlert, listPage.getAlertMessage());
    }

    @And("searching for the newly created UI plant should show price {string}")
    public void searchingForNewlyCreatedPlantShouldShowPrice(String expectedPrice) {
        listPage.searchByName(testPlantName);
        WebElement row = listPage.findRowByPlantName(testPlantName);
        assertNotNull(row, "Created plant should appear in list: " + testPlantName);
        assertEquals(expectedPrice, listPage.getRowPriceText(row));
    }

    @Then("the Name field error should display {string}")
    public void theNameFieldErrorShouldDisplay(String expectedError) {
        assertEquals(expectedError, formPage.getNameError());
    }

    @Then("the Price field error should display {string}")
    public void thePriceFieldErrorShouldDisplay(String expectedError) {
        // Track plant for cleanup in case BUG-006 allowed price=0 to be saved!
        Integer accidentallyCreatedId = ApiHelper.findPlantIdByName(testPlantName);
        if (accidentallyCreatedId != null) {
            ApiHelper.trackPlantId(accidentallyCreatedId);
            fail("BUG-006: Plant with price 0 was saved instead of showing '" + expectedError + "'");
        }
        assertEquals(expectedError, formPage.getPriceError());
    }

    @And("searching for that UI test plant should show price {string}, quantity {string}, and the {string} badge")
    public void searchingForEditedPlantShouldShowUpdatedValues(String expectedPrice, String expectedQty, String badge) {
        listPage.searchByName(testPlantName);
        WebElement row = listPage.findRowByPlantName(testPlantName);
        assertNotNull(row, "Edited plant should appear in list");
        assertEquals(expectedPrice, listPage.getRowPriceText(row));
        assertEquals(expectedQty, listPage.getRowQuantityText(row));
        assertTrue(listPage.rowHasLowBadge(row), "Expected '" + badge + "' badge for quantity " + expectedQty);
    }

    @Then("the plant list alert should display {string}")
    public void thePlantListAlertShouldDisplay(String expectedAlert) {
        assertEquals(expectedAlert, listPage.getAlertMessage());
    }

    @And("that UI test plant should no longer appear in the list")
    public void thatUiTestPlantShouldNoLongerAppearInTheList() {
        assertNull(listPage.findRowByPlantName(testPlantName), "Deleted plant should be removed from list");
    }

    @And("that UI test plant should still appear in the list")
    public void thatUiTestPlantShouldStillAppearInTheList() {
        assertNotNull(listPage.findRowByPlantName(testPlantName), "Sold plant should remain in list");
    }

    @Then("the edit page should display {string}")
    public void theEditPageShouldDisplay(String expectedMessage) {
        assertEquals(expectedMessage, formPage.getNotFoundMessage());
    }

    @Then("page 2 should display 2 plants without skipping any record")
    public void page2ShouldDisplay2PlantsWithoutSkippingAnyRecord() {
        List<String> names = listPage.getVisiblePlantNames();
        assertEquals(2, names.size(),
                "BUG-007: Page 2 should display 2 plants, but displayed " + names.size() + " (" + names + ")");
    }
}
