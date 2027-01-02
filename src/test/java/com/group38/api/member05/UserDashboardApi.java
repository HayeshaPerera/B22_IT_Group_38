package com.group38.api.member05;

import com.group38.support.Config;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.given;

/**
 * REST Assured helper for Member 05 (User Management & Dashboard).
 * Uses {@link Config#BASE_URL} so -DbaseUrl=http://localhost:8080 overrides work everywhere.
 */
public class UserDashboardApi {
    public static final String ADMIN_LOGIN = "/api/admin/auth/login";
    public static final String CLIENT_LOGIN = "/api/client/public/auth/login";
    public static final String CLIENT_REGISTER = "/api/client/public/auth/register";
    public static final String CLIENT_ME = "/api/client/me";
    public static final String CLIENT_PURCHASES = "/api/client/purchases";
    public static final String DASHBOARD_SUMMARY = "/api/admin/dashboard/summary";
    public static final String USERS = "/api/admin/users";
    public static final String CATEGORIES = "/api/admin/categories";
    public static final String PLANTS = "/api/admin/plants";
    public static final String SALES = "/api/admin/sales";

    public static final String DEFAULT_CLIENT_PASSWORD = "Valid@123";

    private String adminToken;

    public static String login(String path, String username, String password) {
        Map<String, String> body = Map.of("username", username, "password", password);
        Response response = given()
                .baseUri(Config.BASE_URL)
                .contentType(ContentType.JSON)
                .body(body)
                .post(path);
        if (response.statusCode() != 200) {
            throw new IllegalStateException("Login failed at " + path + " for '" + username + "': "
                    + response.statusCode() + " " + response.asString());
        }
        return response.jsonPath().getString("data.token");
    }

    public static String adminLogin() {
        return login(ADMIN_LOGIN, Config.ADMIN_USER, Config.ADMIN_PASSWORD);
    }

    public static String clientLogin(String username, String password) {
        return login(CLIENT_LOGIN, username, password);
    }

    public static Response send(String method, String path, String token, Object body) {
        RequestSpecification req = given()
                .baseUri(Config.BASE_URL)
                .contentType(ContentType.JSON);
        if (token != null && !token.isBlank()) {
            req.header("Authorization", "Bearer " + token);
        }
        if (body != null) {
            req.body(body);
        }
        return req.request(method, path);
    }

    public static Response getWithParams(String path, String token, Map<String, Object> queryParams) {
        RequestSpecification req = given()
                .baseUri(Config.BASE_URL)
                .contentType(ContentType.JSON);
        if (token != null && !token.isBlank()) {
            req.header("Authorization", "Bearer " + token);
        }
        if (queryParams != null) {
            queryParams.forEach((k, v) -> {
                if (v != null) {
                    req.queryParam(k, v);
                }
            });
        }
        return req.get(path);
    }

    public String getAdminToken() {
        if (adminToken == null) {
            adminToken = adminLogin();
        }
        return adminToken;
    }

    public Response getDashboardSummary() {
        return send("GET", DASHBOARD_SUMMARY, getAdminToken(), null);
    }

    public List<Map<String, Object>> getAllUsers() {
        List<Map<String, Object>> all = new ArrayList<>();
        int page = 1;
        while (true) {
            Map<String, Object> params = new HashMap<>();
            params.put("page", page);
            params.put("size", 100);
            params.put("status", "ALL");
            Response res = getWithParams(USERS, getAdminToken(), params);
            if (res.statusCode() != 200) {
                throw new IllegalStateException("Failed to fetch users: " + res.statusCode() + " " + res.asString());
            }
            List<Map<String, Object>> content = res.jsonPath().getList("data.content");
            all.addAll(content);
            int totalPages = res.jsonPath().getInt("data.totalPages");
            if (page >= totalPages || content.isEmpty()) {
                return all;
            }
            page++;
        }
    }

    public Map<String, Object> findUserByUsername(String username) {
        return getAllUsers().stream()
                .filter(u -> username.equalsIgnoreCase(String.valueOf(u.get("username"))))
                .findFirst()
                .orElse(null);
    }

