package com.storyverse.e2e;

import javax.crypto.Cipher;
import javax.crypto.spec.IvParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;

public class PasswordEncryptionHelper {
    
    private static final String ENCRYPTION_KEY = "StoryVerse2025SecurePasswordKey!@";
    private static final String ALGORITHM = "AES/CBC/PKCS5Padding";
    private static final byte[] SALTED_PREFIX = "Salted__".getBytes(StandardCharsets.UTF_8);
    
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
}
