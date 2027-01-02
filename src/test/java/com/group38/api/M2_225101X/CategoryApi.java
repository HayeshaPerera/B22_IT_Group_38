package com.group38.api.M2_225101X;

import com.group38.support.M2_225101X.Config;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.given;

/** All REST calls (Rest Assured). Also used to prepare test data for UI tests. */
public class CategoryApi {
    public static final String CATEGORIES = "/api/admin/categories";
    private static final String PLANTS = "/api/admin/plants";

    private String adminToken;

    public static String login(String path, String username, String password) {
        String body = "{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}";
        Response response = given().baseUri(Config.BASE_URL).contentType(ContentType.JSON)
                .body(body)
                .post(path);
        response.then().statusCode(200);
        return response.jsonPath().getString("data.token");
    }

    public static String adminLogin() {
        return login("/api/admin/auth/login", Config.ADMIN_USER, Config.ADMIN_PASSWORD);
    }

    public static String clientLogin() {
        return login("/api/client/public/auth/login", Config.CLIENT_USER, Config.CLIENT_PASSWORD);
    }

    /** Sends a request. token = null means no Authorization header; body = null means no body. */
    public static Response send(String method, String path, String token, String body) {
        RequestSpecification request = given().baseUri(Config.BASE_URL).contentType(ContentType.JSON);
        if (token != null) {
            request.header("Authorization", "Bearer " + token);
        }
        if (body != null) {
            request.body(body);
        }
        return request.request(method, path);
    }

    private Response asAdmin(String method, String path, String body) {
        if (adminToken == null) {
            adminToken = adminLogin();
        }
        return send(method, path, adminToken, body);
    }

    /** Every item of a paged list (100 per page). */
    private List<Map<String, Object>> readAll(String path) {
        List<Map<String, Object>> all = new ArrayList<>();
        int page = 1;
        while (true) {
            Response response = asAdmin("GET", path + "?size=100&page=" + page, null);
            response.then().statusCode(200);
            List<Map<String, Object>> content = response.jsonPath().getList("data.content");
            all.addAll(content);
            if (content.size() < 100) {
                return all;
            }
            page++;
        }
    }

    public int count() {
        return readAll(CATEGORIES).size();
    }

    private static Integer asInt(Object value) {
        return value == null ? null : ((Number) value).intValue();
    }

    /** Id of the category with this name under this parent (parentId null = main), or null. */
    private Integer find(String name, Integer parentId) {
        for (Map<String, Object> c : readAll(CATEGORIES)) {
            Integer parent = asInt(c.get("parentId"));
            boolean sameParent = parentId == null ? parent == null : parentId.equals(parent);
            if (sameParent && name.equalsIgnoreCase((String) c.get("name"))) {
                return asInt(c.get("id"));
            }
        }
        return null;
    }

    private int create(String name, Integer parentId) {
        String body = "{\"name\":\"" + name + "\",\"parentId\":" + parentId + "}";
        Response response = asAdmin("POST", CATEGORIES, body);
        response.then().statusCode(201);
        return response.jsonPath().getInt("data.id");
    }

    public int ensureMain(String name) {
        Integer id = find(name, null);
        return id != null ? id : create(name, null);
    }

    public int ensureSub(String name, String parentName) {
        int parentId = ensureMain(parentName);
        Integer id = find(name, parentId);
        return id != null ? id : create(name, parentId);
    }

    /** Deletes every category with this name so the test can create it again. */
    public void ensureAbsent(String name) {
        for (Map<String, Object> c : readAll(CATEGORIES)) {
            if (name.equalsIgnoreCase((String) c.get("name"))) {
                delete(asInt(c.get("id")));
            }
        }
    }

    /** Deletes all sub-categories of parentId, except the one named keep (may be null). */
    public void removeChildren(int parentId, String keep) {
        for (Map<String, Object> c : readAll(CATEGORIES)) {
            Integer parent = asInt(c.get("parentId"));
            if (parent != null && parent == parentId && !((String) c.get("name")).equalsIgnoreCase(keep)) {
                delete(asInt(c.get("id")));
            }
        }
    }

    private void delete(int id) {
        removeChildren(id, null);
        setPlantCount(id, 0);
        Response response = asAdmin("DELETE", CATEGORIES + "/" + id, null);
        if (response.statusCode() != 200 && response.statusCode() != 404) {
            throw new IllegalStateException("Cannot clean category " + id + ": " + response.asString()
                    + " -> reset the database (see README).");
        }
    }

    /** Makes the category hold exactly this many plants. */
    public void setPlantCount(int categoryId, int wanted) {
        List<Integer> mine = new ArrayList<>();
        for (Map<String, Object> plant : readAll(PLANTS)) {
            Object id = plant.get("categoryId");
            if (id != null && asInt(id) == categoryId) {
                mine.add(asInt(plant.get("id")));
            }
        }
        for (int i = wanted; i < mine.size(); i++) {
            asAdmin("DELETE", PLANTS + "/" + mine.get(i), null);
        }
        for (int i = mine.size(); i < wanted; i++) {
            String body = "{\"name\":\"Aloe" + categoryId + "x" + i + "\",\"categoryId\":" + categoryId
                    + ",\"price\":100,\"quantity\":10}";
            asAdmin("POST", PLANTS, body).then().statusCode(201);
        }
    }
}
