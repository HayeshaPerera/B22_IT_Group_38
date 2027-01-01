package com.group38.qa.utils;

import com.group38.qa.config.Config;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;

import java.io.File;
import java.time.Duration;

public class DriverManager {
    private static WebDriver driver;

    public static WebDriver getDriver() {
        if (driver == null) {
            String browser = Config.browser();
            if ("edge".equals(browser)) {
                EdgeOptions options = new EdgeOptions();
                if (Config.isHeadless()) {
                    options.addArguments("--headless=new");
                }
                options.addArguments("--window-size=1440,900");
                driver = new EdgeDriver(options);
            } else {
                ChromeOptions options = new ChromeOptions();
                String localChrome = System.getenv("LOCALAPPDATA") + "\\Google\\Chrome\\Application\\chrome.exe";
                if (new File(localChrome).exists()) {
                    options.setBinary(localChrome);
                }
                if (Config.isHeadless()) {
                    options.addArguments("--headless=new");
                }
                options.addArguments("--window-size=1440,900");
                driver = new ChromeDriver(options);
            }
            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(2));
        }
        return driver;
    }

    public static void quitDriver() {
        if (driver != null) {
            try {
                driver.quit();
            } finally {
                driver = null;
            }
        }
    }
}
