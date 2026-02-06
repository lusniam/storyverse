package com.storyverse.service;

import com.storyverse.dto.*;
import com.storyverse.model.User;
import com.storyverse.model.UserSettings;
import com.storyverse.repository.UserRepository;
import com.storyverse.repository.UserSettingsRepository;
import com.storyverse.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserSettingsRepository userSettingsRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private com.storyverse.util.PasswordUtil passwordUtil;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new RuntimeException("Username is already taken");
        }

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("Email is already registered");
        }

        try {
            // Decrypt and validate password
            String decryptedPassword = passwordUtil.decryptAndValidatePassword(request.getPassword());

            User user = new User();
            user.setUsername(request.getUsername());
            user.setEmail(request.getEmail());
            user.setPassword(passwordEncoder.encode(decryptedPassword));
            user.setDisplayName(request.getDisplayName());
            user.setRole(User.Role.user);

            user = userRepository.save(user);

            // Utwórz ustawienia dla nowego użytkownika
            UserSettings settings = new UserSettings();
            settings.setUser(user);
            settings.setTheme(UserSettings.Theme.light);
            settings.setPrivacy(UserSettings.Privacy.public_);
            userSettingsRepository.save(settings);

            // Automatyczne logowanie po rejestracji
            Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), decryptedPassword)
            );

            SecurityContextHolder.getContext().setAuthentication(authentication);
            String token = jwtUtil.generateToken(authentication);

            return new AuthResponse(
                token,
                user.getId(),
                user.getUsername(),
                user.getDisplayName(),
                user.getEmail(),
                user.getRole().name(),
                user.getAvatar()
            );
        } catch (IllegalArgumentException e) {
            throw new RuntimeException(e.getMessage());
        } catch (Exception e) {
            throw new RuntimeException("Błąd podczas rejestracji: " + e.getMessage());
        }
    }

    public AuthResponse login(LoginRequest request) {
        try {
            // Decrypt password
            String decryptedPassword = passwordUtil.decryptPassword(request.getPassword());
            
            // Check if user exists first
            User user = userRepository.findByUsernameOrEmail(request.getUsernameOrEmail(), request.getUsernameOrEmail())
                    .orElseThrow(() -> new RuntimeException("Konto nie istnieje"));
            
            // Check if user is banned
            if (user.getIsBanned() != null && user.getIsBanned()) {
                throw new RuntimeException("Twoje konto zostało zablokowane");
            }
            
            // Try to authenticate
            Authentication authentication;
            try {
                authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getUsernameOrEmail(), decryptedPassword)
                );
            } catch (org.springframework.security.authentication.BadCredentialsException e) {
                throw new RuntimeException("Nieprawidłowe hasło");
            }

            SecurityContextHolder.getContext().setAuthentication(authentication);
            String token = jwtUtil.generateToken(authentication);

            return new AuthResponse(
                token,
                user.getId(),
                user.getUsername(),
                user.getDisplayName(),
                user.getEmail(),
                user.getRole().name(),
                user.getAvatar()
            );
        } catch (org.springframework.security.authentication.BadCredentialsException e) {
            throw new RuntimeException("Nieprawidłowy login lub hasło");
        } catch (Exception e) {
            // Re-throw RuntimeException with specific messages
            if (e instanceof RuntimeException) {
                throw (RuntimeException) e;
            }
            throw new RuntimeException("Błąd logowania: " + e.getMessage());
        }
    }

    public String getCurrentUsername() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated()) {
            return authentication.getName();
        }
        return null;
    }

    public User getCurrentUser() {
        String username = getCurrentUsername();
        if (username == null) {
            throw new RuntimeException("User not authenticated");
        }
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    public AuthResponse getCurrentUserResponse() {
        User user = getCurrentUser();
        return new AuthResponse(
            null, // token nie jest potrzebny dla /me endpoint
            user.getId(),
            user.getUsername(),
            user.getDisplayName(),
            user.getEmail(),
            user.getRole().name(),
            user.getAvatar()
        );
    }

    public boolean isAdmin() {
        try {
            User user = getCurrentUser();
            return user.getRole() == User.Role.admin;
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isAdminOrOwner(Integer userId) {
        try {
            User user = getCurrentUser();
            return user.getRole() == User.Role.admin || user.getId().equals(userId);
        } catch (Exception e) {
            return false;
        }
    }
}
