package com.group38.support.M2_225101X;

import io.restassured.response.Response;
import org.openqa.selenium.WebDriver;

import java.util.HashMap;
import java.util.Map;

/** Data shared between step classes during ONE scenario (PicoContainer creates it). */
public class World {
    public WebDriver driver;
    public Response response;
    public String token;
    public int countBefore;
    public final Map<String, Integer> ids = new HashMap<>();

    /** Replaces {id:Garden} with the real id of the category called Garden. */
    public String fill(String text) {
        for (Map.Entry<String, Integer> entry : ids.entrySet()) {
            text = text.replace("{id:" + entry.getKey() + "}", String.valueOf(entry.getValue()));
        }
        return text;
    }
}
