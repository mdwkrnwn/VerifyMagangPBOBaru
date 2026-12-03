package com.mycompany.verify.magang.service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;

public class PasswordUtil {

    private static final SecureRandom ACAK = new SecureRandom();
    private static final int PANJANG_SALT = 16;

    // password in database saved in the form of sha256$salt$hash
    public static String hash(String password) {
        byte[] salt = new byte[PANJANG_SALT];
        ACAK.nextBytes(salt);

        return "sha256$" + keHex(salt) + "$" + keHex(sha256(salt, password));
    }

    public static boolean cocok(String password, String passwordTersimpan) {
        if (password == null || passwordTersimpan == null) {
            return false;
        }

        String[] bagian = passwordTersimpan.split("\\$");
        if (bagian.length != 3 || !"sha256".equals(bagian[0])) {
            return false;
        }

        byte[] salt = dariHex(bagian[1]);
        if (salt == null) {
            return false;
        }

        return keHex(sha256(salt, password)).equals(bagian[2]);
    }

    private static byte[] sha256(byte[] salt, String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update(salt);
            return md.digest(password.getBytes(StandardCharsets.UTF_8));
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 tidak tersedia", ex);
        }
    }

    private static String keHex(byte[] data) {
        StringBuilder teks = new StringBuilder(data.length * 2);
        for (byte b : data) {
            teks.append(String.format("%02x", b));
        }
        return teks.toString();
    }

    private static byte[] dariHex(String hex) {
        if (hex.length() % 2 != 0) {
            return null;
        }

        byte[] hasil = new byte[hex.length() / 2];
        for (int i = 0; i < hasil.length; i++) {
            try {
                hasil[i] = (byte) Integer.parseInt(hex.substring(i * 2, i * 2 + 2), 16);
            } catch (NumberFormatException ex) {
                return null;
            }
        }
        return hasil;
    }
}