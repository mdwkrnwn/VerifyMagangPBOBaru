package com.mycompany.verify.magang.service;

import com.mycompany.verify.magang.model.PenilaianMagang;
import com.mycompany.verify.magang.model.PenempatanMagang;
import com.mycompany.verify.magang.repository.PenilaianRepository;
import com.mycompany.verify.magang.repository.PenempatanRepository;

import java.math.BigDecimal;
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
class PenilaianServiceTest {

    @Mock
    private PenilaianRepository penilaianRepository;

    @Mock
    private PenempatanRepository penempatanRepository;

    @Mock
    private PenempatanMagang penempatan;

    private PenilaianService penilaianService;

    @BeforeEach
    void setUp() {
        penilaianService = new PenilaianService(
                penilaianRepository,
                penempatanRepository
        );
    }

    private PenilaianMagang buatPenilaianValid() {
        PenilaianMagang penilaian = new PenilaianMagang();

        penilaian.setPenempatanId(1);
        penilaian.setNilaiMitra(new BigDecimal("80"));
        penilaian.setNilaiDosen(new BigDecimal("90"));
        penilaian.setCatatan("Kinerja mahasiswa baik.");

        return penilaian;
    }

    private void siapkanPenempatan() throws SQLException {
        when(penempatanRepository.findById(1))
                .thenReturn(Optional.of(penempatan));

        when(penempatan.getDosenId()).thenReturn(10);
    }

   @Test
void simpanPenilaian_DataValid_BerhasilDisimpan() throws SQLException {
    siapkanPenempatan();

    PenilaianMagang penilaian = buatPenilaianValid();

    when(penilaianRepository.existsByPenempatan(1))
            .thenReturn(false);

    when(penilaianRepository.insert(penilaian))
            .thenReturn(100);

    int hasil = penilaianService.simpanPenilaian(penilaian);

    assertEquals(100, hasil);
    assertEquals(10, penilaian.getDosenId());
    assertNotNull(penilaian.getTanggalPenilaian());
    assertEquals(0, penilaian.getNilaiAkhir()
            .compareTo(new BigDecimal("86.00")));

    verify(penilaianRepository).insert(penilaian);
}

    @Test
    void simpanPenilaian_PenempatanTidakDitemukan_Ditolak()
            throws SQLException {

        PenilaianMagang penilaian = buatPenilaianValid();

        when(penempatanRepository.findById(1))
                .thenReturn(Optional.empty());

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> penilaianService.simpanPenilaian(penilaian)
        );

        assertEquals(
                "Penempatan tidak ditemukan.",
                exception.getMessage()
        );

        verify(penilaianRepository, never()).insert(any());
    }

    @Test
    void simpanPenilaian_PenempatanSudahDinilai_Ditolak()
            throws SQLException {

        PenilaianMagang penilaian = buatPenilaianValid();

        when(penempatanRepository.findById(1))
                .thenReturn(Optional.of(penempatan));

        when(penilaianRepository.existsByPenempatan(1))
                .thenReturn(true);

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> penilaianService.simpanPenilaian(penilaian)
        );

        assertEquals(
                "Penempatan ini sudah dinilai. Gunakan fitur ubah penilaian.",
                exception.getMessage()
        );

        verify(penilaianRepository, never()).insert(any());
    }

    @Test
    void simpanPenilaian_NilaiMitraKosong_Ditolak()
            throws SQLException {

        when(penempatanRepository.findById(1))
                .thenReturn(Optional.of(penempatan));

        PenilaianMagang penilaian = buatPenilaianValid();
        penilaian.setNilaiMitra(null);

        when(penilaianRepository.existsByPenempatan(1))
                .thenReturn(false);

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> penilaianService.simpanPenilaian(penilaian)
        );

        assertEquals(
                "Nilai dari mitra wajib diisi.",
                exception.getMessage()
        );

        verify(penilaianRepository, never()).insert(any());
    }

    @Test
    void simpanPenilaian_NilaiDiLuarRentang_Ditolak()
            throws SQLException {

     when(penempatanRepository.findById(1))
        .thenReturn(Optional.of(penempatan));

        PenilaianMagang penilaian = buatPenilaianValid();
        penilaian.setNilaiDosen(new BigDecimal("110"));

        when(penilaianRepository.existsByPenempatan(1))
                .thenReturn(false);

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> penilaianService.simpanPenilaian(penilaian)
        );

        assertEquals(
                "Nilai dosen harus berada pada rentang 0 sampai 100.",
                exception.getMessage()
        );

        verify(penilaianRepository, never()).insert(any());
    }

    @Test
    void ubahPenilaian_DataValid_BerhasilDiubah()
            throws SQLException {

        PenilaianMagang penilaian = buatPenilaianValid();

        when(penilaianRepository.update(penilaian))
                .thenReturn(true);

        boolean hasil = penilaianService.ubahPenilaian(penilaian);

        assertTrue(hasil);

        assertEquals(0, penilaian.getNilaiAkhir()
                .compareTo(new BigDecimal("86.00")));

        verify(penilaianRepository).update(penilaian);
    }

    @Test
    void ubahPenilaian_NilaiDiLuarRentang_Ditolak()
            throws SQLException {

        PenilaianMagang penilaian = buatPenilaianValid();
        penilaian.setNilaiMitra(new BigDecimal("-5"));

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> penilaianService.ubahPenilaian(penilaian)
        );

        assertEquals(
                "Nilai mitra harus berada pada rentang 0 sampai 100.",
                exception.getMessage()
        );

        verify(penilaianRepository, never()).update(any());
    }

    @Test
    void hapusPenilaian_BerhasilDihapus() throws SQLException {
        when(penilaianRepository.delete(10))
                .thenReturn(true);

        boolean hasil = penilaianService.hapusPenilaian(10);

        assertTrue(hasil);

        verify(penilaianRepository).delete(10);
    }

    @Test
    void penilaianByPenempatan_BerhasilMengambilData()
            throws SQLException {

        PenilaianMagang penilaian = buatPenilaianValid();

        when(penilaianRepository.findByPenempatan(1))
                .thenReturn(Optional.of(penilaian));

        Optional<PenilaianMagang> hasil
                = penilaianService.penilaianByPenempatan(1);

        assertTrue(hasil.isPresent());
        assertSame(penilaian, hasil.get());

        verify(penilaianRepository).findByPenempatan(1);
    }

    @Test
    void daftarByMahasiswa_BerhasilMengambilData()
            throws SQLException {

        List<PenilaianMagang> data = List.of(
                buatPenilaianValid()
        );

        when(penilaianRepository.findByMahasiswa(5))
                .thenReturn(data);

        List<PenilaianMagang> hasil
                = penilaianService.daftarByMahasiswa(5);

        assertEquals(data, hasil);

        verify(penilaianRepository).findByMahasiswa(5);
    }

    @Test
    void penilaianRepository_ImplementasiPengganti_DapatDigunakan()
            throws SQLException {

        PenilaianRepository repositoryPengganti
                = mock(PenilaianRepository.class);

        PenilaianService servicePengganti = new PenilaianService(
                repositoryPengganti,
                penempatanRepository
        );

        List<PenilaianMagang> data = List.of(
                buatPenilaianValid()
        );

        when(repositoryPengganti.findByMahasiswa(5))
                .thenReturn(data);

        List<PenilaianMagang> hasil
                = servicePengganti.daftarByMahasiswa(5);

        assertEquals(data, hasil);

        verify(repositoryPengganti).findByMahasiswa(5);
    }
}
