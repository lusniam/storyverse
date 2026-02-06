package com.storyverse.client.utils;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Arrays;

public class PasswordUtils {
    
    private static final String ENCRYPTION_KEY = System.getProperty("encryption.key", "StoryVerse2025SecurePasswordKey!@");
    private static final String ALGORITHM = "AES/CBC/PKCS5Padding";
    private static final byte[] SALTED_PREFIX = "Salted__".getBytes(StandardCharsets.UTF_8);
    
    /**
     * Encrypts a password using AES encryption (compatible with CryptoJS)
     * @param password The password to encrypt
     * @return Encrypted password as Base64 string (CryptoJS format)
     */
    public static String encryptPassword(String password) {
        try {
            SecureRandom random = new SecureRandom();
            byte[] salt = new byte[8];
            random.nextBytes(salt);
            
            byte[][] keyAndIV = deriveKeyAndIV(ENCRYPTION_KEY.getBytes(StandardCharsets.UTF_8), salt, 32, 16);
            byte[] key = keyAndIV[0];
            byte[] iv = keyAndIV[1];
            
            SecretKeySpec secretKeySpec = new SecretKeySpec(key, "AES");
            IvParameterSpec ivParameterSpec = new IvParameterSpec(iv);
            
            Cipher cipher = Cipher.getInstance(ALGORITHM);
            cipher.init(Cipher.ENCRYPT_MODE, secretKeySpec, ivParameterSpec);
            
            byte[] encrypted = cipher.doFinal(password.getBytes(StandardCharsets.UTF_8));
            
            byte[] result = new byte[SALTED_PREFIX.length + salt.length + encrypted.length];
            System.arraycopy(SALTED_PREFIX, 0, result, 0, SALTED_PREFIX.length);
            System.arraycopy(salt, 0, result, SALTED_PREFIX.length, salt.length);
            System.arraycopy(encrypted, 0, result, SALTED_PREFIX.length + salt.length, encrypted.length);
            
            return Base64.getEncoder().encodeToString(result);
        } catch (Exception e) {
            throw new RuntimeException("Failed to encrypt password", e);
        }
    }
    
    /**
     * Derives key and IV using EVP_BytesToKey algorithm (compatible with CryptoJS)
     */
    private static byte[][] deriveKeyAndIV(byte[] password, byte[] salt, int keyLength, int ivLength) throws Exception {
        MessageDigest md5 = MessageDigest.getInstance("MD5");
        
        int derivedKeyLength = keyLength + ivLength;
        byte[] derivedBytes = new byte[derivedKeyLength];
        int derivedBytesLength = 0;
        byte[] hash = null;
        
        while (derivedBytesLength < derivedKeyLength) {
            if (hash != null) {
                md5.update(hash);
            }
            md5.update(password);
            md5.update(salt);
            hash = md5.digest();
            
            int length = Math.min(hash.length, derivedKeyLength - derivedBytesLength);
            System.arraycopy(hash, 0, derivedBytes, derivedBytesLength, length);
            derivedBytesLength += length;
        }
        
        byte[] key = Arrays.copyOfRange(derivedBytes, 0, keyLength);
        byte[] iv = Arrays.copyOfRange(derivedBytes, keyLength, keyLength + ivLength);
        
        return new byte[][] { key, iv };
    }
    
    /**
     * Validates password strength
     * @param password The password to validate
     * @return PasswordValidation object with validation results
     */
    public static PasswordValidation validatePassword(String password) {
        PasswordValidation validation = new PasswordValidation();
        
        if (password == null || password.isEmpty()) {
            validation.addError("Hasło jest wymagane");
            return validation;
        }
        
        if (password.length() < 12) {
            validation.addError("Hasło musi mieć co najmniej 12 znaków");
        }
        
        if (!password.matches(".*[A-Z].*")) {
            validation.addError("Hasło musi zawierać co najmniej jedną wielką literę");
        }
        
        if (!password.matches(".*[a-z].*")) {
            validation.addError("Hasło musi zawierać co najmniej jedną małą literę");
        }
        
        if (!password.matches(".*[0-9].*")) {
            validation.addError("Hasło musi zawierać co najmniej jedną cyfrę");
        }
        
        if (!password.matches(".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>/?].*")) {
            validation.addError("Hasło musi zawierać co najmniej jeden znak specjalny");
        }
        
        return validation;
    }
    
    /**
     * Calculates password strength
     * @param password The password to evaluate
     * @return PasswordStrength object
     */
    public static PasswordStrength calculateStrength(String password) {
        if (password == null || password.isEmpty()) {
            return new PasswordStrength("Brak", 0, "#94a3b8");
        }
        
        int score = 0;
        
        if (password.length() >= 12) score += 25;
        else if (password.length() >= 8) score += 15;
        else score += 5;
        
        if (password.matches(".*[A-Z].*")) score += 15;
        
        if (password.matches(".*[a-z].*")) score += 15;
        
        if (password.matches(".*[0-9].*")) score += 15;
        
        if (password.matches(".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>/?].*")) score += 20;
        
        int variety = 0;
        if (password.matches(".*[A-Z].*")) variety++;
        if (password.matches(".*[a-z].*")) variety++;
        if (password.matches(".*[0-9].*")) variety++;
        if (password.matches(".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>/?].*")) variety++;
        
        if (variety == 4) score += 10;
        
        String strength;
        String color;
        
        if (score < 40) {
            strength = "Słabe";
            color = "#ef4444";
        } else if (score < 60) {
            strength = "Średnie";
            color = "#f59e0b";
        } else if (score < 80) {
            strength = "Dobre";
            color = "#3b82f6";
        } else {
            strength = "Bardzo silne";
            color = "#10b981";
        }
        
        return new PasswordStrength(strength, score, color);
    }
    
    /**
     * Class to hold password validation results
     */
    public static class PasswordValidation {
        private final java.util.List<String> errors = new java.util.ArrayList<>();
        
        public void addError(String error) {
            errors.add(error);
        }
        
        public boolean isValid() {
            return errors.isEmpty();
        }
        
        public java.util.List<String> getErrors() {
            return errors;
        }
        
        public String getErrorMessage() {
            return String.join("\n", errors);
        }
    }
    
    /**
     * Class to hold password strength information
     */
    public static class PasswordStrength {
        private final String strength;
        private final int percentage;
        private final String color;
        
        public PasswordStrength(String strength, int percentage, String color) {
            this.strength = strength;
            this.percentage = percentage;
            this.color = color;
        }
        
        public String getStrength() {
            return strength;
        }
        
        public int getPercentage() {
            return percentage;
        }
        
        public String getColor() {
            return color;
        }
    }
}
