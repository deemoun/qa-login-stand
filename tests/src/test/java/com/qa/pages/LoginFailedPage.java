package com.qa.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class LoginFailedPage extends BasePage {

    private final By errorTitle = By.cssSelector(".error-title");
    private final By backToLoginButton = By.cssSelector("a.btn-primary");

    public LoginFailedPage(WebDriver driver) {
        super(driver);
    }

    public boolean isAt() {
        return find(errorTitle).isDisplayed();
    }

    public String getErrorMessage() {
        return getText(errorTitle);
    }

    public LoginPage goBackToLogin(String baseUrl) {
        click(backToLoginButton);
        return new LoginPage(driver, baseUrl);
    }
}
