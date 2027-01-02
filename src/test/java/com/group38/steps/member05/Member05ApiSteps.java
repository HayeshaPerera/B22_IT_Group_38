package com.group38.steps.member05;

import com.group38.api.member05.UserDashboardApi;
import com.group38.support.Config;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.response.Response;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

import static org.junit.jupiter.api.Assertions.*;

/** Step definitions for Member 05 API tests (User Management & Dashboard). */
public class Member05ApiSteps {
    private final UserDashboardContext ctx;
    private final UserDashboardApi api = new UserDashboardApi();

    public Member05ApiSteps(UserDashboardContext ctx) {
        this.ctx = ctx;
    }

    private String uniqueSuffix() {
        return String.valueOf(ThreadLocalRandom.current().nextInt(1000, 9999));
    }

    @Given("M05 admin is authenticated")
    public void m05AdminIsAuthenticated() {
        ctx.adminToken = api.getAdminToken();
        assertNotNull(ctx.adminToken);
    }

    @Given("M05 no authentication token is provided")
    public void m05NoAuthenticationTokenIsProvided() {
        ctx.clientToken = null;
        ctx.adminToken = null;
    }

    @Given("M05 an active client token is available")
    public void m05AnActiveClientTokenIsAvailable() {
        ctx.clientToken = UserDashboardApi.clientLogin(Config.CLIENT_USER, Config.CLIENT_PASSWORD);
        assertNotNull(ctx.clientToken);
    }

    @Given("M05 plants exist with stock quantities 0, 2, 4, and 5")
    public void m05PlantsExistWithStockQuantities() {
        api.ensureSampleStockPlants();
    }

    @Given("M05 sample Admin sale and Client purchase are recorded")
    public void m05SampleAdminSaleAndClientPurchaseAreRecorded() {
        ctx.revenueBefore = api.sumAllSalesRevenue();
        int subId = api.ensureSubCategory("M05Sub", "M05Main");
        int plantId = api.createPlant("M05Rev" + uniqueSuffix(), subId, 250.00, 10);

        Response adminSale = api.createAdminSale(plantId, 2); // 500.00
        assertEquals(201, adminSale.statusCode(), adminSale.asString());

        String clientTok = UserDashboardApi.clientLogin(Config.CLIENT_USER, Config.CLIENT_PASSWORD);
        Response clientPurchase = api.createClientPurchase(clientTok, plantId, 3); // 750.00
        assertEquals(201, clientPurchase.statusCode(), clientPurchase.asString());

        ctx.expectedRevenueDelta = new BigDecimal("1250.00");
    }

    @Given("M05 key client accounts exist")
    public void m05KeyClientAccountsExist() {
        api.ensureKeyClients();
    }

    @Given("M05 at least {int} client accounts exist")
    public void m05AtLeastClientAccountsExist(int count) {
        api.ensureMinimumClients(count);
    }

    @Given("M05 an active dedicated client account exists with a valid token")
    public void m05AnActiveDedicatedClientAccountExistsWithAValidToken() {
        String s = uniqueSuffix();
        ctx.targetUsername = "m05deact" + s;
        ctx.targetUserId = api.ensureClient(
                ctx.targetUsername,
                "Deact Test " + s,
                ctx.targetUsername + "@example.com",
                UserDashboardApi.DEFAULT_CLIENT_PASSWORD,
                true
        );
        ctx.clientToken = UserDashboardApi.clientLogin(ctx.targetUsername, UserDashboardApi.DEFAULT_CLIENT_PASSWORD);
        assertNotNull(ctx.clientToken);
    }

    @Given("M05 an inactive dedicated client account exists")
    public void m05AnInactiveDedicatedClientAccountExists() {
        String s = uniqueSuffix();
        ctx.targetUsername = "m05react" + s;
        ctx.targetUserId = api.ensureClient(
                ctx.targetUsername,
                "React Test " + s,
                ctx.targetUsername + "@example.com",
                UserDashboardApi.DEFAULT_CLIENT_PASSWORD,
                false
        );
    }

