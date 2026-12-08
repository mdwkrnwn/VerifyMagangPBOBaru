package com.mycompany.verify.magang.dao;

import com.mycompany.verify.magang.config.DatabaseConfig;
import com.mycompany.verify.magang.model.LogbookHarian;
import com.mycompany.verify.magang.repository.LogbookRepository;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Time;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class LogbookDAO implements LogbookRepository {
    private static final String COLUMNS =
            "id, penempatan_id, tanggal, jam_mulai, jam_selesai, kegiatan, kendala, "
            + "status_verifikasi, catatan_dosen";

    private static final String SELECT_DETAIL =
            "SELECT lb.id, lb.penempatan_id, lb.tanggal, lb.jam_mulai, lb.jam_selesai, lb.kegiatan, "
            + "lb.kendala, lb.status_verifikasi, lb.catatan_dosen, m.nama AS nama_mahasiswa "
            + "FROM logbook lb "
            + "JOIN penempatan pen ON pen.id = lb.penempatan_id "
            + "JOIN pendaftaran p ON p.id = pen.pendaftaran_id "
            + "JOIN mahasiswa m ON m.id = p.mahasiswa_id ";

    public int insert(LogbookHarian logbook) throws SQLException {
        String sql = "INSERT INTO logbook (penempatan_id, tanggal, jam_mulai, jam_selesai, kegiatan, "
                + "kendala, status_verifikasi, catatan_dosen) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConfig.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, logbook.getPenempatanId());
            setDate(ps, 2, logbook.getTanggal());
            setTime(ps, 3, logbook.getJamMulai());
            setTime(ps, 4, logbook.getJamSelesai());
            ps.setString(5, logbook.getKegiatan());
            ps.setString(6, logbook.getKendala());
            ps.setString(7, logbook.getStatusVerifikasi());
            ps.setString(8, logbook.getCatatanDosen());
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    logbook.setId(id);
                    return id;
                }
            }
        }
        throw new SQLException("Gagal menyimpan logbook: id tidak dihasilkan.");
    }

    public boolean update(LogbookHarian logbook) throws SQLException {
        String sql = "UPDATE logbook SET penempatan_id = ?, tanggal = ?, jam_mulai = ?, "
                + "jam_selesai = ?, kegiatan = ?, kendala = ?, status_verifikasi = ?, "
                + "catatan_dosen = ? WHERE id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, logbook.getPenempatanId());
            setDate(ps, 2, logbook.getTanggal());
            setTime(ps, 3, logbook.getJamMulai());
            setTime(ps, 4, logbook.getJamSelesai());
            ps.setString(5, logbook.getKegiatan());
            ps.setString(6, logbook.getKendala());
            ps.setString(7, logbook.getStatusVerifikasi());
            ps.setString(8, logbook.getCatatanDosen());
            ps.setInt(9, logbook.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM logbook WHERE id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    public Optional<LogbookHarian> findById(int id) throws SQLException {
        String sql = "SELECT " + COLUMNS + " FROM logbook WHERE id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
            }
        }
    }

    public List<LogbookHarian> findByPenempatan(int penempatanId) throws SQLException {
        String sql = "SELECT " + COLUMNS + " FROM logbook WHERE penempatan_id = ? "
                + "ORDER BY tanggal DESC, id DESC";
        List<LogbookHarian> result = new ArrayList<>();

        try (Connection conn = DatabaseConfig.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, penempatanId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(mapRow(rs));
                }
            }
        }
        return result;
    }


    public List<LogbookHarian> findByMahasiswa(int mahasiswaId) throws SQLException {
        String sql = SELECT_DETAIL + "WHERE p.mahasiswa_id = ? ORDER BY lb.tanggal DESC, lb.id DESC";
        List<LogbookHarian> result = new ArrayList<>();

        try (Connection conn = DatabaseConfig.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, mahasiswaId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(mapRowDetail(rs));
                }
            }
        }
        return result;
    }

    public List<LogbookHarian> findByDosen(int dosenId) throws SQLException {
        String sql = SELECT_DETAIL + "WHERE pen.dosen_id = ? ORDER BY lb.tanggal DESC";
        List<LogbookHarian> result = new ArrayList<>();

        try (Connection conn = DatabaseConfig.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, dosenId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(mapRowDetail(rs));
                }
            }
        }
        return result;
    }

    public List<LogbookHarian> findAllDetail() throws SQLException {
        String sql = SELECT_DETAIL + "ORDER BY lb.tanggal DESC, lb.id DESC";
        List<LogbookHarian> result = new ArrayList<>();

        try (Connection conn = DatabaseConfig.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                result.add(mapRowDetail(rs));
            }
        }
        return result;
    }

   
    public List<LogbookHarian> findByStatus(String status) throws SQLException {
        String sql = SELECT_DETAIL + "WHERE lb.status_verifikasi = ? ORDER BY lb.tanggal DESC";
        List<LogbookHarian> result = new ArrayList<>();

        try (Connection conn = DatabaseConfig.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, status);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(mapRowDetail(rs));
                }
            }
        }
        return result;
    }

 
    public boolean verifikasi(int id, String status, String catatanDosen) throws SQLException {
        String sql = "UPDATE logbook SET status_verifikasi = ?, catatan_dosen = ? WHERE id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, status);
            ps.setString(2, catatanDosen);
            ps.setInt(3, id);
            return ps.executeUpdate() > 0;
        }
    }

   
    public boolean existsByTanggal(int penempatanId, java.time.LocalDate tanggal) throws SQLException {
        String sql = "SELECT 1 FROM logbook WHERE penempatan_id = ? AND tanggal = ? LIMIT 1";

        try (Connection conn = DatabaseConfig.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, penempatanId);
            ps.setDate(2, Date.valueOf(tanggal));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

   
    public int countDiverifikasi(int penempatanId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM logbook WHERE penempatan_id = ? AND status_verifikasi = ?";

        try (Connection conn = DatabaseConfig.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, penempatanId);
            ps.setString(2, LogbookHarian.STATUS_DIVERIFIKASI);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    private void setDate(PreparedStatement ps, int index, java.time.LocalDate value) throws SQLException {
        if (value == null) {
            ps.setNull(index, Types.DATE);
        } else {
            ps.setDate(index, Date.valueOf(value));
        }
    }

    private void setTime(PreparedStatement ps, int index, java.time.LocalTime value) throws SQLException {
        if (value == null) {
            ps.setNull(index, Types.TIME);
        } else {
            ps.setTime(index, Time.valueOf(value));
        }
    }

    private LogbookHarian mapRow(ResultSet rs) throws SQLException {
        LogbookHarian l = new LogbookHarian();
        l.setId(rs.getInt("id"));
        l.setPenempatanId(rs.getInt("penempatan_id"));

        Date tanggal = rs.getDate("tanggal");
        if (tanggal != null) {
            l.setTanggal(tanggal.toLocalDate());
        }
        Time mulai = rs.getTime("jam_mulai");
        if (mulai != null) {
            l.setJamMulai(mulai.toLocalTime());
        }
        Time selesai = rs.getTime("jam_selesai");
        if (selesai != null) {
            l.setJamSelesai(selesai.toLocalTime());
        }

        l.setKegiatan(rs.getString("kegiatan"));
        l.setKendala(rs.getString("kendala"));
        l.setStatusVerifikasi(rs.getString("status_verifikasi"));
        l.setCatatanDosen(rs.getString("catatan_dosen"));
        return l;
    }

    private LogbookHarian mapRowDetail(ResultSet rs) throws SQLException {
        LogbookHarian l = mapRow(rs);
        l.setNamaMahasiswa(rs.getString("nama_mahasiswa"));
        return l;
    }
}
