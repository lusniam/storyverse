package com.storyverse.e2e;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.storyverse.config.TestContainersConfiguration;
import com.storyverse.dto.*;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.http.*;
import org.springframework.test.context.ActiveProfiles;

import java.util.Arrays;
import java.util.HashSet;

import static org.assertj.core.api.Assertions.*;

/**
 * End-to-End integration tests using TestContainers MySQL.
 * Tests complete user workflows from registration to story creation.
 * Runs with real server on random port.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import(TestContainersConfiguration.class)
@ActiveProfiles("integration")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class EndToEndIntegrationTest {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    private String baseUrl;
    private String authToken;
    private String username;

    @BeforeEach
    void setUp() {
        baseUrl = "http://localhost:" + port + "/api";
        username = "e2euser_" + System.currentTimeMillis();
    }

    @Test
    @Order(1)
    void completeUserJourney_RegisterLoginCreateStory() throws Exception {
        String plainPassword = "SecurePassword123!";
        String encryptedPassword = PasswordEncryptionHelper.encryptPassword(plainPassword);
        
        RegisterRequest registerRequest = new RegisterRequest();
        registerRequest.setUsername(username);
        registerRequest.setEmail(username + "@example.com");
        registerRequest.setPassword(encryptedPassword);
        registerRequest.setDisplayName("E2E Test User");

        ResponseEntity<String> registerResponse = restTemplate.postForEntity(
                baseUrl + "/auth/register",
                registerRequest,
                String.class
        );

        if (registerResponse.getStatusCode() != HttpStatus.OK) {
            System.out.println("Registration failed!");
            System.out.println("Status: " + registerResponse.getStatusCode());
            System.out.println("Body: " + registerResponse.getBody());
        }

        assertThat(registerResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(registerResponse.getBody()).isNotNull();
        
        AuthResponse authResponse = objectMapper.readValue(registerResponse.getBody(), AuthResponse.class);
        assertThat(authResponse.getToken()).isNotNull();
        authToken = authResponse.getToken();

        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setUsernameOrEmail(username);
        loginRequest.setPassword(encryptedPassword);

        ResponseEntity<AuthResponse> loginResponse = restTemplate.postForEntity(
                baseUrl + "/auth/login",
                loginRequest,
                AuthResponse.class
        );

        assertThat(loginResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(loginResponse.getBody()).isNotNull();
        assertThat(loginResponse.getBody().getToken()).isNotNull();
        
        authToken = loginResponse.getBody().getToken();

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(authToken);
        HttpEntity<?> requestEntity = new HttpEntity<>(headers);

        ResponseEntity<UserProfileResponse> profileResponse = restTemplate.exchange(
                baseUrl + "/users/profile/" + username,
                HttpMethod.GET,
                requestEntity,
                UserProfileResponse.class
        );

        assertThat(profileResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(profileResponse.getBody()).isNotNull();
        assertThat(profileResponse.getBody().getUsername()).isEqualTo(username);

        StoryRequest storyRequest = new StoryRequest();
        storyRequest.setTitle("E2E Test Story");
        storyRequest.setDescription("Story created during end-to-end testing");
        storyRequest.setVisibility("public_");
        storyRequest.setCategory("Fantasy");
        storyRequest.setTags(new HashSet<>(Arrays.asList("test", "e2e")));

        HttpEntity<StoryRequest> storyEntity = new HttpEntity<>(storyRequest, headers);

        ResponseEntity<StoryResponse> storyResponse = restTemplate.exchange(
                baseUrl + "/stories",
                HttpMethod.POST,
                storyEntity,
                StoryResponse.class
        );

        assertThat(storyResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(storyResponse.getBody()).isNotNull();
        assertThat(storyResponse.getBody().getTitle()).isEqualTo("E2E Test Story");
        assertThat(storyResponse.getBody().getAuthorName()).isEqualTo(username);

        Integer storyId = storyResponse.getBody().getId();

        ResponseEntity<StoryResponse> getStoryResponse = restTemplate.exchange(
                baseUrl + "/stories/" + storyId,
                HttpMethod.GET,
                requestEntity,
                StoryResponse.class
        );

        assertThat(getStoryResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(getStoryResponse.getBody()).isNotNull();
        assertThat(getStoryResponse.getBody().getTitle()).isEqualTo("E2E Test Story");

        storyRequest.setTitle("Updated E2E Story");
        storyRequest.setDescription("Updated description");

        HttpEntity<StoryRequest> updateEntity = new HttpEntity<>(storyRequest, headers);

        ResponseEntity<StoryResponse> updateResponse = restTemplate.exchange(
                baseUrl + "/stories/" + storyId,
                HttpMethod.PUT,
                updateEntity,
                StoryResponse.class
        );

        assertThat(updateResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(updateResponse.getBody()).isNotNull();
        assertThat(updateResponse.getBody().getTitle()).isEqualTo("Updated E2E Story");

        ResponseEntity<MessageResponse> deleteResponse = restTemplate.exchange(
                baseUrl + "/stories/" + storyId,
                HttpMethod.DELETE,
                requestEntity,
                MessageResponse.class
        );

        assertThat(deleteResponse.getStatusCode()).isEqualTo(HttpStatus.OK);

        ResponseEntity<StoryResponse> verifyDeleteResponse = restTemplate.exchange(
                baseUrl + "/stories/" + storyId,
                HttpMethod.GET,
                requestEntity,
                StoryResponse.class
        );

        assertThat(verifyDeleteResponse.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    @Order(2)
    void unauthenticatedAccess_ShouldBeForbidden() {
        StoryRequest storyRequest = new StoryRequest();
        storyRequest.setTitle("Unauthorized Story");
        storyRequest.setDescription("Should not be created");
        storyRequest.setVisibility("public_");
        storyRequest.setCategory("Fantasy");

        ResponseEntity<String> response = restTemplate.postForEntity(
                baseUrl + "/stories",
                storyRequest,
                String.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
    }

    @Test
    @Order(3)
    void invalidCredentials_ShouldReturnBadRequest() {
        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setUsernameOrEmail("nonexistent");
        loginRequest.setPassword(PasswordEncryptionHelper.encryptPassword("wrongpassword"));

        ResponseEntity<String> response = restTemplate.postForEntity(
                baseUrl + "/auth/login",
                loginRequest,
                String.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    @Order(4)
    void duplicateRegistration_ShouldFail() {
        String testUsername = "duplicate_" + System.currentTimeMillis();
        String encryptedPassword = PasswordEncryptionHelper.encryptPassword("Password123!");
        
        RegisterRequest request1 = new RegisterRequest();
        request1.setUsername(testUsername);
        request1.setEmail(testUsername + "@example.com");
        request1.setPassword(encryptedPassword);
        request1.setDisplayName("First User");

        ResponseEntity<AuthResponse> response1 = restTemplate.postForEntity(
                baseUrl + "/auth/register",
                request1,
                AuthResponse.class
        );

        assertThat(response1.getStatusCode()).isEqualTo(HttpStatus.OK);

        RegisterRequest request2 = new RegisterRequest();
        request2.setUsername(testUsername);
        request2.setEmail("different@example.com");
        request2.setPassword(encryptedPassword);
        request2.setDisplayName("Second User");

        ResponseEntity<String> response2 = restTemplate.postForEntity(
                baseUrl + "/auth/register",
                request2,
                String.class
        );

        assertThat(response2.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }
}
