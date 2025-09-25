package com.enmer.fitmanager.security;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.HexFormat;


public class PasswordUtil {

    public String genereteSalt(int length) {
        byte[] salt = new byte[length];
        new SecureRandom().nextBytes(salt);
        return HexFormat.of().formatHex(salt);
    }

    public String hash(String password, String salt) {
        try {
            MessageDigest diges = MessageDigest.getInstance("SHA-256");
            byte[] hash = diges.digest((password + salt).getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);

        } catch (NoSuchAlgorithmException e){
            e.printStackTrace();
            return null;
        }
    }

    public boolean checkPassword(String password, String salt, String storedHash) {
        String newHash = hash(password, salt);
        return newHash != null && newHash.equals(storedHash);
    }

}
