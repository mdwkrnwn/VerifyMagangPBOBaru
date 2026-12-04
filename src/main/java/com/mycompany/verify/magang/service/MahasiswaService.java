package com.mycompany.verify.magang.service;

import com.mycompany.verify.magang.dao.MahasiswaDAO;
import com.mycompany.verify.magang.dao.UserDAO;
import com.mycompany.verify.magang.model.Mahasiswa;
import com.mycompany.verify.magang.model.User;

import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class MahasiswaService {

    private final UserDAO userDAO;
    private final MahasiswaDAO mahasiswaDAO;

    public MahasiswaService() {
        this(new UserDAO(), new MahasiswaDAO());
    }

    public MahasiswaService(UserDAO userDAO, MahasiswaDAO mahasiswaDAO) {
        this.userDAO = userDAO;
        this.mahasiswaDAO = mahasiswaDAO;
    }

    public List<Mahasiswa> daftarMahasiswa() throws SQLException {
        return mahasiswaDAO.findAll();
    }

    public List<Mahasiswa> cari(String keyword) throws SQLException {
        if (keyword == null || keyword.trim().isEmpty()) {
            return mahasiswaDAO.findAll();
        }
        return mahasiswaDAO.cari(keyword.trim());
    }

    public Optional<Mahasiswa> cariBerdasarkanUserId(int userId) throws SQLException {
        return mahasiswaDAO.findByUserId(userId);
    }

    public Mahasiswa tambah(Mahasiswa mahasiswa, String username, String password) throws SQLException {
        validasi(mahasiswa);

        username = username == null ? "" : username.trim();
        if (username.isEmpty()) {
            throw new IllegalStateException("Username wajib diisi.");
        }
        if (username.length() < 4) {
            throw new IllegalStateException("Username minimal 4 karakter.");
        }
        if (username.contains(" ")) {
            throw new IllegalStateException("Username tidak boleh mengandung spasi.");
        }
        if (password == null || password.length() < 6) {
            throw new IllegalStateException("Password minimal 6 karakter.");
        }
        if (userDAO.isUsernameDipakai(username)) {
            throw new IllegalStateException("Username sudah dipakai akun lain.");
        }
        if (mahasiswaDAO.findByNim(mahasiswa.getNim()).isPresent()) {
            throw new IllegalStateException("NIM sudah terdaftar.");
        }

        User user = new User();
        user.setUsername(username);
        user.setPassword(PasswordUtil.hash(password));
        user.setRole(User.ROLE_MAHASISWA);
        user.setNamaLengkap(mahasiswa.getNama());
        user.setAktif(true);

        try {
            int id = mahasiswaDAO.tambahDenganAkun(user, mahasiswa);
            mahasiswa.setId(id);
            mahasiswa.setUserId(user.getId());
            mahasiswa.setUsername(username);
            return mahasiswa;
        } catch (SQLIntegrityConstraintViolationException ex) {
            throw new IllegalStateException("Username atau NIM sudah dipakai.");
        }
    }

    public void ubah(Mahasiswa mahasiswa) throws SQLException {
        if (mahasiswa.getId() <= 0) {
            throw new IllegalStateException("Pilih data mahasiswa yang mau diubah.");
        }
        validasi(mahasiswa);

        Optional<Mahasiswa> pemilikNim = mahasiswaDAO.findByNim(mahasiswa.getNim());
        if (pemilikNim.isPresent() && pemilikNim.get().getId() != mahasiswa.getId()) {
            throw new IllegalStateException("NIM sudah dipakai mahasiswa lain.");
        }

        try {
            if (!mahasiswaDAO.update(mahasiswa)) {
                throw new IllegalStateException("Data mahasiswa tidak ditemukan.");
            }
        } catch (SQLIntegrityConstraintViolationException ex) {
            throw new IllegalStateException("NIM sudah dipakai mahasiswa lain.");
        }
    }

    public void hapus(int mahasiswaId) throws SQLException {
        if (mahasiswaId <= 0) {
            throw new IllegalStateException("Pilih data mahasiswa yang mau dihapus.");
        }
        if (mahasiswaDAO.hitungPendaftaran(mahasiswaId) > 0) {
            throw new IllegalStateException("Mahasiswa sudah punya pendaftaran magang, "
                    + "hapus pendaftarannya dulu.");
        }
        if (!mahasiswaDAO.hapus(mahasiswaId)) {
            throw new IllegalStateException("Data mahasiswa tidak ditemukan.");
        }
    }

    public void resetPassword(int userId, String passwordBaru) throws SQLException {
        if (userId <= 0) {
            throw new IllegalStateException("Akun mahasiswa tidak ditemukan.");
        }
        if (passwordBaru == null || passwordBaru.length() < 6) {
            throw new IllegalStateException("Password baru minimal 6 karakter.");
        }
        if (!userDAO.updatePassword(userId, PasswordUtil.hash(passwordBaru))) {
            throw new IllegalStateException("Akun mahasiswa tidak ditemukan.");
        }
    }

    private void validasi(Mahasiswa mahasiswa) {
        if (mahasiswa == null) {
            throw new IllegalArgumentException("Data mahasiswa tidak boleh kosong.");
        }

        mahasiswa.setNama(rapikan(mahasiswa.getNama()));
        mahasiswa.setNim(rapikan(mahasiswa.getNim()));
        mahasiswa.setJurusan(rapikan(mahasiswa.getJurusan()));
        mahasiswa.setNoHp(rapikan(mahasiswa.getNoHp()));
        mahasiswa.setAlamat(rapikan(mahasiswa.getAlamat()));

        if (mahasiswa.getNama().isEmpty()) {
            throw new IllegalStateException("Nama wajib diisi.");
        }
        if (!mahasiswa.getNim().matches("\\d{8,20}")) {
            throw new IllegalStateException("NIM harus berupa angka 8 sampai 20 digit.");
        }
        if (mahasiswa.getAngkatan() < 2000 || mahasiswa.getAngkatan() > LocalDate.now().getYear()) {
            throw new IllegalStateException("Angkatan tidak valid.");
        }
        if (!mahasiswa.getNoHp().isEmpty() && !mahasiswa.getNoHp().matches("\\d{10,15}")) {
            throw new IllegalStateException("No. HP harus berupa angka 10 sampai 15 digit.");
        }
    }

    private String rapikan(String teks) {
        return teks == null ? "" : teks.trim();
    }
}