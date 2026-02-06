package com.storyverse.client.config;

public class AppConfig {
    // public static final String BASE_URL = System.getProperty("api.url", "http://localhost:8080");
    public static final String BASE_URL = System.getProperty("api.url", "https://story-backend.wwservices.org");
    
    // Endpoints
    public static final String AUTH_LOGIN = BASE_URL + "/api/auth/login";
    public static final String AUTH_REGISTER = BASE_URL + "/api/auth/register";
    public static final String AUTH_ME = BASE_URL + "/api/auth/me";
    
    public static final String USERS = BASE_URL + "/api/users";
    public static final String STORIES = BASE_URL + "/api/stories";
    public static final String CHAPTERS = BASE_URL + "/api/chapters";
    public static final String COMMENTS = BASE_URL + "/api/comments";
    public static final String RATINGS = BASE_URL + "/api/ratings";
    public static final String LIBRARY = BASE_URL + "/api/library";
    public static final String NOTIFICATIONS = BASE_URL + "/api/notifications";
    public static final String FILES = BASE_URL + "/api/files";
    public static final String ADMIN = BASE_URL + "/api/admin";
    public static final String ANNOUNCEMENTS = BASE_URL + "/api/announcements";
}
