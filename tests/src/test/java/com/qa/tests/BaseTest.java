package com.qa.tests;

import com.qa.utils.ApiUtils;
import com.qa.utils.DriverFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.openqa.selenium.WebDriver;

import java.time.Duration;

public abstract class BaseTest {

    protected WebDriver driver;
    protected ApiUtils apiUtils;
    protected String baseUrl;

    @BeforeEach
    void setUp() {
        baseUrl = System.getenv().getOrDefault("APP_BASE_URL", "http://127.0.0.1:5000");
        driver = DriverFactory.createDriver();
        apiUtils = new ApiUtils(baseUrl);
        apiUtils.waitForAppReady(Duration.ofSeconds(30));
    }

    @AfterEach
    void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}
