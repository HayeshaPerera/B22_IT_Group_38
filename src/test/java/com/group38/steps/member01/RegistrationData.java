package com.group38.steps.member01;

import com.group38.api.CategoryApi;
import com.group38.support.Config;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;

public final class RegistrationData {
    private RegistrationData() {}

    public static Map<String, String> valid() {
        // Both identifiers must stay unique when the suite runs against a persistent database.
        String username = "m01" + UUID.randomUUID().toString().substring(0, 8);
        Map<String, String> fields = new LinkedHashMap<>();
        fields.put("fullName", "Member One");
        fields.put("email", username + "@example.com");
        fields.put("username", username);
        fields.put("password", "Valid@123");
        fields.put("confirmPassword", "Valid@123");
        return fields;
    }

    public static void setField(Map<String, String> account, String field, String value) {
        account.put(field, value);
        if (field.equals("password") && !value.isEmpty()) {
            account.put("confirmPassword", value);
        }
    }

    public static void verifyAbsent(Map<String, String> account, String invalidField) {
        // Search by the untouched identifier, even when the submitted value belongs to a seeded user.
        String key = invalidField.equals("username") ? "email" : "username";
        given().baseUri(Config.BASE_URL).auth().oauth2(CategoryApi.adminLogin())
                .queryParam("search", account.get(key))
                .get("/api/admin/users").then().statusCode(200)
                .body("data.totalElements", equalTo(0));
    }
}
