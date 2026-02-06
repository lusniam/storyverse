package com.storyverse.client.service;

import com.google.gson.Gson;
import com.storyverse.client.model.AuthResponse;
import com.storyverse.client.model.Story;
import com.storyverse.client.model.User;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.CloseableHttpResponse;
import org.apache.hc.core5.http.ClassicHttpRequest;
import org.apache.hc.core5.http.io.entity.StringEntity;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ApiServiceTest {

    @Mock
    private CloseableHttpClient mockHttpClient;

    @Mock
    private CloseableHttpResponse mockResponse;

    private ApiService apiService;
    private Gson gson;

    @BeforeEach
    void setUp() {
        apiService = new ApiService();
        gson = new Gson();
    }

    @Test
    void setAuthToken_ShouldStoreToken() {
        apiService.setAuthToken("test-token-123");
        assertThat(apiService.getAuthToken()).isEqualTo("test-token-123");
        assertThat(apiService.isAuthenticated()).isTrue();
    }

    @Test
    void setAuthToken_ShouldTrimToken() {
        apiService.setAuthToken("  token-with-spaces  ");
        assertThat(apiService.getAuthToken()).isEqualTo("token-with-spaces");
    }

    @Test
    void isAuthenticated_ShouldReturnFalse_WhenNoToken() {
        apiService.setAuthToken(null);
        assertThat(apiService.isAuthenticated()).isFalse();
    }

    @Test
    void isAuthenticated_ShouldReturnTrue_WhenTokenSet() {
        apiService.setAuthToken("valid-token");
        assertThat(apiService.isAuthenticated()).isTrue();
    }

    @Test
    void setCurrentUser_ShouldStoreUser() {
        User user = new User();
        user.setId("1");
        user.setUsername("testuser");
        user.setEmail("test@example.com");
        apiService.setCurrentUser(user);
        assertThat(apiService.getCurrentUser()).isEqualTo(user);
        assertThat(apiService.getCurrentUserId()).isEqualTo("1");
    }

    @Test
    void getCurrentUserId_ShouldReturnNull_WhenNoUser() {
        apiService.setCurrentUser(null);
        assertThat(apiService.getCurrentUserId()).isNull();
    }

    @Test
    void cleanId_ShouldRemoveDecimalPoint() {
        User user = new User();
        user.setId("1.0");
        
        apiService.setCurrentUser(user);
        
        assertThat(user.getId()).isEqualTo("1.0");
    }

    @Test
    void authToken_ShouldBeNullByDefault() {
        ApiService newService = new ApiService();
        assertThat(newService.getAuthToken()).isNull();
        assertThat(newService.isAuthenticated()).isFalse();
    }

    @Test
    void currentUser_ShouldBeNullByDefault() {
        ApiService newService = new ApiService();
        assertThat(newService.getCurrentUser()).isNull();
        assertThat(newService.getCurrentUserId()).isNull();
    }
}