    /**
     * Ensures a Client account exists with the requested status.
     * Sends X-Requested-With: XMLHttpRequest on registration to work around BUG-001
     * so subsequent API logins succeed cleanly for test preconditions.
     */
    public int ensureClient(String username, String fullName, String email, String password, boolean active) {
        Map<String, Object> existing = findUserByUsername(username);
        int userId;
        String currentStatus;
        if (existing == null) {
            Map<String, String> body = new HashMap<>();
            body.put("fullName", fullName);
            body.put("email", email);
            body.put("username", username);
            body.put("password", password);
            body.put("confirmPassword", password);

            Response reg = given()
                    .baseUri(Config.BASE_URL)
                    .contentType(ContentType.JSON)
                    .header("X-Requested-With", "XMLHttpRequest")
                    .body(body)
                    .post(CLIENT_REGISTER);
            if (reg.statusCode() != 201) {
                throw new IllegalStateException("Failed to register client '" + username + "': "
                        + reg.statusCode() + " " + reg.asString());
            }
            userId = reg.jsonPath().getInt("data.id");
            currentStatus = reg.jsonPath().getString("data.status");
        } else {
            userId = ((Number) existing.get("id")).intValue();
            currentStatus = String.valueOf(existing.get("status"));
        }

        if (active && !"ACTIVE".equalsIgnoreCase(currentStatus)) {
            Response r = activateUser(userId);
            if (r.statusCode() != 200) {
                throw new IllegalStateException("Failed to activate '" + username + "': " + r.statusCode() + " " + r.asString());
            }
        } else if (!active && !"INACTIVE".equalsIgnoreCase(currentStatus)) {
            Response r = deactivateUser(userId);
            if (r.statusCode() != 200) {
                throw new IllegalStateException("Failed to deactivate '" + username + "': " + r.statusCode() + " " + r.asString());
            }
        }
        return userId;
    }

    public Response deactivateUser(int userId) {
        return send("PATCH", USERS + "/" + userId + "/deactivate", getAdminToken(), null);
    }

    public Response activateUser(int userId) {
        return send("PATCH", USERS + "/" + userId + "/activate", getAdminToken(), null);
    }

    public void ensureKeyClients() {
        ensureClient("plantlover25", "Nimal Perera", "nimal@example.com", DEFAULT_CLIENT_PASSWORD, true);
        ensureClient("greenworld", "Green World", "greenworld@example.com", DEFAULT_CLIENT_PASSWORD, true);
        ensureClient("apple01", "Apple Client", "apple01@example.com", DEFAULT_CLIENT_PASSWORD, true);
        ensureClient("mango01", "Mango Client", "mango01@example.com", DEFAULT_CLIENT_PASSWORD, true);
        ensureClient("zebra01", "Zebra Client", "zebra01@example.com", DEFAULT_CLIENT_PASSWORD, false);
    }

    public void ensureMinimumClients(int minimum) {
        ensureKeyClients();
        for (int i = 1; getAllUsers().size() < minimum && i <= 30; i++) {
            String uname = String.format("client%02d", i);
            ensureClient(uname, "Client User " + i, uname + "@example.com", DEFAULT_CLIENT_PASSWORD, i % 3 != 0);
        }
    }

    public List<Map<String, Object>> getAllPaged(String path) {
        List<Map<String, Object>> all = new ArrayList<>();
        int page = 1;
        while (true) {
            Map<String, Object> params = Map.of("page", page, "size", 100);
            Response res = getWithParams(path, getAdminToken(), params);
            if (res.statusCode() != 200) {
                throw new IllegalStateException("Failed to GET " + path + ": " + res.statusCode() + " " + res.asString());
            }
            List<Map<String, Object>> content = res.jsonPath().getList("data.content");
            all.addAll(content);
            int totalPages = res.jsonPath().getInt("data.totalPages");
            if (page >= totalPages || content.isEmpty()) {
                return all;
            }
            page++;
        }
    }

    public int ensureMainCategory(String name) {
        for (Map<String, Object> c : getAllPaged(CATEGORIES)) {
            if (c.get("parentId") == null && name.equalsIgnoreCase(String.valueOf(c.get("name")))) {
                return ((Number) c.get("id")).intValue();
            }
        }
        Map<String, Object> body = new HashMap<>();
        body.put("name", name);
        body.put("parentId", null);
        Response res = send("POST", CATEGORIES, getAdminToken(), body);
        if (res.statusCode() != 201) {
            throw new IllegalStateException("Failed to create main category '" + name + "': " + res.asString());
        }
        return res.jsonPath().getInt("data.id");
    }

