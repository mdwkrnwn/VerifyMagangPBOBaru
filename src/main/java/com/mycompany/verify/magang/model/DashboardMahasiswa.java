/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.verify.magang.model;

import java.time.LocalDate;

public record DashboardMahasiswa(
        String nama,
        String nim,
        String jurusan,
        String statusPendaftaran,
        String namaMitra,
        String namaDosen,
        LocalDate tanggalMulai,
        LocalDate tanggalSelesai,
        String statusMagang,
        int totalLogbook,
        int logbookDiverifikasi,
        Double nilaiAkhir) {
}