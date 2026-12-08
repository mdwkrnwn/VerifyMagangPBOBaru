/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.verify.magang.dao;

import com.mycompany.verify.magang.config.DatabaseConfig;
import com.mycompany.verify.magang.model.DashboardMahasiswa;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class DashboardMahasiswaDAO implements DashboardRepository{

    /**
     * Satu query untuk seluruh isi dashboard. Mahasiswa yang belum mendaftar
     * atau belum ditempatkan tetap menghasilkan satu baris (nama dan NIM
     * terisi, sisanya null). Kalau ada beberapa pendaftaran, yang sudah punya
     * penempatan diutamakan, lalu yang terbaru.
     */
    public Optional<DashboardMahasiswa> findByMahasiswaId(int mahasiswaId) throws SQLException {
        String sql = """
            SELECT m.nama, m.nim, m.jurusan,
                   pd.status AS status_pendaftaran,
                   COALESCE(mp.nama, ml.nama) AS nama_mitra,
                   d.nama AS nama_dosen,
                   pn.tanggal_mulai, pn.tanggal_selesai,
                   pn.status AS status_magang,
                   (SELECT COUNT(*) FROM logbook l
                     WHERE l.penempatan_id = pn.id) AS total_logbook,
                   (SELECT COUNT(*) FROM logbook l
                     WHERE l.penempatan_id = pn.id
                       AND l.status_verifikasi = 'DIVERIFIKASI') AS logbook_ok,
                   (SELECT n.nilai_akhir FROM penilaian n
                     WHERE n.penempatan_id = pn.id) AS nilai_akhir
            FROM mahasiswa m
            LEFT JOIN pendaftaran pd ON pd.mahasiswa_id = m.id
            LEFT JOIN lowongan lw    ON lw.id = pd.lowongan_id
            LEFT JOIN mitra ml       ON ml.id = lw.mitra_id
            LEFT JOIN penempatan pn  ON pn.pendaftaran_id = pd.id
            LEFT JOIN mitra mp       ON mp.id = pn.mitra_id
            LEFT JOIN dosen d        ON d.id = pn.dosen_id
            WHERE m.id = ?
            ORDER BY (pn.id IS NOT NULL) DESC, pd.tanggal_daftar DESC, pd.id DESC
            LIMIT 1
            """;

        try (Connection conn = DatabaseConfig.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, mahasiswaId);

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }

                Date mulai = rs.getDate("tanggal_mulai");
                Date selesai = rs.getDate("tanggal_selesai");

                double nilai = rs.getDouble("nilai_akhir");
                Double nilaiAkhir = rs.wasNull() ? null : nilai;

                return Optional.of(new DashboardMahasiswa(
                        rs.getString("nama"),
                        rs.getString("nim"),
                        rs.getString("jurusan"),
                        rs.getString("status_pendaftaran"),
                        rs.getString("nama_mitra"),
                        rs.getString("nama_dosen"),
                        mulai == null ? null : mulai.toLocalDate(),
                        selesai == null ? null : selesai.toLocalDate(),
                        rs.getString("status_magang"),
                        rs.getInt("total_logbook"),
                        rs.getInt("logbook_ok"),
                        nilaiAkhir));
            }
        }
    }
}
