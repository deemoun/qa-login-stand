package com.qa.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class UserDetailsPage extends BasePage {

    private final By profileTitle = By.cssSelector(".profile-title");
    private final By logoutLink = By.cssSelector(".logout-wrap a");

    public UserDetailsPage(WebDriver driver) {
        super(driver);
    }

    public boolean isAt(String username) {
        return getProfileTitle().contains("@" + username);
    }

    public String getProfileTitle() {
        return getText(profileTitle);
    }

    public String getDetailValue(String label) {
        By locator = By.xpath("//div[contains(@class, 'detail-row')][span[text()='" + label + "']]/p | //div[contains(@class, 'detail-row')][span[text()='" + label + "']]/span");
        return getText(locator);
    }

    public String getRoleValue() {
        By locator = By.xpath("//div[contains(@class, 'detail-row')][span[text()='Права']]/span");
        return getText(locator);
    }

    public LoginPage logout(String baseUrl) {
        click(logoutLink);
        return new LoginPage(driver, baseUrl);
    }
}
