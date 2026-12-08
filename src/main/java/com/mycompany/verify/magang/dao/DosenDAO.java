package com.mycompany.verify.magang.dao;

import com.mycompany.verify.magang.repository.DosenRepository;
import com.mycompany.verify.magang.config.DatabaseConfig;
import com.mycompany.verify.magang.model.Dosen;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class DosenDAO implements DosenRepository  {

    private static final String COLUMNS =
            "id, nip, nama, bidang_keahlian, no_hp, email";

    /**
     * Menyimpan data dosen baru.
     *
     * @param dosen data yang akan disimpan
     * @return id dosen yang baru dibuat
     */
    public int insert(Dosen dosen) throws SQLException {
        String sql = "INSERT INTO dosen " + "(nip, nama, bidang_keahlian, no_hp, email) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConfig.getConnection();
                PreparedStatement ps = conn.prepareStatement(
                        sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, dosen.getNip());
            ps.setString(2, dosen.getNama());
            ps.setString(3, dosen.getBidangKeahlian());
            ps.setString(4, dosen.getNoHp());
            ps.setString(5, dosen.getEmail());

            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    dosen.setId(id);
                    return id;
                }
            }
        }

        throw new SQLException("Gagal menyimpan dosen: id tidak dihasilkan."    );
    }

    /**
     * Memperbarui data dosen.
     */
    public boolean update(Dosen dosen) throws SQLException {
        String sql = "UPDATE dosen SET "
                + "nip = ?, nama = ?, bidang_keahlian = ?, "
                + "no_hp = ?, email = ? "
                + "WHERE id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, dosen.getNip());
            ps.setString(2, dosen.getNama());
            ps.setString(3, dosen.getBidangKeahlian());
            ps.setString(4, dosen.getNoHp());
            ps.setString(5, dosen.getEmail());
            ps.setInt(6, dosen.getId());

            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Menghapus dosen berdasarkan id.
     */
    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM dosen WHERE id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    /**
     * Mencari dosen berdasarkan id.
     */
    public Optional<Dosen> findById(int id) throws SQLException {
        String sql = "SELECT " + COLUMNS
                + " FROM dosen WHERE id = ?";

        try (Connection conn = DatabaseConfig.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next()
                        ? Optional.of(mapRow(rs))
                        : Optional.empty();
            }
        }
    }

    /**
     * Mengambil seluruh dosen.
     */
    public List<Dosen> findAll() throws SQLException {
        String sql = "SELECT " + COLUMNS
                + " FROM dosen ORDER BY nama";

        List<Dosen> result = new ArrayList<>();

        try (Connection conn = DatabaseConfig.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                result.add(mapRow(rs));
            }
        }

        return result;
    }

    /**
     * Mencari dosen berdasarkan nama atau NIP.
     */
    public List<Dosen> search(String keyword) throws SQLException {
        String sql = "SELECT " + COLUMNS
                + " FROM dosen "
                + "WHERE nama LIKE ? OR nip LIKE ? "
                + "ORDER BY nama";

        List<Dosen> result = new ArrayList<>();
        String pattern = "%" + keyword + "%";

        try (Connection conn = DatabaseConfig.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, pattern);
            ps.setString(2, pattern);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    result.add(mapRow(rs));
                }
            }
        }

        return result;
    }

    /**
     * Mengubah hasil ResultSet menjadi objek Dosen.
     */
    private Dosen mapRow(ResultSet rs) throws SQLException {
        Dosen dosen = new Dosen();

        dosen.setId(rs.getInt("id"));
        dosen.setNip(rs.getString("nip"));
        dosen.setNama(rs.getString("nama"));
        dosen.setBidangKeahlian(
                rs.getString("bidang_keahlian")
        );
        dosen.setNoHp(rs.getString("no_hp"));
        dosen.setEmail(rs.getString("email"));

        return dosen;
    }
}