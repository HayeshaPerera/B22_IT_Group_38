package com.group38.steps.M3_225119J;

import com.group38.api.M3_225119J.ApiHelper;
import com.group38.support.M3_225119J.Config;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

import static org.junit.jupiter.api.Assertions.*;

public class PlantApiSteps {

    private String adminToken;
    private Response response;
    private Response page1Response;
    private Response page2Response;

    private int testMainCategoryId;
    private int testSubCategoryId;
    private int testPlantId;
    private String testPlantName;
    private String uniqueSearchPrefix;

    private String suffix() {
        return String.valueOf(ThreadLocalRandom.current().nextInt(1000, 9999));
    }

    private void ensureTestCategory() {
        if (testSubCategoryId == 0) {
            String s = suffix();
            testMainCategoryId = ApiHelper.createMainCategory("M3Main" + s);
            testSubCategoryId = ApiHelper.createSubCategory("M3Sub" + s, testMainCategoryId);
        }
    }

    @Given("admin is authenticated for Plant Management API")
    public void adminIsAuthenticatedForPlantManagementApi() {
        adminToken = ApiHelper.getAdminToken();
        assertNotNull(adminToken, "Admin JWT token should not be null");
    }

    @Given("a test sub-category exists")
    public void aTestSubCategoryExists() {
        ensureTestCategory();
    }

    @Given("a test sub-category with a sample plant exists")
    public void aTestSubCategoryWithASamplePlantExists() {
        ensureTestCategory();
        testPlantName = "SamplePlant" + suffix();
        testPlantId = ApiHelper.createPlant(testPlantName, testSubCategoryId, 25.00, 10);
    }

    @Given("a test plant exists with price {double} and quantity {int}")
    public void aTestPlantExistsWithPriceAndQuantity(double price, int quantity) {
        ensureTestCategory();
        testPlantName = "PeaceLily" + suffix();
        testPlantId = ApiHelper.createPlant(testPlantName, testSubCategoryId, price, quantity);
    }

    @Given("a test main category with a sub-category and a plant exists")
    public void aTestMainCategoryWithASubCategoryAndAPlantExists() {
        ensureTestCategory();
        testPlantName = "MainCatPl" + suffix();
        testPlantId = ApiHelper.createPlant(testPlantName, testSubCategoryId, 20.00, 8);
    }

    @Given("a test main category with a sub-category and a plant named with prefix {string} exists")
    public void aTestMainCategoryWithASubCategoryAndAPlantNamedWithPrefixExists(String prefix) {
        ensureTestCategory();
        testPlantName = prefix + " " + suffix();
        testPlantId = ApiHelper.createPlant(testPlantName, testSubCategoryId, 25.00, 8);
    }

    @Given("a test sub-category with a plant named with prefix {string} exists")
    public void aTestSubCategoryWithAPlantNamedWithPrefixExists(String prefix) {
        ensureTestCategory();
        testPlantName = prefix + " " + suffix();
        testPlantId = ApiHelper.createPlant(testPlantName, testSubCategoryId, 12.50, 10);
    }

    @Given("12 test plants exist under a unique search prefix")
    public void twelveTestPlantsExistUnderAUniqueSearchPrefix() {
        ensureTestCategory();
        uniqueSearchPrefix = "PgP" + suffix();
        for (int i = 1; i <= 12; i++) {
            String name = String.format("%s-%02d", uniqueSearchPrefix, i);
            ApiHelper.createPlant(name, testSubCategoryId, 10.00 + i, 10);
        }
    }

    @When("admin sends GET plants request with page {int}, size {int}, sortBy {string}, sortDir {string}")
    public void adminSendsGetPlantsRequest(int page, int size, String sortBy, String sortDir) {
        response = RestAssured.given()
                .baseUri(Config.baseUrl())
                .header("Authorization", "Bearer " + adminToken)
                .queryParam("page", page)
                .queryParam("size", size)
                .queryParam("sortBy", sortBy)
                .queryParam("sortDir", sortDir)
                .get("/api/admin/plants");
    }

    @When("admin sends GET plants request searching for that test plant")
    public void adminSendsGetPlantsRequestSearchingForThatTestPlant() {
        response = RestAssured.given()
                .baseUri(Config.baseUrl())
                .header("Authorization", "Bearer " + adminToken)
                .queryParam("search", testPlantName)
                .get("/api/admin/plants");
    }

    @When("admin updates the test plant with valid name suffix {string}, price {double}, and quantity {int}")
    public void adminUpdatesTheTestPlant(String nameSuffix, double price, int quantity) {
        String updatedName = ("PlUpd" + suffix() + nameSuffix);
        if (updatedName.length() > 25) {
            updatedName = updatedName.substring(0, 25);
        }
        Map<String, Object> body = new HashMap<>();
        body.put("name", updatedName);
        body.put("categoryId", testSubCategoryId);
        body.put("price", price);
        body.put("quantity", quantity);

        response = RestAssured.given()
                .baseUri(Config.baseUrl())
                .header("Authorization", "Bearer " + adminToken)
                .contentType(ContentType.JSON)
                .body(body)
                .put("/api/admin/plants/" + testPlantId);
    }

