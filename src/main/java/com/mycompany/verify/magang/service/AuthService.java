package com.mycompany.verify.magang.service;

import com.mycompany.verify.magang.dao.MahasiswaDAO;
import com.mycompany.verify.magang.dao.MahasiswaLookup;
import com.mycompany.verify.magang.dao.UserDAO;
import com.mycompany.verify.magang.dao.UserLookup;
import com.mycompany.verify.magang.model.Mahasiswa;
import com.mycompany.verify.magang.model.User;

import java.sql.SQLException;
import java.util.Optional;

public class AuthService {

    private final UserLookup userRepo;
    private final MahasiswaLookup mahasiswaRepo;
    private final PasswordHasher hasher;

    public AuthService() {
        this(new UserDAO(), new MahasiswaDAO(), new Sha256PasswordHasher());
    }

    public AuthService(UserLookup userRepo, MahasiswaLookup mahasiswaRepo,
            PasswordHasher hasher) {
        this.userRepo = userRepo;
        this.mahasiswaRepo = mahasiswaRepo;
        this.hasher = hasher;
    }

    public LoginResult login(String username, String password) throws SQLException {
        String nama = username == null ? "" : username.trim();

        if (nama.isEmpty() || password == null || password.isEmpty()) {
            return LoginResult.gagal("Username dan password wajib diisi.");
        }

        Optional<User> dicari = userRepo.findByUsername(nama);
        if (dicari.isEmpty()) {
            return LoginResult.gagal("Username atau password salah.");
        }

        User user = dicari.get();
        if (!hasher.cocok(password, user.getPassword())) {
            return LoginResult.gagal("Username atau password salah.");
        }
        if (!user.isAktif()) {
            return LoginResult.gagal("Akun ini sudah dinonaktifkan. Hubungi admin.");
        }

        int mahasiswaId = 0;
        if (!user.isAdmin()) {
            Optional<Mahasiswa> mahasiswa = mahasiswaRepo.findByUserId(user.getId());
            if (mahasiswa.isEmpty()) {
                return LoginResult.gagal("Akun belum terhubung ke data mahasiswa. Hubungi admin.");
            }
            mahasiswaId = mahasiswa.get().getId();
        }

        return LoginResult.berhasil(user, mahasiswaId);
    }

    public static class LoginResult {

        private final boolean berhasil;
        private final String pesan;
        private final User user;
        private final int mahasiswaId;

        private LoginResult(boolean berhasil, String pesan, User user, int mahasiswaId) {
            this.berhasil = berhasil;
            this.pesan = pesan;
            this.user = user;
            this.mahasiswaId = mahasiswaId;
        }

        static LoginResult berhasil(User user, int mahasiswaId) {
            return new LoginResult(true, "Login berhasil.", user, mahasiswaId);
        }

        static LoginResult gagal(String pesan) {
            return new LoginResult(false, pesan, null, 0);
        }

        public boolean isBerhasil() {
            return berhasil;
        }

        public String getPesan() {
            return pesan;
        }

        public User getUser() {
            return user;
        }

        public int getMahasiswaId() {
            return mahasiswaId;
        }

        public boolean isAdmin() {
            return user != null && user.isAdmin();
        }
    }
}