    public int ensureSubCategory(String name, String parentName) {
        int parentId = ensureMainCategory(parentName);
        for (Map<String, Object> c : getAllPaged(CATEGORIES)) {
            Object pId = c.get("parentId");
            if (pId != null && ((Number) pId).intValue() == parentId
                    && name.equalsIgnoreCase(String.valueOf(c.get("name")))) {
                return ((Number) c.get("id")).intValue();
            }
        }
        Map<String, Object> body = new HashMap<>();
        body.put("name", name);
        body.put("parentId", parentId);
        Response res = send("POST", CATEGORIES, getAdminToken(), body);
        if (res.statusCode() != 201) {
            throw new IllegalStateException("Failed to create sub category '" + name + "': " + res.asString());
        }
        return res.jsonPath().getInt("data.id");
    }

    public int ensurePlant(String name, int subCategoryId, double price, int quantity) {
        for (Map<String, Object> p : getAllPaged(PLANTS)) {
            if (name.equalsIgnoreCase(String.valueOf(p.get("name")))) {
                return ((Number) p.get("id")).intValue();
            }
        }
        Map<String, Object> body = new HashMap<>();
        body.put("name", name);
        body.put("categoryId", subCategoryId);
        body.put("price", price);
        body.put("quantity", quantity);
        Response res = send("POST", PLANTS, getAdminToken(), body);
        if (res.statusCode() != 201) {
            throw new IllegalStateException("Failed to create plant '" + name + "': " + res.asString());
        }
        return res.jsonPath().getInt("data.id");
    }

    public int createPlant(String name, int subCategoryId, double price, int quantity) {
        Map<String, Object> body = new HashMap<>();
        body.put("name", name);
        body.put("categoryId", subCategoryId);
        body.put("price", price);
        body.put("quantity", quantity);
        Response res = send("POST", PLANTS, getAdminToken(), body);
        if (res.statusCode() != 201) {
            throw new IllegalStateException("Failed to create plant '" + name + "': " + res.asString());
        }
        return res.jsonPath().getInt("data.id");
    }

    public Response createAdminSale(int plantId, int quantity) {
        Map<String, Object> body = Map.of("plantId", plantId, "quantity", quantity);
        return send("POST", SALES, getAdminToken(), body);
    }

    public Response createClientPurchase(String clientToken, int plantId, int quantity) {
        Map<String, Object> body = Map.of("plantId", plantId, "quantity", quantity);
        return send("POST", CLIENT_PURCHASES, clientToken, body);
    }

    public BigDecimal sumAllSalesRevenue() {
        BigDecimal total = BigDecimal.ZERO;
        for (Map<String, Object> sale : getAllPaged(SALES)) {
            total = total.add(new BigDecimal(String.valueOf(sale.get("totalPrice"))));
        }
        return total;
    }

    public void ensureSampleStockPlants() {
        int subId = ensureSubCategory("M05Sub", "M05Main");
        ensurePlant("M05ZeroStock", subId, 50.00, 0);
        ensurePlant("M05LowStock2", subId, 60.00, 2);
        ensurePlant("M05LowStock4", subId, 70.00, 4);
        ensurePlant("M05NormalStock5", subId, 80.00, 5);
    }

    public void ensureSalesExist() {
        int subId = ensureSubCategory("M05Sub", "M05Main");
        int plantId = ensurePlant("M05SalePlant", subId, 100.00, 50);
        // Ensure we have sufficient stock
        Map<String, Object> currentPlant = getAllPaged(PLANTS).stream()
                .filter(p -> ((Number) p.get("id")).intValue() == plantId)
                .findFirst().orElse(null);
        if (currentPlant != null && ((Number) currentPlant.get("quantity")).intValue() < 5) {
            Map<String, Object> update = Map.of(
                    "name", currentPlant.get("name"),
                    "categoryId", subId,
                    "price", 100.00,
                    "quantity", 50
            );
            send("PUT", PLANTS + "/" + plantId, getAdminToken(), update);
        }
        List<Map<String, Object>> sales = getAllPaged(SALES);
        boolean hasAdmin = sales.stream().anyMatch(s -> "ADMIN".equalsIgnoreCase(String.valueOf(s.get("customerType"))));
        boolean hasClient = sales.stream().anyMatch(s -> "CLIENT".equalsIgnoreCase(String.valueOf(s.get("customerType"))));
        if (!hasAdmin) {
            Response r = createAdminSale(plantId, 1);
            if (r.statusCode() != 201) {
                throw new IllegalStateException("Failed to create Admin sale: " + r.asString());
            }
        }
        if (!hasClient) {
            String clientTok = clientLogin(Config.CLIENT_USER, Config.CLIENT_PASSWORD);
            Response r = createClientPurchase(clientTok, plantId, 1);
            if (r.statusCode() != 201) {
                throw new IllegalStateException("Failed to create Client purchase: " + r.asString());
            }
        }
    }
}