    @When("M05 sends GET request to the Dashboard summary endpoint")
    public void m05SendsGetRequestToDashboardSummary() {
        ctx.response = UserDashboardApi.send("GET", UserDashboardApi.DASHBOARD_SUMMARY, ctx.adminToken, null);
    }

    @When("M05 sends GET request to the Users endpoint with no token")
    public void m05SendsGetUsersNoToken() {
        ctx.response = UserDashboardApi.send("GET", UserDashboardApi.USERS, null, null);
    }

    @When("M05 sends GET request to the Users endpoint with the client token")
    public void m05SendsGetUsersClientToken() {
        ctx.response = UserDashboardApi.send("GET", UserDashboardApi.USERS, ctx.clientToken, null);
    }

    @When("M05 sends GET request to the Users endpoint with page {int} and size {int}")
    public void m05SendsGetUsersWithPageAndSize(int page, int size) {
        Map<String, Object> params = Map.of("page", page, "size", size);
        ctx.response = UserDashboardApi.getWithParams(UserDashboardApi.USERS, ctx.adminToken, params);
    }

    @When("M05 searches Users via API for {string}")
    public void m05SearchesUsersViaApiFor(String keyword) {
        Map<String, Object> params = Map.of("search", keyword, "size", 100);
        ctx.response = UserDashboardApi.getWithParams(UserDashboardApi.USERS, ctx.adminToken, params);
    }

    @When("M05 filters Users via API by status {string}")
    public void m05FiltersUsersViaApiByStatus(String status) {
        Map<String, Object> params = Map.of("status", status, "size", 100);
        ctx.response = UserDashboardApi.getWithParams(UserDashboardApi.USERS, ctx.adminToken, params);
    }

    @When("M05 sorts Users via API by {string} in direction {string}")
    public void m05SortsUsersViaApi(String sortBy, String sortDir) {
        Map<String, Object> params = new HashMap<>();
        params.put("sortBy", sortBy);
        params.put("sortDir", sortDir);
        params.put("size", 100);
        ctx.response = UserDashboardApi.getWithParams(UserDashboardApi.USERS, ctx.adminToken, params);
    }

    @When("M05 requests Users API page 1 and page 2 with size {int}")
    public void m05RequestsUsersApiPage1AndPage2(int size) {
        ctx.response = UserDashboardApi.getWithParams(UserDashboardApi.USERS, ctx.adminToken,
                Map.of("page", 1, "size", size));
        ctx.secondaryResponse = UserDashboardApi.getWithParams(UserDashboardApi.USERS, ctx.adminToken,
                Map.of("page", 2, "size", size));
        ctx.page1Usernames = ctx.response.jsonPath().getList("data.content.username");
        ctx.page2Usernames = ctx.secondaryResponse.jsonPath().getList("data.content.username");
    }

    @When("M05 admin deactivates the dedicated client and reuses its old token on client and admin endpoints")
    public void m05AdminDeactivatesAndReusesOldToken() {
        Response deactivate = api.deactivateUser(ctx.targetUserId);
        assertEquals(200, deactivate.statusCode(), deactivate.asString());

        ctx.response = UserDashboardApi.send("GET", UserDashboardApi.CLIENT_ME, ctx.clientToken, null);
        ctx.secondaryResponse = UserDashboardApi.send("GET", UserDashboardApi.USERS, ctx.clientToken, null);
        ctx.tertiaryResponse = UserDashboardApi.send("GET", UserDashboardApi.DASHBOARD_SUMMARY, ctx.clientToken, null);
    }

    @When("M05 admin activates the dedicated client account")
    public void m05AdminActivatesDedicatedClient() {
        ctx.response = api.activateUser(ctx.targetUserId);
    }

    @Then("M05 API response status is {int}")
    public void m05ApiResponseStatusIs(int status) {
        assertEquals(status, ctx.response.statusCode(), ctx.response.asString());
    }

    @And("M05 API response success is {word}")
    public void m05ApiResponseSuccessIs(String expected) {
        assertEquals(Boolean.parseBoolean(expected), ctx.response.jsonPath().getBoolean("success"), ctx.response.asString());
    }