    @When("admin sends GET request for the test plant by its ID")
    public void adminSendsGetRequestForTheTestPlantByItsId() {
        response = RestAssured.given()
                .baseUri(Config.baseUrl())
                .header("Authorization", "Bearer " + adminToken)
                .get("/api/admin/plants/" + testPlantId);
    }

    @When("admin sends DELETE request for the test plant by its ID")
    public void adminSendsDeleteRequestForTheTestPlantByItsId() {
        response = RestAssured.given()
                .baseUri(Config.baseUrl())
                .header("Authorization", "Bearer " + adminToken)
                .delete("/api/admin/plants/" + testPlantId);
    }

    @When("admin sends GET plants request filtered by the test main category ID")
    public void adminSendsGetPlantsRequestFilteredByTheTestMainCategoryId() {
        response = RestAssured.given()
                .baseUri(Config.baseUrl())
                .header("Authorization", "Bearer " + adminToken)
                .queryParam("categoryId", testMainCategoryId)
                .queryParam("page", 1)
                .queryParam("size", 10)
                .queryParam("sortBy", "name")
                .queryParam("sortDir", "asc")
                .get("/api/admin/plants");
    }

    @When("admin sends GET plants request with search {string} and the test main category ID")
    public void adminSendsGetPlantsRequestWithSearchAndMainCategoryId(String search) {
        response = RestAssured.given()
                .baseUri(Config.baseUrl())
                .header("Authorization", "Bearer " + adminToken)
                .queryParam("search", search)
                .queryParam("categoryId", testMainCategoryId)
                .queryParam("page", 1)
                .queryParam("size", 10)
                .queryParam("sortBy", "name")
                .queryParam("sortDir", "asc")
                .get("/api/admin/plants");
    }

    @When("admin sends GET request for unknown plant ID {int}")
    public void adminSendsGetRequestForUnknownPlantId(int id) {
        response = RestAssured.given()
                .baseUri(Config.baseUrl())
                .header("Authorization", "Bearer " + adminToken)
                .get("/api/admin/plants/" + id);
    }

    @When("admin sends GET plants request with search {string}")
    public void adminSendsGetPlantsRequestWithSearch(String search) {
        response = RestAssured.given()
                .baseUri(Config.baseUrl())
                .header("Authorization", "Bearer " + adminToken)
                .queryParam("search", search)
                .queryParam("page", 1)
                .queryParam("size", 100)
                .queryParam("sortBy", "name")
                .queryParam("sortDir", "asc")
                .get("/api/admin/plants");
    }

    @When("admin sends POST request to create a plant with prefix {string}, price {double}, and quantity {int}")
    public void adminSendsPostRequestToCreateAPlant(String prefix, double price, int quantity) {
        testPlantName = prefix + " " + suffix();
        Map<String, Object> body = new HashMap<>();
        body.put("name", testPlantName);
        body.put("categoryId", testSubCategoryId);
        body.put("price", price);
        body.put("quantity", quantity);

        response = RestAssured.given()
                .baseUri(Config.baseUrl())
                .header("Authorization", "Bearer " + adminToken)
                .contentType(ContentType.JSON)
                .body(body)
                .post("/api/admin/plants");

        if (response.statusCode() == 201) {
            Integer createdId = response.jsonPath().get("data.id");
            if (createdId != null) {
                ApiHelper.trackPlantId(createdId);
            }
        }
    }

    @When("admin sends POST request to create a duplicate plant with the same name in uppercase")
    public void adminSendsPostRequestToCreateADuplicatePlantInUppercase() {
        Map<String, Object> body = new HashMap<>();
        body.put("name", testPlantName.toUpperCase());
        body.put("categoryId", testSubCategoryId);
        body.put("price", 20.00);
        body.put("quantity", 5);

        response = RestAssured.given()
                .baseUri(Config.baseUrl())
                .header("Authorization", "Bearer " + adminToken)
                .contentType(ContentType.JSON)
                .body(body)
                .post("/api/admin/plants");
    }

    @When("admin requests page 1 and page 2 with size 10 for that unique search prefix")
    public void adminRequestsPage1AndPage2ForUniqueSearchPrefix() {
        page1Response = RestAssured.given()
                .baseUri(Config.baseUrl())
                .header("Authorization", "Bearer " + adminToken)
                .queryParam("search", uniqueSearchPrefix)
                .queryParam("page", 1)
                .queryParam("size", 10)
                .queryParam("sortBy", "name")
                .queryParam("sortDir", "asc")
                .get("/api/admin/plants");

        page2Response = RestAssured.given()
                .baseUri(Config.baseUrl())
                .header("Authorization", "Bearer " + adminToken)
                .queryParam("search", uniqueSearchPrefix)
                .queryParam("page", 2)
                .queryParam("size", 10)
                .queryParam("sortBy", "name")
                .queryParam("sortDir", "asc")
                .get("/api/admin/plants");
    }

