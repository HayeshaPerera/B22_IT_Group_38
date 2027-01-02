package com.group38.steps.member05;

import com.group38.api.member05.UserDashboardApi;
import com.group38.pages.LoginPage;
import com.group38.pages.member05.AdminDashboardPage;
import com.group38.pages.member05.AdminUsersPage;
import com.group38.support.Config;
import com.group38.support.World;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import io.restassured.response.Response;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;

import static org.junit.jupiter.api.Assertions.*;

/** Step definitions for Member 05 UI tests (User Management & Dashboard). */
public class Member05UiSteps {
    private final World world;
    private final UserDashboardContext ctx;
    private final UserDashboardApi api = new UserDashboardApi();

    public Member05UiSteps(World world, UserDashboardContext ctx) {
        this.world = world;
        this.ctx = ctx;
    }

    private AdminDashboardPage dashboard() {
        return new AdminDashboardPage(world.driver);
    }

    private AdminUsersPage users() {
        return new AdminUsersPage(world.driver);
    }

    private String uniqueSuffix() {
        return String.valueOf(ThreadLocalRandom.current().nextInt(1000, 9999));
    }

    @Given("M05 admin is logged into the Admin App UI")
    public void m05AdminIsLoggedInUi() {
        new LoginPage(world.driver).loginAsAdmin();
    }

    @Given("M05 Dashboard sample data exists")
    public void m05DashboardSampleDataExists() {
        api.ensureSampleStockPlants();
        api.ensureSalesExist();
        api.ensureKeyClients();
    }

    @Given("M05 an active user exists for deactivate cancel test")
    public void m05ActiveUserForDeactivateCancel() {
        String s = uniqueSuffix();
        ctx.targetUsername = "m05cnl" + s;
        ctx.targetUserId = api.ensureClient(
                ctx.targetUsername,
                "Cancel Test " + s,
                ctx.targetUsername + "@example.com",
                UserDashboardApi.DEFAULT_CLIENT_PASSWORD,
                true
        );
    }

    @When("M05 opens the Admin Users page")
    public void m05OpensAdminUsersPage() {
        users().openUsersPage();
    }

    @When("M05 searches Users UI for {string}")
    public void m05SearchesUsersUiFor(String keyword) {
        users().search(keyword);
    }

    @When("M05 filters Users UI by status {string}")
    public void m05FiltersUsersUiByStatus(String status) {
        users().filterByStatus(status);
    }

    @When("M05 sorts Users UI by Username ascending")
    public void m05SortsUsersUiByUsernameAsc() {
        users().sortByUsernameAscending();
    }

    @When("M05 navigates from page 1 to page 2 on Users UI")
    public void m05NavigatesPage1ToPage2() {
        ctx.page1Usernames = new ArrayList<>(users().getDisplayedUsernames());
        assertEquals(10, ctx.page1Usernames.size(), "Page 1 should display 10 users");
        assertTrue(users().isNextPageAvailable(), "Next page button should be enabled");
        users().clickNextPage();
        ctx.page2Usernames = new ArrayList<>(users().getDisplayedUsernames());
    }

    @When("M05 clicks Deactivate on the target user and clicks Cancel in the dialog")
    public void m05ClicksDeactivateAndCancel() {
        users().search(ctx.targetUsername);
        users().clickDeactivateAndCancel(ctx.targetUsername);
    }

    @When("M05 logs in via Admin login page with valid credentials")
    public void m05LogsInViaAdminLoginPage() {
        new LoginPage(world.driver).loginAsAdmin();
    }

    @When("M05 opens the Admin Dashboard page")
    public void m05OpensAdminDashboardPage() {
        dashboard().openDashboard();
    }

    @When("M05 clicks the View users link on the Dashboard Users card")
    public void m05ClicksViewUsersLinkOnDashboard() {
        dashboard().clickViewUsers();
    }

    @Then("M05 Users UI does not display any Admin account")
    public void m05UsersUiNoAdminAccount() {
        users().search(Config.ADMIN_USER);
        assertTrue(users().getDisplayedUsernames().stream().noneMatch(u -> u.equalsIgnoreCase(Config.ADMIN_USER)),
                "Admin account must not appear in /admin/users");
    }