    @And("M05 API response message is {string}")
    public void m05ApiResponseMessageIs(String expected) {
        assertEquals(expected, ctx.response.jsonPath().getString("message"), ctx.response.asString());
    }

    @And("M05 Dashboard summary contains categories, plants, sales, and users sections")
    public void m05DashboardSummaryContainsAllSections() {
        assertNotNull(ctx.response.jsonPath().get("data.categories"));
        assertNotNull(ctx.response.jsonPath().get("data.plants"));
        assertNotNull(ctx.response.jsonPath().get("data.sales"));
        assertNotNull(ctx.response.jsonPath().get("data.users"));
    }

    @And("M05 Dashboard low-stock count equals plants with quantity below 5 including zero")
    public void m05DashboardLowStockMatchesPlants() {
        int dashboardLowStock = ctx.response.jsonPath().getInt("data.plants.lowStock");
        int dashboardTotal = ctx.response.jsonPath().getInt("data.plants.total");
        List<Map<String, Object>> plants = api.getAllPaged(UserDashboardApi.PLANTS);
        long expectedLowStock = plants.stream()
                .filter(p -> ((Number) p.get("quantity")).intValue() < 5)
                .count();
        long zeroStockCount = plants.stream()
                .filter(p -> ((Number) p.get("quantity")).intValue() == 0)
                .count();
        assertTrue(zeroStockCount >= 1, "Precondition: at least one plant must have quantity 0");
        assertEquals(plants.size(), dashboardTotal, "Total plant count should match");
        assertEquals(expectedLowStock, dashboardLowStock, "Low stock count must include quantity 0 and exclude >= 5");
    }

    @And("M05 Dashboard total revenue reflects both Admin sale and Client purchase")
    public void m05DashboardRevenueReflectsBoth() {
        BigDecimal dashboardRevenue = new BigDecimal(ctx.response.jsonPath().getString("data.sales.revenue"));
        BigDecimal expectedTotal = ctx.revenueBefore.add(ctx.expectedRevenueDelta);
        assertEquals(0, expectedTotal.compareTo(dashboardRevenue),
                "Expected revenue " + expectedTotal + " but got " + dashboardRevenue);
        BigDecimal salesListSum = api.sumAllSalesRevenue();
        assertEquals(0, salesListSum.compareTo(dashboardRevenue),
                "Dashboard revenue must match sum of /api/admin/sales");
    }

    @And("M05 Dashboard user counts exclude Admin accounts and match Client user records")
    public void m05DashboardUserCountsExcludeAdmins() {
        int dashTotal = ctx.response.jsonPath().getInt("data.users.total");
        int dashActive = ctx.response.jsonPath().getInt("data.users.active");
        int dashInactive = ctx.response.jsonPath().getInt("data.users.inactive");

        List<Map<String, Object>> users = api.getAllUsers();
        long active = users.stream().filter(u -> "ACTIVE".equalsIgnoreCase(String.valueOf(u.get("status")))).count();
        long inactive = users.stream().filter(u -> "INACTIVE".equalsIgnoreCase(String.valueOf(u.get("status")))).count();

        assertTrue(users.stream().noneMatch(u -> "ADMIN".equalsIgnoreCase(String.valueOf(u.get("role")))));
        assertEquals(users.size(), dashTotal, "Dashboard total users must exclude Admin accounts");
        assertEquals(active, dashActive, "Active client count mismatch");
        assertEquals(inactive, dashInactive, "Inactive client count mismatch");
    }

    @And("M05 API returned users are all CLIENT accounts with no ADMIN")
    public void m05ReturnedUsersAreAllClient() {
        List<Map<String, Object>> content = ctx.response.jsonPath().getList("data.content");
        assertFalse(content.isEmpty(), "Expected at least one client account");
        for (Map<String, Object> user : content) {
            assertEquals("CLIENT", String.valueOf(user.get("role")), "Found non-CLIENT account: " + user);
            assertNotEquals("admin", String.valueOf(user.get("username")).toLowerCase());
        }
    }

