package com.mycompany.verify.magang.app;

import com.mycompany.verify.magang.model.User;

public class SessionManager {

    private static User userLogin;
    private static int mahasiswaId;

    private SessionManager() {
    }

    public static void login(User user, int idMahasiswa) {
        if (user == null) {
            throw new IllegalArgumentException("User yang mau login tidak boleh kosong.");
        }
        userLogin = user;
        mahasiswaId = user.isAdmin() ? 0 : idMahasiswa;
    }

    public static void logout() {
        userLogin = null;
        mahasiswaId = 0;
    }

    public static boolean sudahLogin() {
        return userLogin != null;
    }

    public static User getUser() {
        return userLogin;
    }

    public static int getMahasiswaId() {
        return mahasiswaId;
    }

    public static boolean isAdmin() {
        return userLogin != null && userLogin.isAdmin();
    }

    public static String getNamaLengkap() {
        return userLogin == null ? "" : userLogin.getNamaLengkap();
    }
}