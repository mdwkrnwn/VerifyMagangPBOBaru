package com.mycompany.verify.magang.service;

import com.mycompany.verify.magang.dao.*;
import com.mycompany.verify.magang.model.Mahasiswa;
import com.mycompany.verify.magang.model.User;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.List;
import java.util.Optional;

public class MahasiswaService {

    private final AkunRepository akunRepo;
    private final MahasiswaRepository mahasiswaRepo;
    private final PasswordHasher hasher;
    private final MahasiswaValidator validator;

    public MahasiswaService() {
        this(new UserDAO(), new MahasiswaDAO(), new Sha256PasswordHasher(), new MahasiswaValidator());
    }

    public MahasiswaService(AkunRepository akunRepo, MahasiswaRepository mahasiswaRepo,
            PasswordHasher hasher, MahasiswaValidator validator) {
        this.akunRepo = akunRepo;
        this.mahasiswaRepo = mahasiswaRepo;
        this.hasher = hasher;
        this.validator = validator;
    }

    public List<Mahasiswa> daftarMahasiswa() throws SQLException {
        return mahasiswaRepo.findAll();
    }

    public List<Mahasiswa> cari(String keyword) throws SQLException {
        if (keyword == null || keyword.trim().isEmpty()) {
            return mahasiswaRepo.findAll();
        }
        return mahasiswaRepo.cari(keyword.trim());
    }

    public Optional<Mahasiswa> cariBerdasarkanUserId(int userId) throws SQLException {
        return mahasiswaRepo.findByUserId(userId);
    }

    public Mahasiswa tambah(Mahasiswa mahasiswa, String username, String password) throws SQLException {
        validator.validasi(mahasiswa);
        username = username == null ? "" : username.trim();
        validator.validasiAkun(username, password);

        if (akunRepo.isUsernameDipakai(username)) {
            throw new IllegalStateException("Username sudah dipakai akun lain.");
        }
        if (mahasiswaRepo.findByNim(mahasiswa.getNim()).isPresent()) {
            throw new IllegalStateException("NIM sudah terdaftar.");
        }

        User user = new User();
        user.setUsername(username);
        user.setPassword(hasher.hash(password));
        user.setRole(User.ROLE_MAHASISWA);
        user.setNamaLengkap(mahasiswa.getNama());
        user.setAktif(true);

        try {
            int id = mahasiswaRepo.tambahDenganAkun(user, mahasiswa);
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
        validator.validasi(mahasiswa);

        Optional<Mahasiswa> pemilik = mahasiswaRepo.findByNim(mahasiswa.getNim());
        if (pemilik.isPresent() && pemilik.get().getId() != mahasiswa.getId()) {
            throw new IllegalStateException("NIM sudah dipakai mahasiswa lain.");
        }
        try {
            if (!mahasiswaRepo.update(mahasiswa)) {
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
        if (mahasiswaRepo.hitungPendaftaran(mahasiswaId) > 0) {
            throw new IllegalStateException("Mahasiswa sudah punya pendaftaran magang, hapus pendaftarannya dulu.");
        }
        if (!mahasiswaRepo.hapus(mahasiswaId)) {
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
        if (!akunRepo.updatePassword(userId, hasher.hash(passwordBaru))) {
            throw new IllegalStateException("Akun mahasiswa tidak ditemukan.");
        }
    }
}
