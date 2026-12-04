package com.basespringboot;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "spring.datasource.url=jdbc:h2:mem:base_test;DB_CLOSE_DELAY=-1;MODE=PostgreSQL",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "app.security.jwt.secret=test-only-signing-secret-with-32-bytes",
        "app.bootstrap-admin.username=test-admin",
        "app.bootstrap-admin.password=test-admin-password-123"
})
class BaseSpringBootApplicationTests {

    private static final HttpClient HTTP_CLIENT = HttpClient.newHttpClient();

    @LocalServerPort
    private int port;

    @Test
        void contextLoads() {
    }

    @Test
    void apiRequiresTokenAndAcceptsValidLoginToken() throws Exception {
        assertEquals(401, send("GET", "/characters", null, null).statusCode());

        String token = login("test-admin", "test-admin-password-123");

        assertEquals(200, send("GET", "/characters", null, token).statusCode());
    }

    @Test
    void onlyAdminCanCreateUsers() throws Exception {
        assertEquals(401, send(
                "POST",
                "/auth/users",
                "{\"username\":\"unauthorized-user\",\"password\":\"long-enough-password\"}",
                null).statusCode());

        String token = login("test-admin", "test-admin-password-123");
        String username = "user-" + UUID.randomUUID().toString().substring(0, 8);

        HttpResponse<String> response = send(
                "POST",
                "/auth/users",
                "{\"username\":\"" + username + "\",\"password\":\"long-enough-password\"}",
                token);
        assertEquals(201, response.statusCode());
        assertTrue(response.body().contains("\"username\":\"" + username + "\""));
        assertTrue(response.body().contains("\"role\":\"USER\""));

        String userToken = login(username, "long-enough-password");
        assertEquals(403, send(
                "POST",
                "/auth/users",
                "{\"username\":\"another-user\",\"password\":\"long-enough-password\"}",
                userToken).statusCode());
    }

    private String login(String username, String password) throws Exception {
        HttpResponse<String> response = send(
                "POST",
                "/auth/login",
                "{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}",
                null);
        assertEquals(200, response.statusCode());
        assertTrue(response.body().contains("\"tokenType\":\"Bearer\""));

        Matcher tokenMatcher = Pattern.compile("\"accessToken\"\\s*:\\s*\"([^\"]+)\"")
                .matcher(response.body());
        assertTrue(tokenMatcher.find(), "Login response should contain an access token");
        return tokenMatcher.group(1);
    }

    private HttpResponse<String> send(String method, String path, String body, String token) throws Exception {
        HttpRequest.Builder request = HttpRequest.newBuilder()
                .uri(URI.create("http://localhost:" + port + path));
        if (body != null) {
            request.header("Content-Type", "application/json");
        }
        if (token != null) {
            request.header("Authorization", "Bearer " + token);
        }
        request.method(method, body == null
                ? HttpRequest.BodyPublishers.noBody()
                : HttpRequest.BodyPublishers.ofString(body));
        return HTTP_CLIENT.send(request.build(), HttpResponse.BodyHandlers.ofString());
    }
}