    @And("M05 API returned users contain username {string}")
    public void m05ReturnedUsersContainUsername(String username) {
        List<String> usernames = ctx.response.jsonPath().getList("data.content.username");
        assertTrue(usernames.stream().anyMatch(u -> u.equalsIgnoreCase(username)),
                "Expected username '" + username + "' in " + usernames);
    }

    @And("M05 API returned users contain email {string}")
    public void m05ReturnedUsersContainEmail(String email) {
        List<String> emails = ctx.response.jsonPath().getList("data.content.email");
        assertTrue(emails.stream().anyMatch(e -> e.equalsIgnoreCase(email)),
                "Expected email '" + email + "' in " + emails);
    }

    @And("M05 API returned users all have status {string}")
    public void m05ReturnedUsersAllHaveStatus(String expectedStatus) {
        List<Map<String, Object>> content = ctx.response.jsonPath().getList("data.content");
        assertFalse(content.isEmpty(), "Expected at least one user with status " + expectedStatus);
        for (Map<String, Object> user : content) {
            assertEquals(expectedStatus, String.valueOf(user.get("status")), "Unexpected status in " + user);
        }
    }

    @And("M05 API returned usernames are sorted alphabetically ascending")
    public void m05ReturnedUsernamesSortedAsc() {
        List<String> usernames = ctx.response.jsonPath().getList("data.content.username");
        assertTrue(usernames.size() >= 3, "Expected at least 3 client accounts");
        List<String> sorted = new ArrayList<>(usernames);
        sorted.sort(String.CASE_INSENSITIVE_ORDER);
        assertEquals(sorted, usernames, "Usernames not sorted ascending: " + usernames);
    }

    @And("M05 API page 1 and page 2 return different non-overlapping user records")
    public void m05ApiPagesNonOverlapping() {
        assertEquals(200, ctx.response.statusCode());
        assertEquals(200, ctx.secondaryResponse.statusCode());
        assertEquals(10, ctx.page1Usernames.size(), "Page 1 should contain 10 users");
        assertFalse(ctx.page2Usernames.isEmpty(), "Page 2 should contain remaining users");
        Set<String> overlap = new HashSet<>(ctx.page1Usernames);
        overlap.retainAll(ctx.page2Usernames);
        assertTrue(overlap.isEmpty(), "Duplicate users across pages: " + overlap);
    }

    @Then("M05 deactivated client token is rejected on both client and admin endpoints")
    public void m05DeactivatedClientTokenRejectedEverywhere() {
        assertEquals(401, ctx.response.statusCode(),
                "Expected 401 on /api/client/me for deactivated client: " + ctx.response.asString());
        assertEquals("Your account is inactive. Please contact support.",
                ctx.response.jsonPath().getString("message"));

        int adminUsersStatus = ctx.secondaryResponse.statusCode();
        int adminDashStatus = ctx.tertiaryResponse.statusCode();
        assertTrue(adminUsersStatus == 401 || adminUsersStatus == 403,
                "BUG-004: Deactivated client token accessed GET /api/admin/users with HTTP " + adminUsersStatus
                        + " instead of 401/403!");
        assertTrue(adminDashStatus == 401 || adminDashStatus == 403,
                "BUG-004: Deactivated client token accessed GET /api/admin/dashboard/summary with HTTP " + adminDashStatus
                        + " instead of 401/403!");
    }

    @And("M05 dedicated client account status is now {string}")
    public void m05DedicatedClientStatusIs(String expectedStatus) {
        Map<String, Object> user = api.findUserByUsername(ctx.targetUsername);
        assertNotNull(user, "Dedicated user should exist: " + ctx.targetUsername);
        assertEquals(expectedStatus, String.valueOf(user.get("status")));
    }

    @And("M05 API 401 or 403 error message matches {string} when body is present")
    public void m05ApiErrorMessageMatchesIfPresent(String expected) {
        String body = ctx.response.asString();
        if (body != null && !body.isBlank()) {
            assertFalse(ctx.response.jsonPath().getBoolean("success"), body);
            assertEquals(expected, ctx.response.jsonPath().getString("message"), body);
        }
    }
}
