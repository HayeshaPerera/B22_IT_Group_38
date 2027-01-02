package com.group38.support.M2_225101X;

import io.cucumber.java.After;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

/** Code that runs before and after scenarios. */
public class Hooks {
    private final World world;

    public Hooks(World world) {
        this.world = world;
    }

    /** A browser is opened only for @UI scenarios. Each scenario gets a fresh one. */
    @Before("@UI")
    public void openBrowser() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--window-size=1400,900");
        if (Boolean.getBoolean("headless")) {
            options.addArguments("--headless=new");
        }
        world.driver = new ChromeDriver(options);
    }

    @After("@UI")
    public void closeBrowser(Scenario scenario) {
        if (world.driver == null) {
            return;
        }
        if (scenario.isFailed()) {
            byte[] image = ((TakesScreenshot) world.driver).getScreenshotAs(OutputType.BYTES);
            scenario.attach(image, "image/png", "screenshot");
        }
        world.driver.quit();
    }
}
