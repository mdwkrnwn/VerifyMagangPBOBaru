package com.mycompany.verify.magang.service;

import com.mycompany.verify.magang.dao.LogbookDAO;
import com.mycompany.verify.magang.dao.PenempatanDAO;
import com.mycompany.verify.magang.model.LogbookHarian;
import com.mycompany.verify.magang.model.PenempatanMagang;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class LogbookService {

    private final LogbookDAO logbookDAO;
    private final PenempatanDAO penempatanDAO;

    public LogbookService() {
        this(new LogbookDAO(), new PenempatanDAO());
    }

    public LogbookService(LogbookDAO logbookDAO, PenempatanDAO penempatanDAO) {
        this.logbookDAO = logbookDAO;
        this.penempatanDAO = penempatanDAO;
    }

    public int isiLogbook(LogbookHarian logbook) throws SQLException {
        Optional<PenempatanMagang> penempatan = penempatanDAO.findById(logbook.getPenempatanId());
        if (penempatan.isEmpty()) {
            throw new IllegalStateException("Penempatan tidak ditemukan.");
        }
        if (!penempatan.get().isAktif()) {
            throw new IllegalStateException("Penempatan sudah tidak aktif, logbook tidak dapat diisi.");
        }
        if (logbook.getTanggal() == null) {
            throw new IllegalStateException("Tanggal logbook wajib diisi.");
        }
        if (logbook.getTanggal().isAfter(LocalDate.now())) {
            throw new IllegalStateException("Tanggal logbook tidak boleh di masa depan.");
        }
        if (logbook.getKegiatan() == null || logbook.getKegiatan().isBlank()) {
            throw new IllegalStateException("Uraian kegiatan wajib diisi.");
        }
        if (logbookDAO.existsByTanggal(logbook.getPenempatanId(), logbook.getTanggal())) {
            throw new IllegalStateException("Logbook untuk tanggal tersebut sudah ada.");
        }
        if (logbook.getJamMulai() != null && logbook.getJamSelesai() != null
                && logbook.getJamSelesai().isBefore(logbook.getJamMulai())) {
            throw new IllegalStateException("Jam selesai tidak boleh sebelum jam mulai.");
        }

        logbook.setStatusVerifikasi(LogbookHarian.STATUS_MENUNGGU);
        return logbookDAO.insert(logbook);
    }

    public Optional<LogbookHarian> cariById(int logbookId) throws SQLException {
        return logbookDAO.findById(logbookId);
    }

    public boolean ubahLogbook(LogbookHarian logbook) throws SQLException {
        Optional<LogbookHarian> existing = logbookDAO.findById(logbook.getId());
        if (existing.isEmpty()) {
            throw new IllegalStateException("Logbook tidak ditemukan.");
        }
        if (existing.get().isDiverifikasi()) {
            throw new IllegalStateException("Logbook yang sudah diverifikasi tidak dapat diubah.");
        }
        if (logbook.getKegiatan() == null || logbook.getKegiatan().isBlank()) {
            throw new IllegalStateException("Uraian kegiatan wajib diisi.");
        }
        logbook.setStatusVerifikasi(LogbookHarian.STATUS_MENUNGGU);
        return logbookDAO.update(logbook);
    }

    public boolean hapusLogbook(int logbookId) throws SQLException {
        Optional<LogbookHarian> existing = logbookDAO.findById(logbookId);
        if (existing.isEmpty()) {
            throw new IllegalStateException("Logbook tidak ditemukan.");
        }
        if (existing.get().isDiverifikasi()) {
            throw new IllegalStateException("Logbook yang sudah diverifikasi tidak dapat dihapus.");
        }
        return logbookDAO.delete(logbookId);
    }

    public boolean verifikasi(int logbookId, String catatanDosen) throws SQLException {
        return logbookDAO.verifikasi(logbookId, LogbookHarian.STATUS_DIVERIFIKASI, catatanDosen);
    }

    public boolean mintaRevisi(int logbookId, String catatanDosen) throws SQLException {
        if (catatanDosen == null || catatanDosen.isBlank()) {
            throw new IllegalStateException("Catatan revisi wajib diisi.");
        }
        return logbookDAO.verifikasi(logbookId, LogbookHarian.STATUS_REVISI, catatanDosen);
    }

    public List<LogbookHarian> daftarByPenempatan(int penempatanId) throws SQLException {
        return logbookDAO.findByPenempatan(penempatanId);
    }

    public List<LogbookHarian> daftarByMahasiswa(int mahasiswaId) throws SQLException {
        return logbookDAO.findByMahasiswa(mahasiswaId);
    }

    public List<LogbookHarian> daftarByDosen(int dosenId) throws SQLException {
        return logbookDAO.findByDosen(dosenId);
    }

    public List<LogbookHarian> daftarMenungguVerifikasi() throws SQLException {
        return logbookDAO.findByStatus(LogbookHarian.STATUS_MENUNGGU);
    }

    public List<LogbookHarian> daftarSemua() throws SQLException {
        return logbookDAO.findAllDetail();
    }

    public int jumlahTerverifikasi(int penempatanId) throws SQLException {
        return logbookDAO.countDiverifikasi(penempatanId);
    }
}
