package com.mycompany.verify.magang.dao;

import com.mycompany.verify.magang.config.DatabaseConfig;
import com.mycompany.verify.magang.model.Mahasiswa;
import com.mycompany.verify.magang.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MahasiswaDAO implements MahasiswaRepository {

    private static final String KOLOM = "m.id, m.user_id, m.nim, m.nama, m.jurusan, m.angkatan, " + "m.no_hp, m.alamat, u.username";

    private static final String SELECT = "SELECT " + KOLOM + " FROM mahasiswa m " + "JOIN users u ON u.id = m.user_id ";

    public List<Mahasiswa> findAll() throws SQLException {
        String sql = SELECT + "ORDER BY m.nama";
        List<Mahasiswa> hasil = new ArrayList<>();

        try (Connection conn = DatabaseConfig.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                hasil.add(map(rs));
            }
        }
        return hasil;
    }

    public List<Mahasiswa> cari(String keyword) throws SQLException {
        String sql = SELECT + "WHERE m.nim LIKE ? OR m.nama LIKE ? OR m.jurusan LIKE ? "
                + "ORDER BY m.nama";
        List<Mahasiswa> hasil = new ArrayList<>();
        String pola = "%" + keyword + "%";

        try (Connection conn = DatabaseConfig.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, pola);
            ps.setString(2, pola);
            ps.setString(3, pola);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(map(rs));
                }
            }
        }
        return hasil;
    }

    public Optional<Mahasiswa> findById(int id) throws SQLException {
        String sql = SELECT + "WHERE m.id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(map(rs));
                }
            }
        }
        return Optional.empty();
    }

    public Optional<Mahasiswa> findByUserId(int userId) throws SQLException {
        String sql = SELECT + "WHERE m.user_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(map(rs));
                }
            }
        }
        return Optional.empty();
    }

    public Optional<Mahasiswa> findByNim(String nim) throws SQLException {
        String sql = SELECT + "WHERE m.nim = ?";

        try (Connection conn = DatabaseConfig.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, nim);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(map(rs));
                }
            }
        }
        return Optional.empty();
    }

    public int tambahDenganAkun(User user, Mahasiswa mahasiswa) throws SQLException {
        String sqlUser = "INSERT INTO users (username, password, role, nama_lengkap, email, aktif) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        String sqlMahasiswa = "INSERT INTO mahasiswa (user_id, nim, nama, jurusan, angkatan, no_hp, alamat) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";

        // akun dan data mahasiswa harus masuk bareng, kalau salah satu gagal dibatalkan
        try (Connection conn = DatabaseConfig.getConnection()) {
            conn.setAutoCommit(false);

            try {
                int userId;

                try (PreparedStatement ps = conn.prepareStatement(sqlUser, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, user.getUsername());
                    ps.setString(2, user.getPassword());
                    ps.setString(3, user.getRole());
                    ps.setString(4, user.getNamaLengkap());
                    ps.setString(5, user.getEmail());
                    ps.setBoolean(6, user.isAktif());
                    ps.executeUpdate();

                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException("Gagal menyimpan user: id tidak dihasilkan.");
                        }
                        userId = keys.getInt(1);
                    }
                }

                int mahasiswaId;
                try (PreparedStatement ps = conn.prepareStatement(sqlMahasiswa, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, userId);
                    ps.setString(2, mahasiswa.getNim());
                    ps.setString(3, mahasiswa.getNama());
                    ps.setString(4, mahasiswa.getJurusan());
                    ps.setInt(5, mahasiswa.getAngkatan());
                    ps.setString(6, mahasiswa.getNoHp());
                    ps.setString(7, mahasiswa.getAlamat());
                    ps.executeUpdate();

                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException("Gagal menyimpan mahasiswa: id tidak dihasilkan.");
                        }
                        mahasiswaId = keys.getInt(1);
                    }
                }

                conn.commit();
                user.setId(userId);
                return mahasiswaId;

            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            }
        }
    }

    public boolean update(Mahasiswa mahasiswa) throws SQLException {
        String sqlMahasiswa = "UPDATE mahasiswa SET nim = ?, nama = ?, jurusan = ?, angkatan = ?, "
                + "no_hp = ?, alamat = ? WHERE id = ?";
        String sqlUser = "UPDATE users SET nama_lengkap = ? WHERE id = ?";

        try (Connection conn = DatabaseConfig.getConnection()) {
            conn.setAutoCommit(false);

            try {
                int baris;
                try (PreparedStatement ps = conn.prepareStatement(sqlMahasiswa)) {
                    ps.setString(1, mahasiswa.getNim());
                    ps.setString(2, mahasiswa.getNama());
                    ps.setString(3, mahasiswa.getJurusan());
                    ps.setInt(4, mahasiswa.getAngkatan());
                    ps.setString(5, mahasiswa.getNoHp());
                    ps.setString(6, mahasiswa.getAlamat());
                    ps.setInt(7, mahasiswa.getId());
                    baris = ps.executeUpdate();
                }

                if (baris == 0) {
                    conn.rollback();
                    return false;
                }

                try (PreparedStatement ps = conn.prepareStatement(sqlUser)) {
                    ps.setString(1, mahasiswa.getNama());
                    ps.setInt(2, mahasiswa.getUserId());
                    ps.executeUpdate();
                }

                conn.commit();
                return true;

            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            }
        }
    }

    public boolean hapus(int mahasiswaId) throws SQLException {
        String sqlCari = "SELECT user_id FROM mahasiswa WHERE id = ?";
        String sqlHapus = "DELETE FROM users WHERE id = ?";

        try (Connection conn = DatabaseConfig.getConnection()) {
            conn.setAutoCommit(false);

            try {
                int userId;
                try (PreparedStatement ps = conn.prepareStatement(sqlCari)) {
                    ps.setInt(1, mahasiswaId);

                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            conn.rollback();
                            return false;
                        }
                        userId = rs.getInt("user_id");
                    }
                }

                int baris;
                try (PreparedStatement ps = conn.prepareStatement(sqlHapus)) {
                    ps.setInt(1, userId);
                    baris = ps.executeUpdate();
                }

                conn.commit();
                return baris > 0;

            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            }
        }
    }

    public int hitungPendaftaran(int mahasiswaId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM pendaftaran WHERE mahasiswa_id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, mahasiswaId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return 0;
    }

    private Mahasiswa map(ResultSet rs) throws SQLException {
        Mahasiswa mahasiswa = new Mahasiswa();
        mahasiswa.setId(rs.getInt("id"));
        mahasiswa.setUserId(rs.getInt("user_id"));
        mahasiswa.setNim(rs.getString("nim"));
        mahasiswa.setNama(rs.getString("nama"));
        mahasiswa.setJurusan(rs.getString("jurusan"));
        mahasiswa.setAngkatan(rs.getInt("angkatan"));
        mahasiswa.setNoHp(rs.getString("no_hp"));
        mahasiswa.setAlamat(rs.getString("alamat"));
        mahasiswa.setUsername(rs.getString("username"));
        return mahasiswa;
    }
}