    @Then("the API response status should be {int}")
    public void theApiResponseStatusShouldBe(int expectedStatus) {
        assertEquals(expectedStatus, response.statusCode(),
                "Unexpected HTTP status. Response body: " + response.asString());
    }

    @And("the API response success flag should be {word}")
    public void theApiResponseSuccessFlagShouldBe(String expected) {
        assertEquals(Boolean.parseBoolean(expected), response.jsonPath().getBoolean("success"));
    }

    @And("the API response message should be {string}")
    public void theApiResponseMessageShouldBe(String expectedMessage) {
        assertEquals(expectedMessage, response.jsonPath().getString("message"));
    }

    @And("the API validation error for {string} should be {string}")
    public void theApiValidationErrorForFieldShouldBe(String field, String expectedError) {
        assertEquals(expectedError, response.jsonPath().getString("errors." + field));
    }

    @And("the plants list should include pagination fields and be sorted by name ascending")
    public void thePlantsListShouldIncludePaginationFieldsAndBeSortedByNameAscending() {
        assertEquals(1, response.jsonPath().getInt("data.page"));
        assertEquals(10, response.jsonPath().getInt("data.size"));
        assertNotNull(response.jsonPath().get("data.totalElements"));
        assertNotNull(response.jsonPath().get("data.totalPages"));

        List<String> names = response.jsonPath().getList("data.content.name");
        assertNotNull(names);
        assertFalse(names.isEmpty(), "Plants list should not be empty");
        for (int i = 1; i < names.size(); i++) {
            assertTrue(names.get(i - 1).compareToIgnoreCase(names.get(i)) <= 0,
                    "Expected ascending order but found '" + names.get(i - 1) + "' before '" + names.get(i) + "'");
        }
    }

    @And("the returned plant should have quantity {int} and lowStock {word}")
    public void theReturnedPlantShouldHaveQuantityAndLowStock(int expectedQty, String expectedLowStock) {
        List<Map<String, Object>> content = response.jsonPath().getList("data.content");
        Map<String, Object> match = content.stream()
                .filter(p -> ((Number) p.get("id")).intValue() == testPlantId)
                .findFirst()
                .orElseThrow(() -> new AssertionError("Test plant ID " + testPlantId + " not found in response"));

        assertEquals(expectedQty, ((Number) match.get("quantity")).intValue());
        assertEquals(Boolean.parseBoolean(expectedLowStock), match.get("lowStock"));
    }

    @And("the updated plant should have price {double}, quantity {int}, and lowStock {word}")
    public void theUpdatedPlantShouldHavePriceQuantityAndLowStock(double expectedPrice, int expectedQty, String expectedLowStock) {
        assertEquals(expectedPrice, response.jsonPath().getDouble("data.price"), 0.001);
        assertEquals(expectedQty, response.jsonPath().getInt("data.quantity"));
        assertEquals(Boolean.parseBoolean(expectedLowStock), response.jsonPath().getBoolean("data.lowStock"));
    }

    @And("the returned single plant ID should match the test plant ID")
    public void theReturnedSinglePlantIdShouldMatchTheTestPlantId() {
        assertEquals(testPlantId, response.jsonPath().getInt("data.id"));
    }

    @And("the returned plants content should be empty with page {int} and size {int}")
    public void theReturnedPlantsContentShouldBeEmptyWithPageAndSize(int expectedPage, int expectedSize) {
        List<?> content = response.jsonPath().getList("data.content");
        assertNotNull(content);
        assertTrue(content.isEmpty(), "Expected empty content list for out-of-range page");
        assertEquals(expectedPage, response.jsonPath().getInt("data.page"));
        assertEquals(expectedSize, response.jsonPath().getInt("data.size"));
    }

    @And("the filtered plants list should contain the test plant")
    public void theFilteredPlantsListShouldContainTheTestPlant() {
        List<Integer> ids = response.jsonPath().getList("data.content.id");
        assertNotNull(ids);
        assertTrue(ids.contains(testPlantId),
                "Expected filtered results to contain plant ID " + testPlantId + " (" + testPlantName + ")");
    }

    @And("the created plant price should be {double}")
    public void theCreatedPlantPriceShouldBe(double expectedPrice) {
        assertEquals(expectedPrice, response.jsonPath().getDouble("data.price"), 0.001);
    }

    @Then("page 1 should return 10 plants and page 2 should return 2 plants without skipping any record")
    public void page1ShouldReturn10AndPage2ShouldReturn2() {
        assertEquals(200, page1Response.statusCode());
        assertEquals(200, page2Response.statusCode());

        List<String> page1Names = page1Response.jsonPath().getList("data.content.name");
        List<String> page2Names = page2Response.jsonPath().getList("data.content.name");

        assertEquals(10, page1Names.size(), "Page 1 should return 10 plants");
        assertEquals(2, page2Names.size(),
                "BUG-007: Page 2 should return 2 plants, but returned " + page2Names.size() + " (" + page2Names + ")");

        List<String> combined = new ArrayList<>();
        combined.addAll(page1Names);
        combined.addAll(page2Names);
        assertEquals(12, combined.size(), "Combined pages should contain all 12 plants without skipping");
    }
}
