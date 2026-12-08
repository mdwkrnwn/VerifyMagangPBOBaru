package com.mycompany.verify.magang.service;

import com.mycompany.verify.magang.dao.LogbookDAO;
import com.mycompany.verify.magang.dao.PenempatanDAO;
import com.mycompany.verify.magang.model.LogbookHarian;
import com.mycompany.verify.magang.model.PenempatanMagang;
import com.mycompany.verify.magang.repository.LogbookRepository;
import com.mycompany.verify.magang.repository.PenempatanRepository;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class LogbookService {

    private final LogbookRepository logbookRepository;
    private final PenempatanRepository penempatanRepository;

    public LogbookService() {
        this(new LogbookDAO(), new PenempatanDAO());
    }

    public LogbookService(
            LogbookRepository logbookRepository,
            PenempatanRepository penempatanRepository
    ) {
        this.logbookRepository = logbookRepository;
        this.penempatanRepository = penempatanRepository;
    }

    public int isiLogbook(LogbookHarian logbook) throws SQLException {
        Optional<PenempatanMagang> penempatan = penempatanRepository.findById(logbook.getPenempatanId());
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
        if (logbookRepository.existsByTanggal(logbook.getPenempatanId(), logbook.getTanggal())) {
            throw new IllegalStateException("Logbook untuk tanggal tersebut sudah ada.");
        }
        if (logbook.getJamMulai() != null && logbook.getJamSelesai() != null
                && logbook.getJamSelesai().isBefore(logbook.getJamMulai())) {
            throw new IllegalStateException("Jam selesai tidak boleh sebelum jam mulai.");
        }

        logbook.setStatusVerifikasi(LogbookHarian.STATUS_MENUNGGU);
        return logbookRepository.insert(logbook);
    }

    public Optional<LogbookHarian> cariById(int logbookId) throws SQLException {
        return logbookRepository.findById(logbookId);
    }

    public boolean ubahLogbook(LogbookHarian logbook) throws SQLException {
        Optional<LogbookHarian> existing = logbookRepository.findById(logbook.getId());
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
        return logbookRepository.update(logbook);
    }

    public boolean hapusLogbook(int logbookId) throws SQLException {
        Optional<LogbookHarian> existing = logbookRepository.findById(logbookId);
        if (existing.isEmpty()) {
            throw new IllegalStateException("Logbook tidak ditemukan.");
        }
        if (existing.get().isDiverifikasi()) {
            throw new IllegalStateException("Logbook yang sudah diverifikasi tidak dapat dihapus.");
        }
        return logbookRepository.delete(logbookId);
    }

    public boolean verifikasi(int logbookId, String catatanDosen) throws SQLException {
        return logbookRepository.verifikasi(logbookId, LogbookHarian.STATUS_DIVERIFIKASI, catatanDosen);
    }

    public boolean mintaRevisi(int logbookId, String catatanDosen) throws SQLException {
        if (catatanDosen == null || catatanDosen.isBlank()) {
            throw new IllegalStateException("Catatan revisi wajib diisi.");
        }
        return logbookRepository.verifikasi(logbookId, LogbookHarian.STATUS_REVISI, catatanDosen);
    }

    public List<LogbookHarian> daftarByPenempatan(int penempatanId) throws SQLException {
        return logbookRepository.findByPenempatan(penempatanId);
    }

    public List<LogbookHarian> daftarByMahasiswa(int mahasiswaId) throws SQLException {
        return logbookRepository.findByMahasiswa(mahasiswaId);
    }

    public List<LogbookHarian> daftarByDosen(int dosenId) throws SQLException {
        return logbookRepository.findByDosen(dosenId);
    }

    public List<LogbookHarian> daftarMenungguVerifikasi() throws SQLException {
        return logbookRepository.findByStatus(LogbookHarian.STATUS_MENUNGGU);
    }

    public List<LogbookHarian> daftarSemua() throws SQLException {
        return logbookRepository.findAllDetail();
    }

    public int jumlahTerverifikasi(int penempatanId) throws SQLException {
        return logbookRepository.countDiverifikasi(penempatanId);
    }
}
