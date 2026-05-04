package com.qa.utils;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import java.time.Duration;
import java.time.Instant;

public class ApiUtils {

    private static final String API_KEY = "QASCHOOL";
    private final HttpClient client;
    private final String baseUrl;

    public ApiUtils(String baseUrl) {
        this.baseUrl = trimTrailingSlash(baseUrl);
        this.client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }

    public void waitForAppReady(Duration timeout) {
        Instant deadline = Instant.now().plus(timeout);
        while (Instant.now().isBefore(deadline)) {
            try {
                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create(buildApiUrl("/health")))
                        .timeout(Duration.ofSeconds(5))
                        .GET()
                        .build();
                HttpResponse<String> response = client.send(request, BodyHandlers.ofString());
                if (response.statusCode() == 200 && response.body().contains("\"status\":\"OK\"")) {
                    return;
                }
            } catch (IOException | InterruptedException ignored) {
                // continue retrying until deadline
            }
            sleep(1000);
        }
        throw new IllegalStateException("Application did not become available within " + timeout.getSeconds() + " seconds");
    }

    public void createUser(String username,
                           String password,
                           String name,
                           String jobTitle,
                           int age,
                           String description,
                           double balance,
                           boolean admin,
                           boolean userLocked) {
        deleteUserIfExists(username);
        String body = TestUtils.buildUserJson(username, password, name, jobTitle, age, description, balance, admin, userLocked);
        HttpResponse<String> response = sendRequest("POST", buildApiUrl("/api/users"), body);
        if (response.statusCode() != 201) {
            throw new IllegalStateException("Failed to create user: " + response.statusCode() + " " + response.body());
        }
    }

    public void deleteUser(String username) {
        HttpResponse<String> response = sendRequest("DELETE", buildApiUrl("/api/users/" + username), "");
        if (response.statusCode() == 403) {
            throw new IllegalStateException("Cannot delete readonly user: " + username);
        }
        if (response.statusCode() != 200 && response.statusCode() != 404) {
            throw new IllegalStateException("Unexpected delete response: " + response.statusCode() + " " + response.body());
        }
    }

    public void deleteUserIfExists(String username) {
        try {
            deleteUser(username);
        } catch (IllegalStateException ignored) {
            // ignore missing user or other cleanup issues
        }
    }

    private HttpResponse<String> sendRequest(String method, String url, String body) {
        try {
            HttpRequest.Builder requestBuilder = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofSeconds(10))
                    .header("Content-Type", "application/json");
            if ("POST".equals(method)) {
                requestBuilder.POST(BodyPublishers.ofString(body));
            } else if ("DELETE".equals(method)) {
                requestBuilder.DELETE();
            } else {
                requestBuilder.method(method, BodyPublishers.ofString(body));
            }
            return client.send(requestBuilder.build(), BodyHandlers.ofString());
        } catch (IOException | InterruptedException e) {
            throw new IllegalStateException("API call failed: " + e.getMessage(), e);
        }
    }

    private String buildApiUrl(String path) {
        return baseUrl + path + "?API_KEY=" + API_KEY;
    }

    private static String trimTrailingSlash(String url) {
        if (url == null || url.isBlank()) {
            return "";
        }
        return url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
    }

    private void sleep(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException ignored) {
            Thread.currentThread().interrupt();
        }
    }
}
