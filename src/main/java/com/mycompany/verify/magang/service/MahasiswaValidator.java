/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.verify.magang.service;

import com.mycompany.verify.magang.model.Mahasiswa;
import java.time.LocalDate;

public class MahasiswaValidator {

    public void validasi(Mahasiswa m) {
        if (m == null) {
            throw new IllegalArgumentException("Data mahasiswa tidak boleh kosong.");
        }
        m.setNama(rapikan(m.getNama()));
        m.setNim(rapikan(m.getNim()));
        m.setJurusan(rapikan(m.getJurusan()));
        m.setNoHp(rapikan(m.getNoHp()));
        m.setAlamat(rapikan(m.getAlamat()));

        wajib(!m.getNama().isEmpty(), "Nama wajib diisi.");
        wajib(m.getNim().matches("\\d{8,20}"), "NIM harus berupa angka 8 sampai 20 digit.");
        wajib(m.getAngkatan() >= 2000 && m.getAngkatan() <= LocalDate.now().getYear(),
                "Angkatan tidak valid.");
        wajib(m.getNoHp().isEmpty() || m.getNoHp().matches("\\d{10,15}"),
                "No. HP harus berupa angka 10 sampai 15 digit.");
    }

    /** username harus sudah di-trim. */
    public void validasiAkun(String username, String password) {
        wajib(!username.isEmpty(), "Username wajib diisi.");
        wajib(username.length() >= 4, "Username minimal 4 karakter.");
        wajib(!username.contains(" "), "Username tidak boleh mengandung spasi.");
        wajib(password != null && password.length() >= 6, "Password minimal 6 karakter.");
    }

    private void wajib(boolean syarat, String pesan) {
        if (!syarat) {
            throw new IllegalStateException(pesan);
        }
    }

    private String rapikan(String teks) {
        return teks == null ? "" : teks.trim();
    }
}

