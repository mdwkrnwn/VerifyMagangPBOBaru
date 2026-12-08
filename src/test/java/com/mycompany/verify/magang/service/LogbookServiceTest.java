package com.mycompany.verify.magang.service;

import com.mycompany.verify.magang.model.LogbookHarian;
import com.mycompany.verify.magang.model.PenempatanMagang;
import com.mycompany.verify.magang.repository.LogbookRepository;
import com.mycompany.verify.magang.repository.PenempatanRepository;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LogbookServiceTest {

    @Mock
    private LogbookRepository logbookRepository;

    @Mock
    private PenempatanRepository penempatanRepository;

    @Mock
    private LogbookHarian logbook;

    @Mock
    private PenempatanMagang penempatan;

    private LogbookService logbookService;

    @BeforeEach
    void setUp() {
        logbookService = new LogbookService(
                logbookRepository,
                penempatanRepository
        );
    }

    private void siapkanPenempatanAktif() throws SQLException {
        when(penempatanRepository.findById(1))
                .thenReturn(Optional.of(penempatan));

        when(penempatan.isAktif()).thenReturn(true);
        when(logbook.getPenempatanId()).thenReturn(1);
    }

    @Test
    void isiLogbook_DataValid_BerhasilDisimpan() throws SQLException {
        siapkanPenempatanAktif();

        LocalDate tanggal = LocalDate.now();

        when(logbook.getTanggal()).thenReturn(tanggal);
        when(logbook.getKegiatan()).thenReturn("Mempelajari sistem aplikasi");

        when(logbookRepository.existsByTanggal(1, tanggal))
                .thenReturn(false);

        when(logbookRepository.insert(logbook)).thenReturn(100);

        int hasil = logbookService.isiLogbook(logbook);

        assertEquals(100, hasil);

        verify(logbook).setStatusVerifikasi(
                LogbookHarian.STATUS_MENUNGGU
        );

        verify(logbookRepository).insert(logbook);
    }

    @Test
    void isiLogbook_PenempatanTidakDitemukan_Ditolak() throws SQLException {
        when(logbook.getPenempatanId()).thenReturn(1);

        when(penempatanRepository.findById(1))
                .thenReturn(Optional.empty());

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> logbookService.isiLogbook(logbook)
        );

        assertEquals("Penempatan tidak ditemukan.", exception.getMessage());

        verify(logbookRepository, never()).insert(any());
    }

    @Test
    void isiLogbook_PenempatanTidakAktif_Ditolak() throws SQLException {
        when(penempatanRepository.findById(1))
                .thenReturn(Optional.of(penempatan));

        when(penempatan.isAktif()).thenReturn(false);
        when(logbook.getPenempatanId()).thenReturn(1);

        assertThrows(
                IllegalStateException.class,
                () -> logbookService.isiLogbook(logbook)
        );

        verify(logbookRepository, never()).insert(any());
    }

    @Test
    void isiLogbook_TanggalMasaDepan_Ditolak() throws SQLException {
        siapkanPenempatanAktif();

        when(logbook.getTanggal())
                .thenReturn(LocalDate.now().plusDays(1));

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> logbookService.isiLogbook(logbook)
        );

        assertEquals(
                "Tanggal logbook tidak boleh di masa depan.",
                exception.getMessage()
        );

        verify(logbookRepository, never()).insert(any());
    }

    @Test
    void isiLogbook_TanggalSudahAda_Ditolak() throws SQLException {
        siapkanPenempatanAktif();

        LocalDate tanggal = LocalDate.now();

        when(logbook.getTanggal()).thenReturn(tanggal);
        when(logbook.getKegiatan()).thenReturn("Mengerjakan aplikasi");

        when(logbookRepository.existsByTanggal(1, tanggal))
                .thenReturn(true);

        assertThrows(
                IllegalStateException.class,
                () -> logbookService.isiLogbook(logbook)
        );

        verify(logbookRepository, never()).insert(any());
    }

    @Test
    void isiLogbook_TanggalKosong_Ditolak() throws SQLException {
        siapkanPenempatanAktif();

        when(logbook.getTanggal()).thenReturn(null);

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> logbookService.isiLogbook(logbook)
        );

        assertEquals(
                "Tanggal logbook wajib diisi.",
                exception.getMessage()
        );

        verify(logbookRepository, never()).insert(any());
    }

    @Test
    void isiLogbook_KegiatanKosong_Ditolak() throws SQLException {
        siapkanPenempatanAktif();

        when(logbook.getTanggal()).thenReturn(LocalDate.now());
        when(logbook.getKegiatan()).thenReturn("   ");

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> logbookService.isiLogbook(logbook)
        );

        assertEquals(
                "Uraian kegiatan wajib diisi.",
                exception.getMessage()
        );

        verify(logbookRepository, never()).insert(any());
    }

    @Test
    void isiLogbook_JamSelesaiSebelumMulai_Ditolak() throws SQLException {
        siapkanPenempatanAktif();

        when(logbook.getTanggal()).thenReturn(LocalDate.now());
        when(logbook.getKegiatan()).thenReturn("Mengerjakan aplikasi");

        when(logbook.getJamMulai())
                .thenReturn(java.time.LocalTime.of(14, 0));

        when(logbook.getJamSelesai())
                .thenReturn(java.time.LocalTime.of(12, 0));

        when(logbookRepository.existsByTanggal(1, LocalDate.now()))
                .thenReturn(false);

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> logbookService.isiLogbook(logbook)
        );

        assertEquals(
                "Jam selesai tidak boleh sebelum jam mulai.",
                exception.getMessage()
        );

        verify(logbookRepository, never()).insert(any());
    }

    @Test
    void ubahLogbook_SudahDiverifikasi_Ditolak() throws SQLException {
        when(logbook.getId()).thenReturn(10);

        when(logbookRepository.findById(10))
                .thenReturn(Optional.of(logbook));

        when(logbook.isDiverifikasi()).thenReturn(true);

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> logbookService.ubahLogbook(logbook)
        );

        assertEquals(
                "Logbook yang sudah diverifikasi tidak dapat diubah.",
                exception.getMessage()
        );

        verify(logbookRepository, never()).update(any());
    }

    @Test
    void hapusLogbook_SudahDiverifikasi_Ditolak() throws SQLException {
        when(logbookRepository.findById(10))
                .thenReturn(Optional.of(logbook));

        when(logbook.isDiverifikasi()).thenReturn(true);

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> logbookService.hapusLogbook(10)
        );

        assertEquals(
                "Logbook yang sudah diverifikasi tidak dapat dihapus.",
                exception.getMessage()
        );

        verify(logbookRepository, never()).delete(anyInt());
    }

    @Test
    void mintaRevisi_CatatanKosong_Ditolak() throws SQLException {
        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> logbookService.mintaRevisi(10, "   ")
        );

        assertEquals(
                "Catatan revisi wajib diisi.",
                exception.getMessage()
        );

        verify(logbookRepository, never())
                .verifikasi(anyInt(), anyString(), anyString());
    }

    @Test
    void verifikasi_Logbook_Berhasil() throws SQLException {
        when(logbookRepository.verifikasi(
                10,
                LogbookHarian.STATUS_DIVERIFIKASI,
                "Sudah sesuai"
        )).thenReturn(true);

        boolean hasil = logbookService.verifikasi(
                10,
                "Sudah sesuai"
        );

        assertTrue(hasil);

        verify(logbookRepository).verifikasi(
                10,
                LogbookHarian.STATUS_DIVERIFIKASI,
                "Sudah sesuai"
        );
    }

    @Test
    void ubahLogbook_LogbookTidakDitemukan_Ditolak() throws Exception {
        when(logbook.getId()).thenReturn(10);
        when(logbookRepository.findById(10))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalStateException.class,
                () -> logbookService.ubahLogbook(logbook)
        );

        verify(logbookRepository, never()).update(any());
    }

    @Test
    void ubahLogbook_KegiatanKosong_Ditolak() throws Exception {
        when(logbook.getId()).thenReturn(10);
        when(logbookRepository.findById(10))
                .thenReturn(Optional.of(logbook));

        when(logbook.isDiverifikasi()).thenReturn(false);
        when(logbook.getKegiatan()).thenReturn(" ");

        assertThrows(
                IllegalStateException.class,
                () -> logbookService.ubahLogbook(logbook)
        );

        verify(logbookRepository, never()).update(any());
    }

    @Test
    void ubahLogbook_DataValid_BerhasilDiubah() throws Exception {
        when(logbook.getId()).thenReturn(10);
        when(logbookRepository.findById(10)).thenReturn(Optional.of(logbook));
        when(logbook.isDiverifikasi()).thenReturn(false);
        when(logbook.getKegiatan()).thenReturn("Mengerjakan dokumentasi");
        when(logbookRepository.update(logbook)).thenReturn(true);

        assertTrue(logbookService.ubahLogbook(logbook));

        verify(logbook).setStatusVerifikasi(LogbookHarian.STATUS_MENUNGGU);
        verify(logbookRepository).update(logbook);
    }

    @Test
    void hapusLogbook_LogbookTidakDitemukan_Ditolak() throws Exception {
        when(logbookRepository.findById(10))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalStateException.class,
                () -> logbookService.hapusLogbook(10)
        );

        verify(logbookRepository, never()).delete(10);
    }

    @Test
    void hapusLogbook_BelumDiverifikasi_BerhasilDihapus() throws Exception {
        when(logbookRepository.findById(10)).thenReturn(Optional.of(logbook));
        when(logbook.isDiverifikasi()).thenReturn(false);
        when(logbookRepository.delete(10)).thenReturn(true);

        assertTrue(logbookService.hapusLogbook(10));

        verify(logbookRepository).delete(10);
    }

    @Test
    void mintaRevisi_CatatanValid_Berhasil() throws Exception {
        when(logbookRepository.verifikasi(
                10,
                LogbookHarian.STATUS_REVISI,
                "Perjelas kegiatan"
        )).thenReturn(true);

        assertTrue(logbookService.mintaRevisi(10, "Perjelas kegiatan"));

        verify(logbookRepository).verifikasi(
                10,
                LogbookHarian.STATUS_REVISI,
                "Perjelas kegiatan"
        );
    }

    @Test
    void logbookRepository_ImplementasiPengganti_DapatDigunakan() throws SQLException {
        LogbookRepository repositoryPengganti = mock(LogbookRepository.class);

        LogbookService servicePengganti = new LogbookService(
                repositoryPengganti,
                penempatanRepository
        );

        List<LogbookHarian> dataLogbook = List.of(logbook);

        when(repositoryPengganti.findByMahasiswa(1))
                .thenReturn(dataLogbook);

        List<LogbookHarian> hasil
                = servicePengganti.daftarByMahasiswa(1);

        assertEquals(dataLogbook, hasil);

        verify(repositoryPengganti).findByMahasiswa(1);
    }

}