    @Then("M05 Users UI displays all required columns")
    public void m05UsersUiDisplaysRequiredColumns() {
        List<String> headers = users().getHeaderTexts();
        assertTrue(headers.stream().anyMatch(h -> h.startsWith("Username")), "Missing Username in " + headers);
        assertTrue(headers.contains("Full Name"), "Missing Full Name in " + headers);
        assertTrue(headers.contains("Email"), "Missing Email in " + headers);
        assertTrue(headers.stream().anyMatch(h -> h.startsWith("Registered Date")), "Missing Registered Date in " + headers);
        assertTrue(headers.contains("Status"), "Missing Status in " + headers);
        assertTrue(headers.stream().anyMatch(h -> h.startsWith("Action")), "Missing Action in " + headers);
    }

    @Then("M05 Users UI displays {string} badge for {string} and {string} badge for {string}")
    public void m05UsersUiDisplaysBadges(String status1, String user1, String status2, String user2) {
        users().search(user1);
        assertEquals(status1, users().getStatusForUser(user1));
        users().search(user2);
        assertEquals(status2, users().getStatusForUser(user2));
    }

    @Then("M05 target user remains Active in the table and API")
    public void m05TargetUserRemainsActive() {
        String displayedStatus = users().getStatusForUser(ctx.targetUsername);
        Map<String, Object> apiUser = api.findUserByUsername(ctx.targetUsername);
        String apiStatus = String.valueOf(apiUser.get("status"));
        assertEquals("Active", displayedStatus,
                "BUG-008: Clicking Cancel on Deactivate confirmation still deactivated user '"
                        + ctx.targetUsername + "'! Displayed status: " + displayedStatus + ", API status: " + apiStatus);
        assertEquals("ACTIVE", apiStatus,
                "BUG-008: API status became " + apiStatus + " after clicking Cancel");
    }

    @Then("M05 Users UI results include username {string}")
    public void m05UsersUiIncludesUsername(String username) {
        List<String> names = users().getDisplayedUsernames();
        assertTrue(names.stream().anyMatch(n -> n.equalsIgnoreCase(username)),
                "Expected '" + username + "' in " + names);
    }

    @Then("M05 Users UI results include email {string}")
    public void m05UsersUiIncludesEmail(String email) {
        List<String> emails = users().getDisplayedEmails();
        assertTrue(emails.stream().anyMatch(e -> e.equalsIgnoreCase(email)),
                "Expected '" + email + "' in " + emails);
    }

    @Then("M05 default Users UI filter is {string} showing both Active and Inactive users")
    public void m05DefaultUsersFilterIsAll(String expectedFilter) {
        assertEquals(expectedFilter, users().getSelectedStatusFilter());
        List<Map<String, Object>> all = api.getAllUsers();
        long expectedActive = all.stream().filter(u -> "ACTIVE".equals(u.get("status"))).count();
        long expectedInactive = all.stream().filter(u -> "INACTIVE".equals(u.get("status"))).count();
        assertTrue(expectedActive >= 1 && expectedInactive >= 1, "Need both active and inactive users");
        assertTrue(users().getSummaryText().contains(String.valueOf(all.size())),
                "Expected summary to reflect total " + all.size() + ", got: " + users().getSummaryText());
    }

    @Then("M05 Users UI displays only {string} status badges")
    public void m05UsersUiOnlyStatusBadges(String expectedBadge) {
        List<String> badges = users().getDisplayedStatuses();
        assertFalse(badges.isEmpty(), "Expected at least one user row");
        assertTrue(badges.stream().allMatch(b -> b.equals(expectedBadge)),
                "Expected all badges to be '" + expectedBadge + "' but found " + badges);
    }

