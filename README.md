# VERIFYMAGANG

### Sistem Informasi Manajemen Kegiatan Magang Mahasiswa

VerifyMagang merupakan aplikasi desktop berbasis Java yang dikembangkan untuk membantu pengelolaan kegiatan magang mahasiswa. Aplikasi ini dirancang untuk mendukung proses administrasi magang, mulai dari pengelolaan data, pendaftaran, penempatan mahasiswa, pencatatan aktivitas harian, hingga penilaian hasil magang.

---

## 1. Project Overview

VerifyMagang dikembangkan sebagai solusi digital untuk membantu proses pengelolaan kegiatan magang agar lebih terstruktur, terorganisasi, dan mudah dipantau.

Aplikasi ini menyediakan antarmuka untuk Admin dan Mahasiswa dengan fitur yang disesuaikan berdasarkan kebutuhan masing-masing pengguna.

### Tujuan Pengembangan

- Mempermudah pengelolaan data mahasiswa, dosen, dan mitra.
- Mendukung proses pendaftaran dan penempatan magang.
- Memfasilitasi pencatatan aktivitas magang melalui logbook.
- Mendukung proses verifikasi aktivitas magang.
- Mempermudah pengelolaan dan pemantauan hasil penilaian magang.

---

## 2. Application Features

### Admin

- Dashboard Admin.
- Manajemen data mahasiswa.
- Manajemen data dosen.
- Manajemen data mitra.
- Manajemen lowongan magang.
- Manajemen periode magang.
- Pengelolaan pendaftaran magang.
- Pengelolaan penempatan mahasiswa.
- Pengelolaan dan verifikasi logbook.
- Pengelolaan penilaian magang.

### Mahasiswa

- Dashboard Mahasiswa.
- Pengelolaan profil mahasiswa.
- Melihat informasi lowongan magang.
- Pengajuan dan pemantauan pendaftaran magang.
- Melihat informasi penempatan magang.
- Pengisian dan pengelolaan logbook harian.
- Melihat status verifikasi logbook.
- Melihat hasil dan riwayat penilaian magang.

---

## 3. Technology Stack

Teknologi dan tools yang digunakan dalam pengembangan aplikasi:

| Teknologi | Kegunaan |
|---|---|
| Java | Bahasa pemrograman utama |
| Java Swing | Pengembangan antarmuka aplikasi desktop |
| Apache Maven | Build automation dan dependency management |
| MySQL | Sistem manajemen basis data |
| JDBC | Penghubung aplikasi dengan database |
| Ikonli Swing | Integrasi ikon pada antarmuka |
| NetBeans IDE | Lingkungan pengembangan aplikasi |

---

## 4. Application Architecture

Proyek menggunakan pendekatan pemisahan tanggung jawab antara antarmuka pengguna, logika bisnis, pengelolaan data, dan akses database.

Arsitektur aplikasi terdiri dari beberapa lapisan:

| Layer | Tanggung Jawab |
|---|---|
| View | Menampilkan antarmuka dan menangani interaksi pengguna |
| Service | Menangani business logic dan validasi |
| DAO | Menangani komunikasi dan operasi database |
| Model | Merepresentasikan entitas dan struktur data |
| Config | Mengatur konfigurasi koneksi database |

### Application Flow

```text
          USER
            |
            v
     VIEW (Java Swing)
            |
            v
       SERVICE
      (Business Logic)
            |
            v
          DAO
     (Data Access)
            |
            v
      MYSQL DATABASE
```

Pemisahan tersebut bertujuan agar kode lebih terorganisasi, mudah dipelihara, dan dapat dikembangkan secara bertahap.

---

## 5. Project Structure

Berikut struktur direktori utama proyek VerifyMagang:

```text
Verify-Magang/
│
├── src/
│   └── main/
│       │
│       ├── java/
│       │   └── com/mycompany/verify/magang/
│       │       │
│       │       ├── VerifyMagang.java
│       │       │
│       │       ├── app/
│       │       │   ├── App.java
│       │       │   ├── SessionManager.java
│       │       │   └── TestDatabaseConnection.java
│       │       │
│       │       ├── config/
│       │       │   └── DatabaseConfig.java
│       │       │
│       │       ├── dao/
│       │       │   ├── DosenDAO.java
│       │       │   ├── LogbookDAO.java
│       │       │   ├── LowonganDAO.java
│       │       │   ├── MahasiswaDAO.java
│       │       │   ├── MitraDAO.java
│       │       │   ├── PendaftaranDAO.java
│       │       │   ├── PenempatanDAO.java
│       │       │   ├── PenilaianDAO.java
│       │       │   ├── PeriodeMagangDAO.java
│       │       │   └── UserDAO.java
│       │       │
│       │       ├── model/
│       │       │   ├── Dosen.java
│       │       │   ├── LogbookHarian.java
│       │       │   ├── LogbookMingguan.java
│       │       │   ├── LowonganMagang.java
│       │       │   ├── Mahasiswa.java
│       │       │   ├── Mitra.java
│       │       │   ├── PendaftaranMagang.java
│       │       │   ├── PenempatanMagang.java
│       │       │   ├── PenilaianMagang.java
│       │       │   ├── PeriodeMagang.java
│       │       │   └── User.java
│       │       │
│       │       ├── service/
│       │       │   ├── AuthService.java
│       │       │   ├── DosenService.java
│       │       │   ├── LogbookService.java
│       │       │   ├── LowonganService.java
│       │       │   ├── MahasiswaService.java
│       │       │   ├── PasswordUtil.java
│       │       │   ├── PendaftaranService.java
│       │       │   ├── PenempatanService.java
│       │       │   ├── PenilaianService.java
│       │       │   └── PeriodeMagangService.java
│       │       │
│       │       └── view/
│       │           │
│       │           ├── admin/
│       │           │   ├── DashboadAdmin.java
│       │           │   ├── DosenPanel.java
│       │           │   ├── FormPenilaian.java
│       │           │   ├── LogbookPanel.java
│       │           │   ├── LowonganPanel.java
│       │           │   ├── MhsPanel.java
│       │           │   ├── MitraPanel.java
│       │           │   ├── PendaftaranPanel.java
│       │           │   ├── PenempatanPanel.java
│       │           │   ├── PenilaianPanel.java
│       │           │   └── PeriodeMagangPanel.java
│       │           │
│       │           ├── common/
│       │           │   ├── LoginFrame.java
│       │           │   ├── MainFrame.java
│       │           │   ├── MainFrame1.java
│       │           │   ├── MainFrameMahasiswa.java
│       │           │   ├── RoundedButtonBorder.java
│       │           │   └── RoundedButtonUI.java
│       │           │
│       │           └── mahasiswa/
│       │               ├── DashboardMahasiswaPanel.java
│       │               ├── FormLogbook.java
│       │               ├── LogbookMahasiswaPanel.java
│       │               ├── LogbookPanel.java
│       │               ├── LowonganMahasiswaPanel.java
│       │               ├── NilaiSayaPanel.java
│       │               ├── PendaftaranSayaPanel.java
│       │               ├── PenempatanSayaPanel.java
│       │               ├── PenilaianPanel.java
│       │               └── ProfilPanel.java
│       │
│       └── resources/
│           ├── db.properties
│           └── db.properties.example
│
├── pom.xml
├── .gitignore
└── README.md
```

### Package Description

| Package | Deskripsi |
|---|---|
| `app` | Entry point aplikasi, pengelolaan sesi, dan pengujian koneksi |
| `config` | Konfigurasi koneksi database |
| `dao` | Pengelolaan akses dan operasi data database |
| `model` | Representasi entitas dan objek data |
| `service` | Logika bisnis dan validasi aplikasi |
| `view/admin` | Antarmuka dan form untuk Admin |
| `view/common` | Komponen antarmuka yang digunakan bersama |
| `view/mahasiswa` | Antarmuka dan form untuk Mahasiswa |
| `resources` | File konfigurasi aplikasi |

**Keterangan:** File `.form` merupakan file desain GUI Builder NetBeans yang berpasangan dengan file `.java` untuk komponen antarmuka terkait.

---

## 6. Database Structure

Aplikasi menggunakan MySQL sebagai sistem manajemen database relasional.

Berikut tabel utama yang digunakan dalam pengelolaan data aplikasi:

| Nama Tabel | Keterangan |
|---|---|
| `users` | Menyimpan informasi akun pengguna |
| `mahasiswa` | Menyimpan data mahasiswa |
| `dosen` | Menyimpan data dosen |
| `mitra` | Menyimpan data mitra magang |
| `lowongan` | Menyimpan informasi lowongan magang |
| `pendaftaran` | Menyimpan data pendaftaran magang |
| `penempatan` | Menyimpan informasi penempatan mahasiswa |
| `logbook` | Menyimpan aktivitas harian mahasiswa |
| `penilaian` | Menyimpan hasil penilaian magang |
| `periode_magang` | Menyimpan informasi periode magang |

---

## 7. Installation & Setup

### Prerequisites

Sebelum menjalankan aplikasi, pastikan perangkat telah memiliki:

- Java Development Kit (JDK) sesuai konfigurasi proyek.
- Apache Maven.
- MySQL Server.
- NetBeans IDE.
- Git.

### Clone Repository

Clone repository menggunakan perintah:

```bash
git clone -b developer https://github.com/mdwkrnwn/VerifyMagangPBOBaru.git
```

Masuk ke direktori proyek:

```bash
cd VerifyMagangPBOBaru
```

### Database Configuration

1. Pastikan MySQL Server sudah berjalan.
2. Siapkan database menggunakan skema database proyek.
3. Salin file `db.properties.example` menjadi `db.properties`.
4. Sesuaikan nilai konfigurasi koneksi database dengan lingkungan lokal.

Lokasi file konfigurasi:

```text
src/main/resources/db.properties
```

**Penting:** File `db.properties` berisi konfigurasi lokal dan kredensial database. Jangan membagikan atau mengunggah kredensial pribadi ke repository publik.

### Build Project

Jalankan perintah berikut pada terminal di direktori utama proyek:

```bash
mvn clean install
```

Perintah tersebut digunakan untuk membersihkan hasil build sebelumnya dan membangun kembali aplikasi beserta dependency yang diperlukan.

### Run Application

Aplikasi dapat dibuka melalui NetBeans IDE dengan membuka project Maven VerifyMagang, kemudian menjalankan entry point aplikasi sesuai konfigurasi proyek.

---

## 8. Development Guidelines

Untuk menjaga konsistensi pengembangan, setiap fitur mengikuti pembagian tanggung jawab berdasarkan arsitektur aplikasi.

1. Komponen antarmuka pengguna ditempatkan pada package `view`.
2. Logika bisnis dan validasi ditempatkan pada package `service`.
3. Operasi database dan query ditempatkan pada package `dao`.
4. Representasi data ditempatkan pada package `model`.
5. Konfigurasi koneksi database ditempatkan pada package `config`.

Hindari menempatkan query database secara langsung pada komponen View agar kode lebih terstruktur dan mudah dipelihara.

---

## 9. Team Members

Proyek VerifyMagang dikembangkan oleh kelompok TI 2A dengan anggota sebagai berikut:

| No. Anggota | Nama | NIM | Kelas |
|---:|---|---|---|
| 18 | M. Samsul Arifin Baihaqi | 254107020176 | TI 2A |
| 4 | Arief Rahman Hakim Candra | 254107020002 | TI 2A |
| 15 | Ghulam El Firdausy | 254107020203 | TI 2A |
| 17 | M. Dwi Kurniawan | 254107020001 | TI 2A |
| 14 | Garcia Fernanda Valencia Archadea | 254107020175 | TI 2A |

---

## 10. Repository & Collaboration

Pengembangan proyek dilakukan secara kolaboratif menggunakan Git dan GitHub.

**GitHub Repository:**

https://github.com/mdwkrnwn/VerifyMagangPBOBaru

**Development Branch:**

`developer`

Setiap anggota kelompok berkontribusi dalam pengembangan fitur sesuai pembagian tugas dan melakukan integrasi perubahan melalui version control Git.

---

## 11. Project Status

VerifyMagang dikembangkan secara bertahap melalui proses implementasi, integrasi, dan pengujian fitur.

Dokumentasi ini disusun sebagai panduan awal untuk memahami struktur proyek, teknologi yang digunakan, serta proses pengembangan aplikasi.

---

<p align="center">
  **VERIFYMAGANG**
  <br>
  Internship Management System
  <br>
  <i>Developed by TI 2A</i>
</p>