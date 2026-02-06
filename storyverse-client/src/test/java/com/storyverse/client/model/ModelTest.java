package com.storyverse.client.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.*;

class UserTest {

    @Test
    void user_ShouldHaveGettersAndSetters() {
        User user = new User();
        user.setId("1");
        user.setUsername("testuser");
        user.setEmail("test@example.com");
        user.setDisplayName("Test User");
        user.setBio("Test bio");
        user.setAvatar("avatar.jpg");
        user.setRole("user");
        user.setBanned(false);
        assertThat(user.getId()).isEqualTo("1");
        assertThat(user.getUsername()).isEqualTo("testuser");
        assertThat(user.getEmail()).isEqualTo("test@example.com");
        assertThat(user.getDisplayName()).isEqualTo("Test User");
        assertThat(user.getBio()).isEqualTo("Test bio");
        assertThat(user.getAvatar()).isEqualTo("avatar.jpg");
        assertThat(user.getRole()).isEqualTo("user");
        assertThat(user.isBanned()).isFalse();
    }

    @Test
    void user_ShouldHandleNullValues() {
        User user = new User();
        user.setDisplayName(null);
        user.setBio(null);
        user.setAvatar(null);
        assertThat(user.getDisplayName()).isNull();
        assertThat(user.getBio()).isNull();
        assertThat(user.getAvatar()).isNull();
    }

    @Test
    void user_ShouldHandleTimestamps() {
        User user = new User();
        LocalDateTime now = LocalDateTime.now();
        user.setCreatedAt(now);
        assertThat(user.getCreatedAt()).isEqualTo(now);
    }

    @Test
    void user_BannedStatus_ShouldDefaultToFalse() {
        User user = new User();

        assertThat(user.isBanned()).isFalse();
    }
}

class StoryTest {

    @Test
    void story_ShouldHaveGettersAndSetters() {
        Story story = new Story();
        story.setId("1");
        story.setTitle("Test Story");
        story.setDescription("Test Description");
        story.setAuthorId("10");
        story.setAuthorName("author");
        story.setAuthorDisplayName("Author Name");
        story.setVisibility("public_");
        story.setCoverImage("cover.jpg");
        story.setChapterCount(5);
        story.setViews(100);
        story.setAverageRating(4.5);
        story.setLiked(true);
        assertThat(story.getId()).isEqualTo("1");
        assertThat(story.getTitle()).isEqualTo("Test Story");
        assertThat(story.getDescription()).isEqualTo("Test Description");
        assertThat(story.getAuthorId()).isEqualTo("10");
        assertThat(story.getAuthorName()).isEqualTo("author");
        assertThat(story.getAuthorDisplayName()).isEqualTo("Author Name");
        assertThat(story.getVisibility()).isEqualTo("public_");
        assertThat(story.getCoverImage()).isEqualTo("cover.jpg");
        assertThat(story.getChapterCount()).isEqualTo(5);
        assertThat(story.getViews()).isEqualTo(100);
        assertThat(story.getAverageRating()).isEqualTo(4.5);
        assertThat(story.isLiked()).isTrue();
    }

    @Test
    void story_ShouldHandleNullValues() {
        Story story = new Story();
        story.setDescription(null);
        story.setCoverImage(null);
        story.setAuthorDisplayName(null);
        assertThat(story.getDescription()).isNull();
        assertThat(story.getCoverImage()).isNull();
        assertThat(story.getAuthorDisplayName()).isNull();
    }

    @Test
    void story_ShouldHandleTimestamps() {
        Story story = new Story();
        LocalDateTime now = LocalDateTime.now();
        story.setCreatedAt(now);
        story.setUpdatedAt(now);
        assertThat(story.getCreatedAt()).isEqualTo(now);
        assertThat(story.getUpdatedAt()).isEqualTo(now);
    }

    @Test
    void story_NumericFields_ShouldHandleZero() {
        Story story = new Story();
        story.setChapterCount(0);
        story.setViews(0);
        story.setAverageRating(0.0);
        assertThat(story.getChapterCount()).isEqualTo(0);
        assertThat(story.getViews()).isEqualTo(0);
        assertThat(story.getAverageRating()).isEqualTo(0.0);
    }
}

class ChapterTest {

    @Test
    void chapter_ShouldHaveGettersAndSetters() {
        Chapter chapter = new Chapter();
        chapter.setId("1");
        chapter.setStoryId("10");
        chapter.setTitle("Chapter 1");
        chapter.setContent("Chapter content");
        chapter.setChapterNumber(1);
        assertThat(chapter.getId()).isEqualTo("1");
        assertThat(chapter.getStoryId()).isEqualTo("10");
        assertThat(chapter.getTitle()).isEqualTo("Chapter 1");
        assertThat(chapter.getContent()).isEqualTo("Chapter content");
        assertThat(chapter.getChapterNumber()).isEqualTo(1);
    }

    @Test
    void chapter_ShouldHandleTimestamps() {
        Chapter chapter = new Chapter();
        LocalDateTime now = LocalDateTime.now();
        chapter.setCreatedAt(now);
        chapter.setUpdatedAt(now);
        assertThat(chapter.getCreatedAt()).isEqualTo(now);
        assertThat(chapter.getUpdatedAt()).isEqualTo(now);
    }
}

class CommentTest {

    @Test
    void comment_ShouldHaveGettersAndSetters() {
        Comment comment = new Comment();
        comment.setId("1");
        comment.setStoryId("10");
        comment.setAuthorId("5");
        comment.setAuthorUsername("commenter");
        comment.setAuthorDisplayName("Commenter Name");
        comment.setContent("Great story!");
        assertThat(comment.getId()).isEqualTo("1");
        assertThat(comment.getStoryId()).isEqualTo("10");
        assertThat(comment.getAuthorId()).isEqualTo("5");
        assertThat(comment.getAuthorUsername()).isEqualTo("commenter");
        assertThat(comment.getAuthorDisplayName()).isEqualTo("Commenter Name");
        assertThat(comment.getContent()).isEqualTo("Great story!");
    }

    @Test
    void comment_ShouldHandleTimestamp() {
        Comment comment = new Comment();
        LocalDateTime now = LocalDateTime.now();
        comment.setCreatedAt(now);
        assertThat(comment.getCreatedAt()).isEqualTo(now);
    }
}

class AuthResponseTest {

    @Test
    void authResponse_ShouldHaveGettersAndSetters() {
        AuthResponse response = new AuthResponse();
        response.setToken("jwt-token-123");
        response.setUserId(1);
        response.setUsername("testuser");
        response.setDisplayName("Test User");
        response.setRole("user");
        response.setAvatarUrl("avatar.jpg");
        assertThat(response.getToken()).isEqualTo("jwt-token-123");
        assertThat(response.getUserId()).isEqualTo(1);
        assertThat(response.getUsername()).isEqualTo("testuser");
        assertThat(response.getDisplayName()).isEqualTo("Test User");
        assertThat(response.getRole()).isEqualTo("user");
        assertThat(response.getAvatarUrl()).isEqualTo("avatar.jpg");
        assertThat(response.getUserIdAsString()).isEqualTo("1");
    }

    @Test
    void authResponse_ShouldHandleNullUserId() {
        AuthResponse response = new AuthResponse();
        response.setUserId(null);
        assertThat(response.getUserId()).isNull();
        assertThat(response.getUserIdAsString()).isNull();
    }
}
