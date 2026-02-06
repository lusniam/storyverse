package com.storyverse.util;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Arrays;
import java.util.Base64;
import java.util.regex.Pattern;

/**
 * Utility class for password validation and encryption/decryption
 */
@Component
public class PasswordUtil {

    private String encryptionKey;

    @Value("${password.encryption.key}")
    public void setEncryptionKey(String key) {
        this.encryptionKey = key;
        System.out.println("Encryption key loaded: " + (key != null ? "Yes" : "No") + " Length: " + (key != null ? key.length() : 0));
    }
    
    private static final Pattern UPPERCASE_PATTERN = Pattern.compile("[A-Z]");
    private static final Pattern LOWERCASE_PATTERN = Pattern.compile("[a-z]");
    private static final Pattern DIGIT_PATTERN = Pattern.compile("[0-9]");
    private static final Pattern SPECIAL_CHAR_PATTERN = Pattern.compile("[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>\\/?]");
    
    /**
     * Validates password against strong requirements
     * @param password The password to validate
     * @return true if password meets all requirements
     * @throws IllegalArgumentException if password doesn't meet requirements
     */
    public boolean validatePassword(String password) {
        if (password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Hasło jest wymagane");
        }
        
        if (password.length() < 12) {
            throw new IllegalArgumentException("Hasło musi mieć co najmniej 12 znaków");
        }
        
        if (!UPPERCASE_PATTERN.matcher(password).find()) {
            throw new IllegalArgumentException("Hasło musi zawierać co najmniej jedną wielką literę");
        }
        
        if (!LOWERCASE_PATTERN.matcher(password).find()) {
            throw new IllegalArgumentException("Hasło musi zawierać co najmniej jedną małą literę");
        }
        
        if (!DIGIT_PATTERN.matcher(password).find()) {
            throw new IllegalArgumentException("Hasło musi zawierać co najmniej jedną cyfrę");
        }
        
        if (!SPECIAL_CHAR_PATTERN.matcher(password).find()) {
            throw new IllegalArgumentException("Hasło musi zawierać co najmniej jeden znak specjalny");
        }
        
        return true;
    }
    
    /**
     * Decrypts password received from frontend (CryptoJS AES encrypted)
     * @param encryptedPassword The encrypted password string
     * @return Decrypted password
     * @throws Exception if decryption fails
     */
    public String decryptPassword(String encryptedPassword) throws Exception {
        try {
            byte[] encryptedData = Base64.getDecoder().decode(encryptedPassword);
            
            if (encryptedData.length < 16 || 
                encryptedData[0] != 'S' || encryptedData[1] != 'a' || 
                encryptedData[2] != 'l' || encryptedData[3] != 't' ||
                encryptedData[4] != 'e' || encryptedData[5] != 'd' ||
                encryptedData[6] != '_' || encryptedData[7] != '_') {
                throw new Exception("Invalid encrypted data format");
            }
            
            byte[] salt = Arrays.copyOfRange(encryptedData, 8, 16);
            
            byte[] cipherText = Arrays.copyOfRange(encryptedData, 16, encryptedData.length);
            
            byte[][] keyAndIV = deriveKeyAndIV(encryptionKey.getBytes(StandardCharsets.UTF_8), salt, 32, 16);
            byte[] key = keyAndIV[0];
            byte[] iv = keyAndIV[1];
            
            SecretKeySpec secretKeySpec = new SecretKeySpec(key, "AES");
            IvParameterSpec ivParameterSpec = new IvParameterSpec(iv);
            
            Cipher cipher = Cipher.getInstance("AES/CBC/PKCS5Padding");
            cipher.init(Cipher.DECRYPT_MODE, secretKeySpec, ivParameterSpec);
            
            byte[] decrypted = cipher.doFinal(cipherText);
            return new String(decrypted, StandardCharsets.UTF_8);
            
        } catch (Exception e) {
            throw new Exception("Nie udało się odszyfrować hasła: " + e.getMessage());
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
     * Decrypts and validates password
     * @param encryptedPassword The encrypted password from frontend
     * @return Decrypted password if valid
     * @throws Exception if decryption or validation fails
     */
    public String decryptAndValidatePassword(String encryptedPassword) throws Exception {
        String decryptedPassword = decryptPassword(encryptedPassword);
        validatePassword(decryptedPassword);
        return decryptedPassword;
    }
}
