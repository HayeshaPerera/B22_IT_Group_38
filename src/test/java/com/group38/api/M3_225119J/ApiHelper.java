package com.group38.api.M3_225119J;

import com.group38.support.M3_225119J.Config;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ApiHelper {
    private static String adminToken;
    private static final List<Integer> createdSaleIds = new ArrayList<>();
    private static final List<Integer> createdPlantIds = new ArrayList<>();
    private static final List<Integer> createdSubCategoryIds = new ArrayList<>();
    private static final List<Integer> createdMainCategoryIds = new ArrayList<>();

    public static String getAdminToken() {
        if (adminToken == null) {
            Map<String, Object> body = new HashMap<>();
            body.put("username", Config.adminUsername());
            body.put("password", Config.adminPassword());

            Response res = RestAssured.given()
                    .baseUri(Config.baseUrl())
                    .contentType(ContentType.JSON)
                    .body(body)
                    .post("/api/admin/auth/login");

            if (res.statusCode() != 200) {
                throw new RuntimeException("Admin login failed: " + res.statusCode() + " " + res.asString());
            }
            adminToken = res.jsonPath().getString("data.token");
        }
        return adminToken;
    }

    public static int createMainCategory(String name) {
        Map<String, Object> body = new HashMap<>();
        body.put("name", name);
        Response res = RestAssured.given()
                .baseUri(Config.baseUrl())
                .header("Authorization", "Bearer " + getAdminToken())
                .contentType(ContentType.JSON)
                .body(body)
                .post("/api/admin/categories");
        if (res.statusCode() != 201) {
            throw new RuntimeException("Failed to create main category '" + name + "': " + res.statusCode() + " " + res.asString());
        }
        int id = res.jsonPath().getInt("data.id");
        createdMainCategoryIds.add(id);
        return id;
    }

    public static int createSubCategory(String name, int parentId) {
        Map<String, Object> body = new HashMap<>();
        body.put("name", name);
        body.put("parentId", parentId);
        Response res = RestAssured.given()
                .baseUri(Config.baseUrl())
                .header("Authorization", "Bearer " + getAdminToken())
                .contentType(ContentType.JSON)
                .body(body)
                .post("/api/admin/categories");
        if (res.statusCode() != 201) {
            throw new RuntimeException("Failed to create sub-category '" + name + "': " + res.statusCode() + " " + res.asString());
        }
        int id = res.jsonPath().getInt("data.id");
        createdSubCategoryIds.add(id);
        return id;
    }

    public static int createPlant(String name, int categoryId, double price, int quantity) {
        Map<String, Object> body = new HashMap<>();
        body.put("name", name);
        body.put("categoryId", categoryId);
        body.put("price", price);
        body.put("quantity", quantity);
        Response res = RestAssured.given()
                .baseUri(Config.baseUrl())
                .header("Authorization", "Bearer " + getAdminToken())
                .contentType(ContentType.JSON)
                .body(body)
                .post("/api/admin/plants");
        if (res.statusCode() != 201) {
            throw new RuntimeException("Failed to create plant '" + name + "': " + res.statusCode() + " " + res.asString());
        }
        int id = res.jsonPath().getInt("data.id");
        createdPlantIds.add(id);
        return id;
    }

    public static int createSale(int plantId, int quantity) {
        Map<String, Object> body = new HashMap<>();
        body.put("plantId", plantId);
        body.put("quantity", quantity);
        Response res = RestAssured.given()
                .baseUri(Config.baseUrl())
                .header("Authorization", "Bearer " + getAdminToken())
                .contentType(ContentType.JSON)
                .body(body)
                .post("/api/admin/sales");
        if (res.statusCode() != 201) {
            throw new RuntimeException("Failed to create sale for plant " + plantId + ": " + res.statusCode() + " " + res.asString());
        }
        int id = res.jsonPath().getInt("data.id");
        createdSaleIds.add(id);
        return id;
    }

    public static void trackPlantId(int id) {
        if (!createdPlantIds.contains(id)) {
            createdPlantIds.add(id);
        }
    }

    public static Integer findPlantIdByName(String exactName) {
        Response res = RestAssured.given()
                .baseUri(Config.baseUrl())
                .header("Authorization", "Bearer " + getAdminToken())
                .queryParam("search", exactName)
                .queryParam("size", 100)
                .get("/api/admin/plants");
        if (res.statusCode() == 200) {
            List<Map<String, Object>> content = res.jsonPath().getList("data.content");
            if (content != null) {
                for (Map<String, Object> item : content) {
                    if (exactName.equalsIgnoreCase(String.valueOf(item.get("name")))) {
                        return ((Number) item.get("id")).intValue();
                    }
                }
            }
        }
        return null;
    }

    public static void cleanupAllTrackedData() {
        String token = getAdminToken();

        Collections.reverse(createdSaleIds);
        for (int id : createdSaleIds) {
            RestAssured.given().baseUri(Config.baseUrl())
                    .header("Authorization", "Bearer " + token)
                    .delete("/api/admin/sales/" + id);
        }
        createdSaleIds.clear();

        Collections.reverse(createdPlantIds);
        for (int id : createdPlantIds) {
            RestAssured.given().baseUri(Config.baseUrl())
                    .header("Authorization", "Bearer " + token)
                    .delete("/api/admin/plants/" + id);
        }
        createdPlantIds.clear();

        Collections.reverse(createdSubCategoryIds);
        for (int id : createdSubCategoryIds) {
            RestAssured.given().baseUri(Config.baseUrl())
                    .header("Authorization", "Bearer " + token)
                    .delete("/api/admin/categories/" + id);
        }
        createdSubCategoryIds.clear();

        Collections.reverse(createdMainCategoryIds);
        for (int id : createdMainCategoryIds) {
            RestAssured.given().baseUri(Config.baseUrl())
                    .header("Authorization", "Bearer " + token)
                    .delete("/api/admin/categories/" + id);
        }
        createdMainCategoryIds.clear();
    }
}
