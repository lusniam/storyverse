package com.storyverse.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "UserSettings")
@EqualsAndHashCode(exclude = {"user"})
@ToString(exclude = {"user"})
public class UserSettings {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_user_settings")
    private Integer idUserSettings;
    
    @JsonIgnore
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, unique = true)
    private User user;
    
    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private Theme theme = Theme.light;
    
    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private Privacy privacy = Privacy.public_;
    
    // Privacy Settings
    @Column(name = "show_email")
    private Boolean showEmail = false;
    
    @Column(name = "allow_comments")
    private Boolean allowComments = true;
    
    @Column(name = "allow_ratings")
    private Boolean allowRatings = true;
    
    @Column(name = "show_reading_list")
    private Boolean showReadingList = true;
    
    @Column(name = "allow_followers")
    private Boolean allowFollowers = true;
    
    // Notification Settings
    @Column(name = "notify_comments")
    private Boolean notifyComments = true;
    
    @Column(name = "notify_ratings")
    private Boolean notifyRatings = true;
    
    @Column(name = "notify_followers")
    private Boolean notifyFollowers = true;
    
    @Column(name = "notify_chapter_updates")
    private Boolean notifyChapterUpdates = true;
    
    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
    
    public enum Theme {
        light,
        dark
    }
    
    public enum Privacy {
        public_,
        private_
    }
}
