package com.storyverse.client.service;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.storyverse.client.config.AppConfig;
import com.storyverse.client.model.*;
import org.apache.hc.client5.http.classic.methods.*;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.CloseableHttpResponse;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.http.ContentType;
import org.apache.hc.core5.http.io.entity.EntityUtils;
import org.apache.hc.core5.http.io.entity.StringEntity;

import java.io.IOException;
import java.lang.reflect.Type;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ApiService {

    private final Gson gson;
    private final CloseableHttpClient httpClient;
    private String authToken;
    private User currentUser;

    public ApiService() {
        this.gson = new GsonBuilder()
                .registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter())
                .setLenient()
                .create();
        this.httpClient = HttpClients.createDefault();
    }
    
    /**
     * Clean ID string by removing decimal points (e.g., "1.0" -> "1")
     */
    private String cleanId(String id) {
        if (id == null) return null;
        if (id.endsWith(".0")) {
            return id.substring(0, id.length() - 2);
        }
        return id;
    }

    public void setAuthToken(String token) {
        this.authToken = token != null ? token.trim() : null;
    }

    public String getAuthToken() {
        return authToken;
    }

    public void setCurrentUser(User user) {
        this.currentUser = user;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public String getCurrentUserId() {
        return currentUser != null ? currentUser.getId() : null;
    }

    public boolean isAuthenticated() {
        return authToken != null && !authToken.isEmpty();
    }

    public AuthResponse login(String usernameOrEmail, String password) throws IOException {
        Map<String, String> loginData = new HashMap<>();
        loginData.put("usernameOrEmail", usernameOrEmail);
        loginData.put("password", password);

        String response = post(AppConfig.AUTH_LOGIN, gson.toJson(loginData), false);
        return gson.fromJson(response, AuthResponse.class);
    }

    public AuthResponse register(String username, String email, String password, String displayName) throws IOException {
        Map<String, String> registerData = new HashMap<>();
        registerData.put("username", username);
        registerData.put("email", email);
        registerData.put("password", password);
        registerData.put("displayName", displayName);

        String response = post(AppConfig.AUTH_REGISTER, gson.toJson(registerData), false);
        return gson.fromJson(response, AuthResponse.class);
    }

    public List<Story> getPublicStories(int page, int size, String sortBy) throws IOException {
        String url = AppConfig.STORIES + "/public?page=" + page + "&size=" + size + "&sortBy=" + sortBy;
        String response = get(url, false);
        
        if (response == null || response.isEmpty()) {
            return new java.util.ArrayList<>();
        }
        
        Type type = new TypeToken<Map<String, Object>>(){}.getType();
        Map<String, Object> pageData = gson.fromJson(response, type);
        
        if (pageData == null || !pageData.containsKey("content")) {
            return new java.util.ArrayList<>();
        }
        
        String contentJson = gson.toJson(pageData.get("content"));
        Type listType = new TypeToken<List<Story>>(){}.getType();
        List<Story> stories = gson.fromJson(contentJson, listType);
        
        return stories != null ? stories : new java.util.ArrayList<>();
    }

    public Story getStory(String storyId) throws IOException {
        storyId = cleanId(storyId);
        String response = get(AppConfig.STORIES + "/" + storyId, true);
        return gson.fromJson(response, Story.class);
    }

    public Story createStory(Story story) throws IOException {
        String jsonBody = buildStoryRequestJson(story);
        String response = post(AppConfig.STORIES, jsonBody, true);
        return gson.fromJson(response, Story.class);
    }

    public Story updateStory(String storyId, Story story) throws IOException {
        storyId = cleanId(storyId);
        String jsonBody = buildStoryRequestJson(story);
        String response = put(AppConfig.STORIES + "/" + storyId, jsonBody, true);
        return gson.fromJson(response, Story.class);
    }
    
    private String buildStoryRequestJson(Story story) {
        com.google.gson.JsonObject json = new com.google.gson.JsonObject();
        if (story.getTitle() != null) json.addProperty("title", story.getTitle());
        if (story.getDescription() != null) json.addProperty("description", story.getDescription());
        if (story.getCoverImage() != null) json.addProperty("coverImageUrl", story.getCoverImage());
        
        String category = story.getCategory();
        if (category != null && !category.isEmpty()) {
            json.addProperty("category", category);
        }
        
        if (story.getVisibility() != null) json.addProperty("visibility", story.getVisibility());
        
        if (story.getTags() != null && !story.getTags().isEmpty()) {
            com.google.gson.JsonArray tagsArray = new com.google.gson.JsonArray();
            for (String tag : story.getTags()) {
                tagsArray.add(tag);
            }
            json.add("tags", tagsArray);
        }
        
        return json.toString();
    }

    public void deleteStory(String storyId) throws IOException {
        storyId = cleanId(storyId);
        delete(AppConfig.STORIES + "/" + storyId, true);
    }

    public List<Story> getStoriesByAuthor(String authorId, int page, int size) throws IOException {
        String url = AppConfig.STORIES + "/author/" + authorId + "?page=" + page + "&size=" + size;
        String response = get(url, true);
        
        if (response == null || response.isEmpty()) {
            return new java.util.ArrayList<>();
        }
        
        try {
            Map<String, Object> pageData = gson.fromJson(response, Map.class);
            Object contentObj = pageData.get("content");
            
            if (contentObj == null) {
                return new java.util.ArrayList<>();
            }
            
            String contentJson = gson.toJson(contentObj);
            Type listType = new TypeToken<List<Story>>(){}.getType();
            List<Story> stories = gson.fromJson(contentJson, listType);
            
            return stories != null ? stories : new java.util.ArrayList<>();
        } catch (Exception e) {
            return new java.util.ArrayList<>();
        }
    }

    public List<Chapter> getChaptersByStory(String storyId) throws IOException {
        storyId = cleanId(storyId);
        String response = get(AppConfig.CHAPTERS + "/story/" + storyId, true);
        
        if (response == null || response.isEmpty()) {
            return new java.util.ArrayList<>();
        }
        
        Type listType = new TypeToken<List<Chapter>>(){}.getType();
        List<Chapter> chapters = gson.fromJson(response, listType);
        return chapters != null ? chapters : new java.util.ArrayList<>();
    }

    public Chapter getChapter(String chapterId) throws IOException {
        chapterId = cleanId(chapterId);
        String response = get(AppConfig.CHAPTERS + "/" + chapterId, true);
        return gson.fromJson(response, Chapter.class);
    }

    public Chapter createChapter(String storyId, Chapter chapter) throws IOException {
        storyId = cleanId(storyId);
        String response = post(AppConfig.CHAPTERS + "/story/" + storyId, gson.toJson(chapter), true);
        return gson.fromJson(response, Chapter.class);
    }

    public Chapter updateChapter(String chapterId, Chapter chapter) throws IOException {
        chapterId = cleanId(chapterId);
        String response = put(AppConfig.CHAPTERS + "/" + chapterId, gson.toJson(chapter), true);
        return gson.fromJson(response, Chapter.class);
    }

    public void deleteChapter(String chapterId) throws IOException {
        chapterId = cleanId(chapterId);
        delete(AppConfig.CHAPTERS + "/" + chapterId, true);
    }

    public User getUserProfile(String username) throws IOException {
        String response = get(AppConfig.USERS + "/profile/" + username, true);
        return gson.fromJson(response, User.class);
    }

    public User updateUserProfile(User user) throws IOException {
        String response = put(AppConfig.USERS + "/profile", gson.toJson(user), true);
        return gson.fromJson(response, User.class);
    }

    public void followUser(String userId) throws IOException {
        post(AppConfig.USERS + "/follow/" + userId, "", true);
    }

    public void unfollowUser(String userId) throws IOException {
        delete(AppConfig.USERS + "/follow/" + userId, true);
    }

    public List<User> getFollowers(String userId) throws IOException {
        String url = AppConfig.USERS + "/" + userId + "/followers";
        String response = get(url, true);
        Type listType = new TypeToken<List<User>>(){}.getType();
        return gson.fromJson(response, listType);
    }

    public List<User> getFollowing(String userId) throws IOException {
        String url = AppConfig.USERS + "/" + userId + "/following";
        String response = get(url, true);
        Type listType = new TypeToken<List<User>>(){}.getType();
        return gson.fromJson(response, listType);
    }

    public void updateProfile(Map<String, Object> profileData) throws IOException {
        put(AppConfig.USERS + "/profile", gson.toJson(profileData), true);
    }

    public void changePassword(String currentPassword, String newPassword) throws IOException {
        Map<String, String> data = new HashMap<>();
        data.put("currentPassword", currentPassword);
        data.put("newPassword", newPassword);
        put(AppConfig.USERS + "/password", gson.toJson(data), true);
    }

    public void updatePreferences(User.UserPreferences preferences) throws IOException {
        put(AppConfig.USERS + "/preferences", gson.toJson(preferences), true);
    }

    public User.UserPreferences getPreferences() throws IOException {
        String response = get(AppConfig.USERS + "/preferences", true);
        return gson.fromJson(response, User.UserPreferences.class);
    }

    public void updateSettings(Map<String, Object> settings) throws IOException {
        put(AppConfig.USERS + "/settings", gson.toJson(settings), true);
    }

    public Map<String, Object> getSettings() throws IOException {
        String response = get(AppConfig.USERS + "/settings", true);
        Type type = new TypeToken<Map<String, Object>>(){}.getType();
        return gson.fromJson(response, type);
    }

    public Map<String, Object> getUserSettings(String userId) throws IOException {
        String response = get(AppConfig.USERS + "/" + userId + "/settings", true);
        Type type = new TypeToken<Map<String, Object>>(){}.getType();
        return gson.fromJson(response, type);
    }

    public List<Story> searchStories(String query, int page, int size) throws IOException {
        return searchStories(query, page, size, "newest");
    }
    
    public List<Story> searchStories(String query, int page, int size, String sortBy) throws IOException {
        return searchStoriesWithFilters(query, null, null, null, page, size, sortBy);
    }
    
    public List<Story> searchStoriesWithFilters(String keyword, String category, String tag, String author, 
                                                  int page, int size, String sortBy) throws IOException {
        StringBuilder urlBuilder = new StringBuilder(AppConfig.STORIES + "/search?");
        urlBuilder.append("page=").append(page);
        urlBuilder.append("&size=").append(size);
        urlBuilder.append("&sortBy=").append(sortBy);
        
        if (keyword != null && !keyword.trim().isEmpty()) {
            urlBuilder.append("&keyword=").append(java.net.URLEncoder.encode(keyword, "UTF-8"));
        }
        if (category != null && !category.trim().isEmpty()) {
            urlBuilder.append("&category=").append(java.net.URLEncoder.encode(category, "UTF-8"));
        }
        if (tag != null && !tag.trim().isEmpty()) {
            urlBuilder.append("&tag=").append(java.net.URLEncoder.encode(tag, "UTF-8"));
        }
        if (author != null && !author.trim().isEmpty()) {
            urlBuilder.append("&author=").append(java.net.URLEncoder.encode(author, "UTF-8"));
        }
        
        String url = urlBuilder.toString();
        String response = get(url, false);
        
        if (response == null || response.isEmpty()) {
            return new java.util.ArrayList<>();
        }
        
        Type type = new TypeToken<Map<String, Object>>(){}.getType();
        Map<String, Object> pageData = gson.fromJson(response, type);
        
        if (pageData == null || !pageData.containsKey("content")) {
            return new java.util.ArrayList<>();
        }
        
        String contentJson = gson.toJson(pageData.get("content"));
        Type listType = new TypeToken<List<Story>>(){}.getType();
        List<Story> stories = gson.fromJson(contentJson, listType);
        
        return stories != null ? stories : new java.util.ArrayList<>();
    }

    public List<User> searchUsers(String query) throws IOException {
        String url = AppConfig.USERS + "/search?query=" + query;
        String response = get(url, true);
        
        if (response == null || response.isEmpty()) {
            return new java.util.ArrayList<>();
        }
        
        Type listType = new TypeToken<List<User>>(){}.getType();
        return gson.fromJson(response, listType);
    }

    public List<Comment> getCommentsByChapter(String chapterId, int page, int size) throws IOException {
        chapterId = cleanId(chapterId);
        String url = AppConfig.COMMENTS + "/chapter/" + chapterId + "?page=" + page + "&size=" + size;
        String response = get(url, true);
        return parseCommentListFromPage(response);
    }

    public Comment createComment(String chapterId, String content, String parentCommentId) throws IOException {
        chapterId = cleanId(chapterId);
        parentCommentId = cleanId(parentCommentId);
        Map<String, Object> data = new HashMap<>();
        data.put("content", content);
        if (parentCommentId != null) {
            data.put("parentCommentId", parentCommentId);
        }
        String url = AppConfig.COMMENTS + "/chapter/" + chapterId;
        String response = post(url, gson.toJson(data), true);
        return gson.fromJson(response, Comment.class);
    }

    public Comment updateComment(String commentId, String content) throws IOException {
        commentId = cleanId(commentId);
        Map<String, String> data = new HashMap<>();
        data.put("content", content);
        String url = AppConfig.COMMENTS + "/" + commentId;
        String response = put(url, gson.toJson(data), true);
        return gson.fromJson(response, Comment.class);
    }

    public void deleteComment(String commentId) throws IOException {
        commentId = cleanId(commentId);
        delete(AppConfig.COMMENTS + "/" + commentId, true);
    }

    public void rateStory(String storyId, int rating) throws IOException {
        storyId = cleanId(storyId);
        Map<String, Integer> data = new HashMap<>();
        data.put("rating", rating);
        String url = AppConfig.RATINGS + "/story/" + storyId;
        post(url, gson.toJson(data), true);
    }

    public Rating getMyStoryRating(String storyId) throws IOException {
        storyId = cleanId(storyId);
        String url = AppConfig.RATINGS + "/story/" + storyId + "/my";
        try {
            String response = get(url, true);
            return gson.fromJson(response, Rating.class);
        } catch (IOException e) {
            return null;
        }
    }

    public Rating getMyRating(String storyId) throws IOException {
        return getMyStoryRating(storyId);
    }

    public Map<String, Object> getStoryAverageRating(String storyId) throws IOException {
        storyId = cleanId(storyId);
        String url = AppConfig.RATINGS + "/story/" + storyId + "/average";
        String response = get(url, true);
        Type type = new TypeToken<Map<String, Object>>(){}.getType();
        return gson.fromJson(response, type);
    }

    public List<Rating> getStoryRatings(String storyId) throws IOException {
        storyId = cleanId(storyId);
        String url = AppConfig.RATINGS + "/story/" + storyId;
        String response = get(url, true);
        Type listType = new TypeToken<List<Rating>>(){}.getType();
        return gson.fromJson(response, listType);
    }

    public Map<String, Object> getStoryRatings(Integer storyId, int page, int size) throws IOException {
        String url = AppConfig.RATINGS + "/story/" + storyId + "?page=" + page + "&size=" + size;
        String response = get(url, true);
        Type type = new TypeToken<Map<String, Object>>(){}.getType();
        Map<String, Object> result = gson.fromJson(response, type);
        
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> ratingMaps = (List<Map<String, Object>>) result.get("content");
        List<Rating> ratings = new java.util.ArrayList<>();
        for (Map<String, Object> map : ratingMaps) {
            Rating rating = gson.fromJson(gson.toJson(map), Rating.class);
            ratings.add(rating);
        }
        result.put("content", ratings);
        
        return result;
    }

    public void rateChapter(String chapterId, int rating) throws IOException {
        chapterId = cleanId(chapterId);
        Map<String, Integer> data = new HashMap<>();
        data.put("rating", rating);
        String url = AppConfig.RATINGS + "/chapter/" + chapterId;
        post(url, gson.toJson(data), true);
    }

    public Rating getMyChapterRating(String chapterId) throws IOException {
        chapterId = cleanId(chapterId);
        String url = AppConfig.RATINGS + "/chapter/" + chapterId + "/my";
        try {
            String response = get(url, true);
            return gson.fromJson(response, Rating.class);
        } catch (IOException e) {
            return null;
        }
    }

    public Map<String, Object> getChapterAverageRating(String chapterId) throws IOException {
        chapterId = cleanId(chapterId);
        String url = AppConfig.RATINGS + "/chapter/" + chapterId + "/average";
        String response = get(url, true);
        Type type = new TypeToken<Map<String, Object>>(){}.getType();
        return gson.fromJson(response, type);
    }

    public List<Rating> getChapterRatings(String chapterId) throws IOException {
        chapterId = cleanId(chapterId);
        String url = AppConfig.RATINGS + "/chapter/" + chapterId;
        String response = get(url, true);
        Type listType = new TypeToken<List<Rating>>(){}.getType();
        return gson.fromJson(response, listType);
    }

    public Map<String, Object> getChapterRatings(Integer chapterId, int page, int size) throws IOException {
        String url = AppConfig.RATINGS + "/chapter/" + chapterId + "?page=" + page + "&size=" + size;
        String response = get(url, true);
        Type type = new TypeToken<Map<String, Object>>(){}.getType();
        Map<String, Object> result = gson.fromJson(response, type);
        
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> ratingMaps = (List<Map<String, Object>>) result.get("content");
        List<Rating> ratings = new java.util.ArrayList<>();
        for (Map<String, Object> map : ratingMaps) {
            Rating rating = gson.fromJson(gson.toJson(map), Rating.class);
            ratings.add(rating);
        }
        result.put("content", ratings);
        
        return result;
    }

    public List<LibraryItem> getMyLibrary() throws IOException {
        String response = get(AppConfig.LIBRARY, true);
        Type listType = new TypeToken<List<LibraryItem>>(){}.getType();
        return gson.fromJson(response, listType);
    }

    public List<LibraryItem> getLibrary() throws IOException {
        return getMyLibrary();
    }

    public void addToLibrary(String storyId, String category) throws IOException {
        storyId = cleanId(storyId);
        Map<String, String> data = new HashMap<>();
        data.put("status", category);
        post(AppConfig.LIBRARY + "/" + storyId, gson.toJson(data), true);
    }

    public void updateLibraryItem(String storyId, String category) throws IOException {
        storyId = cleanId(storyId);
        Map<String, String> data = new HashMap<>();
        data.put("status", category);
        put(AppConfig.LIBRARY + "/" + storyId, gson.toJson(data), true);
    }

    public void removeFromLibrary(String storyId) throws IOException {
        storyId = cleanId(storyId);
        delete(AppConfig.LIBRARY + "/" + storyId, true);
    }

    public boolean checkInLibrary(String storyId) throws IOException {
        storyId = cleanId(storyId);
        try {
            String response = get(AppConfig.LIBRARY + "/" + storyId + "/check", true);
            Map<String, Object> data = gson.fromJson(response, new TypeToken<Map<String, Object>>(){}.getType());
            return data != null && Boolean.TRUE.equals(data.get("inLibrary"));
        } catch (IOException e) {
            return false;
        }
    }

    public List<Notification> getMyNotifications(int page, int size) throws IOException {
        String url = AppConfig.NOTIFICATIONS + "?page=" + page + "&size=" + size;
        String response = get(url, true);
        return parseNotificationListFromPage(response);
    }

    public List<Notification> getNotifications(int page, int size) throws IOException {
        return getMyNotifications(page, size);
    }

    public long getUnreadNotificationsCount() throws IOException {
        String response = get(AppConfig.NOTIFICATIONS + "/unread/count", true);
        
        if (response == null || response.isEmpty()) {
            return 0;
        }
        
        Map<String, Object> data = gson.fromJson(response, new TypeToken<Map<String, Object>>(){}.getType());
        
        if (data == null || !data.containsKey("count")) {
            return 0;
        }
        
        return ((Number) data.get("count")).longValue();
    }

    public int getUnreadNotificationCount() throws IOException {
        return (int) getUnreadNotificationsCount();
    }

    public void markNotificationAsRead(String notificationId) throws IOException {
        String cleanedId = cleanId(notificationId);
        put(AppConfig.NOTIFICATIONS + "/" + cleanedId + "/read", "", true);
    }

    public void markAllNotificationsAsRead() throws IOException {
        put(AppConfig.NOTIFICATIONS + "/read-all", "", true);
    }

    public void deleteNotification(String notificationId) throws IOException {
        String cleanedId = cleanId(notificationId);
        delete(AppConfig.NOTIFICATIONS + "/" + cleanedId, true);
    }

    public List<Notification> getUnreadNotifications() throws IOException {
        String response = get(AppConfig.NOTIFICATIONS + "/unread", true);
        
        if (response == null || response.isEmpty()) {
            return new java.util.ArrayList<>();
        }
        
        Type listType = new TypeToken<List<Notification>>(){}.getType();
        List<Notification> notifications = gson.fromJson(response, listType);
        return notifications != null ? notifications : new java.util.ArrayList<>();
    }

    public List<Announcement> getActiveAnnouncements() throws IOException {
        String response = get(AppConfig.ANNOUNCEMENTS + "/active", false);
        
        if (response == null || response.isEmpty()) {
            return new java.util.ArrayList<>();
        }
        
        Type listType = new TypeToken<List<Announcement>>(){}.getType();
        List<Announcement> announcements = gson.fromJson(response, listType);
        return announcements != null ? announcements : new java.util.ArrayList<>();
    }

    private List<Comment> parseCommentListFromPage(String response) {
        if (response == null || response.isEmpty()) {
            return new java.util.ArrayList<>();
        }
        
        Type type = new TypeToken<Map<String, Object>>(){}.getType();
        Map<String, Object> pageData = gson.fromJson(response, type);
        
        if (pageData == null || !pageData.containsKey("content")) {
            return new java.util.ArrayList<>();
        }
        
        String contentJson = gson.toJson(pageData.get("content"));
        Type listType = new TypeToken<List<Comment>>(){}.getType();
        List<Comment> comments = gson.fromJson(contentJson, listType);
        
        return comments != null ? comments : new java.util.ArrayList<>();
    }

    private List<Notification> parseNotificationListFromPage(String response) {
        if (response == null || response.isEmpty()) {
            return new java.util.ArrayList<>();
        }
        
        Type type = new TypeToken<Map<String, Object>>(){}.getType();
        Map<String, Object> pageData = gson.fromJson(response, type);
        
        if (pageData == null || !pageData.containsKey("content")) {
            return new java.util.ArrayList<>();
        }
        
        String contentJson = gson.toJson(pageData.get("content"));
        Type listType = new TypeToken<List<Notification>>(){}.getType();
        List<Notification> notifications = gson.fromJson(contentJson, listType);
        
        return notifications != null ? notifications : new java.util.ArrayList<>();
    }

    public Gson getGson() {
        return gson;
    }

    public com.google.gson.JsonObject getAdminStatistics() throws IOException {
        String response = get(AppConfig.ADMIN + "/stats", true);
        return gson.fromJson(response, com.google.gson.JsonObject.class);
    }

    public List<User> getAllUsers(String search) throws IOException {
        String url = AppConfig.ADMIN + "/users";
        if (search != null && !search.isEmpty()) {
            url += "?search=" + search;
        }
        String response = get(url, true);
        Type listType = new TypeToken<List<User>>(){}.getType();
        return gson.fromJson(response, listType);
    }

    public List<Story> getAllStoriesAdmin(String search) throws IOException {
        String url = AppConfig.ADMIN + "/stories";
        if (search != null && !search.isEmpty()) {
            url += "?search=" + search;
        }
        String response = get(url, true);
        Type listType = new TypeToken<List<Story>>(){}.getType();
        return gson.fromJson(response, listType);
    }

    public com.google.gson.JsonArray getAnnouncements() throws IOException {
        String response = get(AppConfig.ADMIN + "/announcements", true);
        return gson.fromJson(response, com.google.gson.JsonArray.class);
    }

    public void banUser(String userId) throws IOException {
        put(AppConfig.ADMIN + "/users/" + userId + "/ban", "", true);
    }

    public void unbanUser(String userId) throws IOException {
        put(AppConfig.ADMIN + "/users/" + userId + "/unban", "", true);
    }

    public void deleteUser(String userId) throws IOException {
        delete(AppConfig.ADMIN + "/users/" + userId, true);
    }

    public void deleteStoryAdmin(String storyId) throws IOException {
        storyId = cleanId(storyId);
        delete(AppConfig.ADMIN + "/stories/" + storyId, true);
    }

    public void updateStoryVisibility(String storyId, String visibility) throws IOException {
        storyId = cleanId(storyId);
        Map<String, String> data = new HashMap<>();
        data.put("visibility", visibility);
        put(AppConfig.ADMIN + "/stories/" + storyId + "/visibility", gson.toJson(data), true);
    }

    public void createAnnouncement(String title, String content) throws IOException {
        Map<String, String> data = new HashMap<>();
        data.put("title", title);
        data.put("content", content);
        post(AppConfig.ADMIN + "/announcements", gson.toJson(data), true);
    }

    public void deleteAnnouncement(String announcementId) throws IOException {
        delete(AppConfig.ADMIN + "/announcements/" + announcementId, true);
    }

    public void updateUser(String userId, Map<String, Object> userData) throws IOException {
        put(AppConfig.ADMIN + "/users/" + userId, gson.toJson(userData), true);
    }

    public void resetUserPassword(String userId, String newPassword) throws IOException {
        Map<String, String> data = new HashMap<>();
        data.put("newPassword", newPassword);
        put(AppConfig.ADMIN + "/users/" + userId + "/reset-password", gson.toJson(data), true);
    }

    public String get(String url) throws IOException {
        return get(url, true);
    }

    public String post(String url, String jsonBody) throws IOException {
        return post(url, jsonBody, true);
    }

    public String put(String url, String jsonBody) throws IOException {
        return put(url, jsonBody, true);
    }

    public void delete(String url) throws IOException {
        delete(url, true);
    }

    private String get(String url, boolean requiresAuth) throws IOException {
        HttpGet request = new HttpGet(url);
        if (requiresAuth && authToken != null) {
            String authHeader = "Bearer " + authToken;
            request.setHeader("Authorization", authHeader);
        }

        try (CloseableHttpResponse response = httpClient.execute(request)) {
            int statusCode = response.getCode();
            String responseBody = EntityUtils.toString(response.getEntity());
            
            if (statusCode >= 200 && statusCode < 300) {
                return responseBody;
            } else {
                String errorMessage = extractErrorMessage(responseBody);
                throw new IOException(errorMessage);
            }
        } catch (org.apache.hc.core5.http.ParseException e) {
            throw new IOException("Error parsing response", e);
        }
    }

    private String post(String url, String jsonBody, boolean requiresAuth) throws IOException {
        HttpPost request = new HttpPost(url);
        request.setEntity(new StringEntity(jsonBody, ContentType.APPLICATION_JSON));
        if (requiresAuth && authToken != null) {
            String authHeader = "Bearer " + authToken;
            request.setHeader("Authorization", authHeader);
        }

        try (CloseableHttpResponse response = httpClient.execute(request)) {
            int statusCode = response.getCode();
            String responseBody = EntityUtils.toString(response.getEntity());
            
            if (statusCode >= 200 && statusCode < 300) {
                return responseBody;
            } else {
                String errorMessage = extractErrorMessage(responseBody);
                throw new IOException(errorMessage);
            }
        } catch (org.apache.hc.core5.http.ParseException e) {
            throw new IOException("Error parsing response", e);
        }
    }

    private String put(String url, String jsonBody, boolean requiresAuth) throws IOException {
        HttpPut request = new HttpPut(url);
        request.setEntity(new StringEntity(jsonBody, ContentType.APPLICATION_JSON));
        if (requiresAuth && authToken != null) {
            request.setHeader("Authorization", "Bearer " + authToken);
        }

        try (CloseableHttpResponse response = httpClient.execute(request)) {
            int statusCode = response.getCode();
            String responseBody = EntityUtils.toString(response.getEntity());
            
            if (statusCode >= 200 && statusCode < 300) {
                return responseBody;
            } else {
                String errorMessage = extractErrorMessage(responseBody);
                throw new IOException(errorMessage);
            }
        } catch (org.apache.hc.core5.http.ParseException e) {
            throw new IOException("Error parsing response", e);
        }
    }

    private void delete(String url, boolean requiresAuth) throws IOException {
        HttpDelete request = new HttpDelete(url);
        if (requiresAuth && authToken != null) {
            request.setHeader("Authorization", "Bearer " + authToken);
        }

        try (CloseableHttpResponse response = httpClient.execute(request)) {
            int statusCode = response.getCode();
            String responseBody = EntityUtils.toString(response.getEntity());
            
            if (statusCode >= 200 && statusCode < 300) {
                return;
            } else {
                String errorMessage = extractErrorMessage(responseBody);
                throw new IOException(errorMessage);
            }
        } catch (org.apache.hc.core5.http.ParseException e) {
            throw new IOException("Error parsing response", e);
        }
    }
    
    /**
     * Extract clean error message from response body
     * Handles both JSON error responses and plain text
     */
    private String extractErrorMessage(String responseBody) {
        if (responseBody == null || responseBody.trim().isEmpty()) {
            return "Wystąpił błąd";
        }
        
        try {
            Type type = new TypeToken<Map<String, Object>>(){}.getType();
            Map<String, Object> errorMap = gson.fromJson(responseBody, type);
            
            if (errorMap != null && errorMap.containsKey("message")) {
                return errorMap.get("message").toString();
            }
        } catch (Exception e) {
        }
        
        return responseBody;
    }

    public String uploadFile(java.io.File file, String type) throws IOException {
        String url = AppConfig.FILES + "/upload";
        
        // Determine content type based on file extension
        org.apache.hc.core5.http.ContentType contentType = org.apache.hc.core5.http.ContentType.APPLICATION_OCTET_STREAM;
        String fileName = file.getName().toLowerCase();
        if (fileName.endsWith(".jpg") || fileName.endsWith(".jpeg")) {
            contentType = org.apache.hc.core5.http.ContentType.IMAGE_JPEG;
        } else if (fileName.endsWith(".png")) {
            contentType = org.apache.hc.core5.http.ContentType.IMAGE_PNG;
        } else if (fileName.endsWith(".gif")) {
            contentType = org.apache.hc.core5.http.ContentType.IMAGE_GIF;
        } else if (fileName.endsWith(".webp")) {
            contentType = org.apache.hc.core5.http.ContentType.create("image/webp");
        }
        
        org.apache.hc.client5.http.entity.mime.MultipartEntityBuilder builder = 
            org.apache.hc.client5.http.entity.mime.MultipartEntityBuilder.create();
        builder.addBinaryBody("file", file, contentType, file.getName());
        builder.addTextBody("type", type, org.apache.hc.core5.http.ContentType.TEXT_PLAIN);
        
        HttpPost request = new HttpPost(url);
        if (authToken != null) {
            request.setHeader("Authorization", "Bearer " + authToken);
        }
        request.setEntity(builder.build());
        
        try (CloseableHttpResponse response = httpClient.execute(request)) {
            int statusCode = response.getCode();
            String responseBody = EntityUtils.toString(response.getEntity());
            
            if (statusCode >= 200 && statusCode < 300) {
                Type type2 = new TypeToken<Map<String, String>>(){}.getType();
                Map<String, String> result = gson.fromJson(responseBody, type2);
                return result.get("fileUrl");
            } else if (statusCode == 401 || statusCode == 403) {
                throw new IOException("Unauthorized: " + responseBody);
            } else {
                throw new IOException("HTTP " + statusCode + ": " + responseBody);
            }
        } catch (org.apache.hc.core5.http.ParseException e) {
            throw new IOException("Error parsing response", e);
        }
    }

    public String getFileUrl(String type, String fileName) {
        return AppConfig.FILES + "/" + type + "/" + fileName;
    }

    public void deleteFile(String type, String fileName) throws IOException {
        String url = AppConfig.FILES + "/" + type + "/" + fileName;
        delete(url, true);
    }

    private static class LocalDateTimeAdapter extends com.google.gson.TypeAdapter<LocalDateTime> {
        @Override
        public void write(com.google.gson.stream.JsonWriter out, LocalDateTime value) throws IOException {
            if (value == null) {
                out.nullValue();
            } else {
                out.value(value.toString());
            }
        }

        @Override
        public LocalDateTime read(com.google.gson.stream.JsonReader in) throws IOException {
            if (in.peek() == com.google.gson.stream.JsonToken.NULL) {
                in.nextNull();
                return null;
            }
            return LocalDateTime.parse(in.nextString());
        }
    }
}