    @Then("M05 Users UI usernames are sorted alphabetically ascending")
    public void m05UsersUiUsernamesSortedAsc() {
        List<String> displayed = users().getDisplayedUsernames();
        assertTrue(displayed.size() >= 3, "Expected at least 3 users displayed");
        List<String> sorted = new ArrayList<>(displayed);
        sorted.sort(String.CASE_INSENSITIVE_ORDER);
        assertEquals(sorted, displayed, "Usernames not sorted ascending: " + displayed);
    }

    @Then("M05 Users UI page 2 displays different records with no duplicates")
    public void m05UsersUiPage2NoDuplicates() {
        assertFalse(ctx.page2Usernames.isEmpty(), "Page 2 should show users");
        Set<String> overlap = new HashSet<>(ctx.page1Usernames);
        overlap.retainAll(ctx.page2Usernames);
        assertTrue(overlap.isEmpty(), "Duplicate usernames across pages: " + overlap);
    }

    @Then("M05 Users UI displays empty message {string}")
    public void m05UsersUiDisplaysEmptyMessage(String expected) {
        assertEquals(expected, users().getEmptyMessage());
    }

    @Then("M05 Admin Dashboard is displayed")
    public void m05AdminDashboardIsDisplayed() {
        dashboard().waitForLoaded();
        assertTrue(world.driver.getCurrentUrl().contains("/admin/dashboard"));
        assertEquals("Dashboard", dashboard().getPageTitle());
    }

    @Then("M05 Admin header branding contains {string}")
    public void m05AdminHeaderBrandingContains(String expected) {
        String actual = dashboard().getBrandTitle();
        assertTrue(actual.contains(expected),
                "BUG-016: Admin header branding typo! Expected to contain '" + expected + "' but was '" + actual + "'");
    }

    @Then("M05 Dashboard category and plant counts match the backend records")
    public void m05DashboardCategoryAndPlantCountsMatch() {
        Response summary = api.getDashboardSummary();
        assertEquals(200, summary.statusCode());
        int expectedMain = summary.jsonPath().getInt("data.categories.mainCategories");
        int expectedSub = summary.jsonPath().getInt("data.categories.subCategories");
        int expectedPlants = summary.jsonPath().getInt("data.plants.total");
        int expectedLow = summary.jsonPath().getInt("data.plants.lowStock");

        assertEquals(expectedMain, dashboard().getMainCategoriesCount());
        assertEquals(expectedSub, dashboard().getSubCategoriesCount());
        assertEquals(expectedPlants, dashboard().getTotalPlantsCount());
        assertEquals(expectedLow, dashboard().getLowStockCount());
    }

    @Then("M05 Dashboard sales count and total revenue match the sales records")
    public void m05DashboardSalesAndRevenueMatch() {
        List<Map<String, Object>> sales = api.getAllPaged(UserDashboardApi.SALES);
        BigDecimal expectedRevenue = api.sumAllSalesRevenue();
        BigDecimal displayedRevenue = new BigDecimal(dashboard().getTotalRevenueText());
        assertEquals(sales.size(), dashboard().getTotalSalesCount());
        assertEquals(0, expectedRevenue.compareTo(displayedRevenue),
                "Expected revenue " + expectedRevenue + " but displayed " + displayedRevenue);
    }

    @Then("M05 Dashboard Client user statistics match the User Management records")
    public void m05DashboardClientUserStatsMatch() {
        List<Map<String, Object>> allUsers = api.getAllUsers();
        long active = allUsers.stream().filter(u -> "ACTIVE".equals(u.get("status"))).count();
        long inactive = allUsers.stream().filter(u -> "INACTIVE".equals(u.get("status"))).count();
        assertEquals(allUsers.size(), dashboard().getTotalUsersCount());
        assertEquals(active, dashboard().getActiveUsersCount());
        assertEquals(inactive, dashboard().getInactiveUsersCount());
    }

    @Then("M05 browser navigates to {string}")
    public void m05BrowserNavigatesTo(String expectedPath) {
        String actualUrl = world.driver.getCurrentUrl();
        assertTrue(actualUrl.contains(expectedPath),
                "BUG-012: Dashboard 'View users' link navigated to '" + actualUrl
                        + "' instead of '" + expectedPath + "'!");
    }
}
