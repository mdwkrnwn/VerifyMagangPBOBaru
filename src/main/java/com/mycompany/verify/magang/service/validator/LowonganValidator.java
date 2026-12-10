/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.verify.magang.service.validator;

import com.mycompany.verify.magang.model.LowonganMagang;

/**
 *
 * @author Valencza
 */
public class LowonganValidator {

    public void validasi(LowonganMagang lowongan) {

        if (lowongan == null) {
            throw new IllegalArgumentException(
                    "Data lowongan tidak boleh kosong."
            );
        }

        if (lowongan.getJudul() == null
                || lowongan.getJudul().isBlank()) {
            throw new IllegalArgumentException(
                    "Judul lowongan wajib diisi."
            );
        }

        if (lowongan.getMitraId() <= 0) {
            throw new IllegalArgumentException(
                    "Mitra wajib dipilih."
            );
        }

        if (lowongan.getKuota() <= 0) {
            throw new IllegalArgumentException(
                    "Kuota harus lebih dari 0."
            );
        }

        if (lowongan.getTanggalBuka() != null
                && lowongan.getTanggalTutup() != null
                && lowongan.getTanggalTutup()
                        .isBefore(lowongan.getTanggalBuka())) {
            throw new IllegalArgumentException(
                    "Tanggal tutup tidak boleh sebelum tanggal buka."
            );
        }
    }
}
