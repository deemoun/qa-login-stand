package com.qa.tests;

import com.qa.pages.LoginFailedPage;
import com.qa.pages.LoginPage;
import com.qa.pages.UserDetailsPage;
import com.qa.utils.TestUtils;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class LoginTests extends BaseTest {

    @Test
    void successfulLoginShowsUserDetails() {
        String username = TestUtils.generateUsername("qauser");
        String password = "password123";
        apiUtils.createUser(username, password, "Автоматизатор Тестович", "Тестировщик", 34,
                "Тестовый профиль", 123.45, false, false);

        LoginPage loginPage = new LoginPage(driver, baseUrl);
        loginPage.open();
        UserDetailsPage userDetailsPage = loginPage.loginAs(username, password);

        Assertions.assertTrue(userDetailsPage.isAt(username));
        Assertions.assertEquals("Автоматизатор Тестович", userDetailsPage.getDetailValue("Имя"));
        Assertions.assertEquals("Тестировщик", userDetailsPage.getDetailValue("Должность"));
        Assertions.assertEquals("123.45", userDetailsPage.getDetailValue("Баланс"));
        Assertions.assertEquals("Пользователь", userDetailsPage.getRoleValue());

        apiUtils.deleteUser(username);
    }

    @Test
    void invalidPasswordDisplaysLoginFailedPage() {
        String username = TestUtils.generateUsername("qauser");
        String password = "password123";
        apiUtils.createUser(username, password, "Автоматизатор Тестович", "Тестировщик", 34,
                "Неверный пароль тест", 99.99, false, false);

        LoginPage loginPage = new LoginPage(driver, baseUrl);
        loginPage.open();
        LoginFailedPage failedPage = loginPage.loginWithInvalidCredentials(username, "wrong-password");

        Assertions.assertTrue(failedPage.isAt());
        Assertions.assertTrue(failedPage.getErrorMessage().contains("Вход не выполнен"));

        apiUtils.deleteUser(username);
    }

    @Test
    void emptyCredentialsRedirectsToAdminProfileBug() {
        String adminUsername = "admin";
        String adminPassword = TestUtils.generateUsername("adminpass");
        apiUtils.createUser(adminUsername, adminPassword, "Админ Тест", "Администратор", 40,
                "Админский профиль", 500.00, true, false);

        LoginPage loginPage = new LoginPage(driver, baseUrl);
        loginPage.open();
        UserDetailsPage userDetailsPage = loginPage.loginWithEmptyCredentials();

        Assertions.assertTrue(userDetailsPage.isAt(adminUsername));
        Assertions.assertEquals("Админ Тест", userDetailsPage.getDetailValue("Имя"));
        Assertions.assertEquals("Администратор", userDetailsPage.getRoleValue());

        apiUtils.deleteUser(adminUsername);
    }

    @Test
    void logoutReturnsToLoginPage() {
        String username = TestUtils.generateUsername("qauser");
        String password = "password123";
        apiUtils.createUser(username, password, "Автоматизатор Тестович", "Тестировщик", 34,
                "Проверка выхода", 12.34, false, false);

        LoginPage loginPage = new LoginPage(driver, baseUrl);
        loginPage.open();
        UserDetailsPage userDetailsPage = loginPage.loginAs(username, password);
        LoginPage returnedLoginPage = userDetailsPage.logout(baseUrl);

        Assertions.assertTrue(returnedLoginPage.isAt());

        apiUtils.deleteUser(username);
    }
}
