package com.qa.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class LoginPage extends BasePage {

    private final String baseUrl;
    private final By usernameInput = By.id("username");
    private final By passwordInput = By.id("password");
    private final By loginButton = By.cssSelector("button.loginClass");

    public LoginPage(WebDriver driver, String baseUrl) {
        super(driver);
        this.baseUrl = baseUrl;
    }

    public void open() {
        openUrl(baseUrl + "/login");
    }

    public UserDetailsPage loginAs(String username, String password) {
        type(usernameInput, username);
        type(passwordInput, password);
        click(loginButton);
        return new UserDetailsPage(driver);
    }

    public UserDetailsPage loginWithEmptyCredentials() {
        type(usernameInput, "");
        type(passwordInput, "");
        click(loginButton);
        return new UserDetailsPage(driver);
    }

    public LoginFailedPage loginWithInvalidCredentials(String username, String password) {
        type(usernameInput, username);
        type(passwordInput, password);
        click(loginButton);
        return new LoginFailedPage(driver);
    }

    public boolean isAt() {
        return driver.getCurrentUrl().contains("/login") && find(loginButton).isDisplayed();
    }
}
