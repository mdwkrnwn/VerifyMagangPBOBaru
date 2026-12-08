/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.verify.magang.view.common;

import com.mycompany.verify.magang.model.User;

public class SesiLogin {

    private static User user;
    private static int mahasiswaId;

    public static void mulai(User u, int idMahasiswa) {
        user = u;
        mahasiswaId = idMahasiswa;
    }

    public static User getUser() {
        return user;
    }

    public static int getMahasiswaId() {
        return mahasiswaId;
    }

    public static void hapus() {
        user = null;
        mahasiswaId = 0;
    }
}
