package com.storyverse.repository;

import com.storyverse.model.Follow;
import com.storyverse.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FollowRepository extends JpaRepository<Follow, Follow.FollowId> {
    
    List<Follow> findByFollower(User follower);
    
    List<Follow> findByFollowing(User following);
    
    Optional<Follow> findByFollowerAndFollowing(User follower, User following);
    
    boolean existsByFollowerAndFollowing(User follower, User following);
    
    long countByFollower(User follower);
    
    long countByFollowing(User following);
}
