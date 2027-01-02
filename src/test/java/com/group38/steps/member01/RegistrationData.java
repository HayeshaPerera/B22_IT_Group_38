package com.group38.steps.member01;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

public final class RegistrationData {
    private RegistrationData() {}

    public static Map<String, String> valid() {
        // Both identifiers must stay unique when the suite runs against a persistent database.
        String username = "m01" + UUID.randomUUID().toString().substring(0, 8);
        return new LinkedHashMap<>(Map.of(
                "fullName", "Member One",
                "username", username,
                "email", username + "@example.com",
                "password", "Valid@123",
                "confirmPassword", "Valid@123"));
    }
}
