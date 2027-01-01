package com.group38.qa.hooks;

import com.group38.qa.utils.ApiHelper;
import com.group38.qa.utils.DriverManager;
import io.cucumber.java.After;
import io.cucumber.java.Scenario;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;

public class Hooks {

    @After("@ui")
    public void tearDownUi(Scenario scenario) {
        try {
            if (scenario.isFailed()) {
                byte[] screenshot = ((TakesScreenshot) DriverManager.getDriver())
                        .getScreenshotAs(OutputType.BYTES);
                scenario.attach(screenshot, "image/png", "Failure Screenshot");
            }
        } catch (Exception ignored) {
        } finally {
            DriverManager.quitDriver();
        }
    }

    @After(order = 0)
    public void cleanUpTestData() {
        ApiHelper.cleanupAllTrackedData();
    }
}
