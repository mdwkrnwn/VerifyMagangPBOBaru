/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.verify.magang.dao;

/**
 *
 * @author User
 */
import com.mycompany.verify.magang.model.PenilaianMagang;
import com.mycompany.verify.magang.repository.PenilaianRepository;
import com.mycompany.verify.magang.model.PenempatanMagang;
import com.mycompany.verify.magang.config.DatabaseConfig;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PenilaianDAO implements PenilaianRepository {
    
    private static final String COLUMNS
            = "id, penempatan_id, dosen_id, nilai_mitra, nilai_dosen, nilai_akhir, catatan, "
            + "tanggal_penilaian";

    private static final String SELECT_DETAIL
            = "SELECT nl.id, nl.penempatan_id, nl.dosen_id, nl.nilai_mitra, nl.nilai_dosen, "
            + "nl.nilai_akhir, nl.catatan, nl.tanggal_penilaian, m.nama AS nama_mahasiswa, "
            + "d.nama AS nama_dosen "
            + "FROM penilaian nl "
            + "JOIN penempatan pen ON pen.id = nl.penempatan_id "
            + "JOIN pendaftaran p ON p.id = pen.pendaftaran_id "
            + "JOIN mahasiswa m ON m.id = p.mahasiswa_id "
            + "JOIN dosen d ON d.id = nl.dosen_id ";

    public int insert(PenilaianMagang penilaian) throws SQLException {
        String sql = "INSERT INTO penilaian (penempatan_id, dosen_id, nilai_mitra, nilai_dosen, "
                + "nilai_akhir, catatan, tanggal_penilaian) VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConfig.getConnection(); PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, penilaian.getPenempatanId());
            ps.setInt(2, penilaian.getDosenId());
            setDecimal(ps, 3, penilaian.getNilaiMitra());
            setDecimal(ps, 4, penilaian.getNilaiDosen());
            setDecimal(ps, 5, penilaian.getNilaiAkhir());
            ps.setString(6, penilaian.getCatatan());
            setDate(ps, 7, penilaian.getTanggalPenilaian());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    penilaian.setId(id);
                    return id;
                }
            }
        }
        throw new SQLException("Gagal menyimpan penilaian: id tidak dihasilkan.");
    }

    public boolean update(PenilaianMagang penilaian) throws SQLException {
        String sql = "UPDATE penilaian SET penempatan_id = ?, dosen_id = ?, nilai_mitra = ?, "
                + "nilai_dosen = ?, nilai_akhir = ?, catatan = ?, tanggal_penilaian = ? WHERE id = ?";

        try (Connection conn = DatabaseConfig.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, penilaian.getPenempatanId());
            ps.setInt(2, penilaian.getDosenId());
            setDecimal(ps, 3, penilaian.getNilaiMitra());
            setDecimal(ps, 4, penilaian.getNilaiDosen());
            setDecimal(ps, 5, penilaian.getNilaiAkhir());
            ps.setString(6, penilaian.getCatatan());
            setDate(ps, 7, penilaian.getTanggalPenilaian());
            ps.setInt(8, penilaian.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM penilaian WHERE id = ?";

        try (Connection conn = DatabaseConfig.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    public Optional<PenilaianMagang> findById(int id) throws SQLException {
        String sql = "SELECT " + COLUMNS + " FROM penilaian WHERE id = ?";

        try (Connection conn = DatabaseConfig.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        }
    }

    public Optional<PenilaianMagang> findByPenempatan(int penempatanId) throws SQLException {
        String sql = "SELECT " + COLUMNS + " FROM penilaian WHERE penempatan_id = ?";

        try (Connection conn = DatabaseConfig.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, penempatanId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        }
    }

    public List<PenilaianMagang> findAllDetail() throws SQLException {
        String sql = SELECT_DETAIL + "ORDER BY nl.tanggal_penilaian DESC";
        List<PenilaianMagang> result = new ArrayList<>();

        try (Connection conn = DatabaseConfig.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                result.add(mapRowDetail(rs));
            }
        }
        return result;
    }

    public List<PenilaianMagang> findByDosen(int dosenId) throws SQLException {
        String sql = SELECT_DETAIL + "WHERE nl.dosen_id = ? ORDER BY nl.tanggal_penilaian DESC";
        List<PenilaianMagang> result = new ArrayList<>();

        try (Connection conn = DatabaseConfig.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, dosenId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(mapRowDetail(rs));
                }
            }
        }
        return result;
    }

    public List<PenilaianMagang> findByMahasiswa(int mahasiswaId) throws SQLException {
        String sql = SELECT_DETAIL + "WHERE p.mahasiswa_id = ? ORDER BY nl.tanggal_penilaian DESC";
        List<PenilaianMagang> result = new ArrayList<>();

        try (Connection conn = DatabaseConfig.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, mahasiswaId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(mapRowDetail(rs));
                }
            }
        }
        return result;
    }

    public boolean existsByPenempatan(int penempatanId) throws SQLException {
        String sql = "SELECT 1 FROM penilaian WHERE penempatan_id = ? LIMIT 1";

        try (Connection conn = DatabaseConfig.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, penempatanId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public BigDecimal rataRataNilaiAkhir() throws SQLException {
        String sql = "SELECT AVG(nilai_akhir) FROM penilaian WHERE nilai_akhir IS NOT NULL";

        try (Connection conn = DatabaseConfig.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return rs.getBigDecimal(1);
            }
        }
        return null;
    }

    private void setDecimal(PreparedStatement ps, int index, BigDecimal value) throws SQLException {
        if (value == null) {
            ps.setNull(index, Types.DECIMAL);
        } else {
            ps.setBigDecimal(index, value);
        }
    }

    private void setDate(PreparedStatement ps, int index, java.time.LocalDate value) throws SQLException {
        if (value == null) {
            ps.setNull(index, Types.DATE);
        } else {
            ps.setDate(index, Date.valueOf(value));
        }
    }

    private PenilaianMagang mapRow(ResultSet rs) throws SQLException {
        PenilaianMagang p = new PenilaianMagang();
        p.setId(rs.getInt("id"));
        p.setPenempatanId(rs.getInt("penempatan_id"));
        p.setDosenId(rs.getInt("dosen_id"));
        p.setNilaiMitra(rs.getBigDecimal("nilai_mitra"));
        p.setNilaiDosen(rs.getBigDecimal("nilai_dosen"));
        p.setNilaiAkhir(rs.getBigDecimal("nilai_akhir"));
        p.setCatatan(rs.getString("catatan"));

        Date tanggal = rs.getDate("tanggal_penilaian");
        if (tanggal != null) {
            p.setTanggalPenilaian(tanggal.toLocalDate());
        }
        return p;
    }

    private PenilaianMagang mapRowDetail(ResultSet rs) throws SQLException {
        PenilaianMagang p = mapRow(rs);
        p.setNamaMahasiswa(rs.getString("nama_mahasiswa"));
        p.setNamaDosen(rs.getString("nama_dosen"));
        return p;
    }

    public List<PenempatanMagang> findPenempatanBelumDinilai() throws SQLException {
        String sql
                = "SELECT pen.id, pen.pendaftaran_id, pen.dosen_id, pen.mitra_id, "
                + "pen.tanggal_mulai, pen.tanggal_selesai, pen.status, "
                + "m.nama AS nama_mahasiswa, "
                + "d.nama AS nama_dosen, "
                + "mt.nama AS nama_mitra "
                + "FROM penempatan pen "
                + "JOIN pendaftaran p ON p.id = pen.pendaftaran_id "
                + "JOIN mahasiswa m ON m.id = p.mahasiswa_id "
                + "JOIN dosen d ON d.id = pen.dosen_id "
                + "JOIN mitra mt ON mt.id = pen.mitra_id "
                + "LEFT JOIN penilaian nl ON nl.penempatan_id = pen.id "
                + "WHERE nl.id IS NULL "
                + "ORDER BY pen.tanggal_mulai DESC";

        List<PenempatanMagang> result = new ArrayList<>();

        try (Connection conn = DatabaseConfig.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                PenempatanMagang p = new PenempatanMagang();

                p.setId(rs.getInt("id"));
                p.setPendaftaranId(rs.getInt("pendaftaran_id"));
                p.setDosenId(rs.getInt("dosen_id"));
                p.setMitraId(rs.getInt("mitra_id"));
                p.setStatus(rs.getString("status"));

                Date mulai = rs.getDate("tanggal_mulai");
                if (mulai != null) {
                    p.setTanggalMulai(mulai.toLocalDate());
                }

                Date selesai = rs.getDate("tanggal_selesai");
                if (selesai != null) {
                    p.setTanggalSelesai(selesai.toLocalDate());
                }

                p.setNamaMahasiswa(rs.getString("nama_mahasiswa"));
                p.setNamaDosen(rs.getString("nama_dosen"));
                p.setNamaMitra(rs.getString("nama_mitra"));

                result.add(p);
            }
        }

        return result;
    }
}
