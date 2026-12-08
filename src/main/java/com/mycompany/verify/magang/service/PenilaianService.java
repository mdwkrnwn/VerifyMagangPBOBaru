/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.verify.magang.service;

import com.mycompany.verify.magang.dao.PenempatanDAO;
import com.mycompany.verify.magang.dao.PenilaianDAO;
import com.mycompany.verify.magang.model.PenempatanMagang;
import com.mycompany.verify.magang.model.PenilaianMagang;
import com.mycompany.verify.magang.repository.PenilaianRepository;
import com.mycompany.verify.magang.repository.PenempatanRepository;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class PenilaianService {

    private static final BigDecimal NILAI_MIN = BigDecimal.ZERO;
    private static final BigDecimal NILAI_MAKS = new BigDecimal("100");

    private final PenilaianRepository penilaianDAO;
    private final PenempatanRepository penempatanDAO;

    public PenilaianService() {
        this(new PenilaianDAO(), new PenempatanDAO());
    }

    public PenilaianService(
            PenilaianRepository penilaianDAO,
            PenempatanRepository penempatanDAO) {

        this.penilaianDAO = penilaianDAO;
        this.penempatanDAO = penempatanDAO;
    }

    public int simpanPenilaian(PenilaianMagang penilaian) throws SQLException {
        Optional<PenempatanMagang> penempatan = penempatanDAO.findById(penilaian.getPenempatanId());
        if (penempatan.isEmpty()) {
            throw new IllegalStateException("Penempatan tidak ditemukan.");
        }
        if (penilaianDAO.existsByPenempatan(penilaian.getPenempatanId())) {
            throw new IllegalStateException(
                    "Penempatan ini sudah dinilai. Gunakan fitur ubah penilaian.");
        }

        validasiNilai(penilaian);

        penilaian.setDosenId(penempatan.get().getDosenId());
        if (penilaian.getTanggalPenilaian() == null) {
            penilaian.setTanggalPenilaian(LocalDate.now());
        }
        penilaian.hitungNilaiAkhir();
        return penilaianDAO.insert(penilaian);
    }

    public boolean ubahPenilaian(PenilaianMagang penilaian) throws SQLException {
        validasiNilai(penilaian);
        penilaian.hitungNilaiAkhir();
        return penilaianDAO.update(penilaian);
    }

    public boolean hapusPenilaian(int penilaianId) throws SQLException {
        return penilaianDAO.delete(penilaianId);
    }

    public Optional<PenilaianMagang> penilaianByPenempatan(int penempatanId) throws SQLException {
        return penilaianDAO.findByPenempatan(penempatanId);
    }

    public List<PenilaianMagang> daftarByMahasiswa(int mahasiswaId) throws SQLException {
        return penilaianDAO.findByMahasiswa(mahasiswaId);
    }

    public List<PenilaianMagang> daftarSemua() throws SQLException {
        return penilaianDAO.findAllDetail();
    }

    public List<PenilaianMagang> daftarByDosen(int dosenId) throws SQLException {
        return penilaianDAO.findByDosen(dosenId);
    }

    public BigDecimal rataRataNilai() throws SQLException {
        return penilaianDAO.rataRataNilaiAkhir();
    }

    private void validasiNilai(PenilaianMagang penilaian) {
        if (penilaian.getPenempatanId() <= 0) {
            throw new IllegalStateException("Penempatan wajib dipilih.");
        }
        if (penilaian.getNilaiMitra() == null) {
            throw new IllegalStateException("Nilai dari mitra wajib diisi.");
        }
        if (penilaian.getNilaiDosen() == null) {
            throw new IllegalStateException("Nilai dari dosen wajib diisi.");
        }
        cekRentang(penilaian.getNilaiMitra(), "Nilai mitra");
        cekRentang(penilaian.getNilaiDosen(), "Nilai dosen");
    }

    private void cekRentang(BigDecimal nilai, String label) {
        if (nilai.compareTo(NILAI_MIN) < 0 || nilai.compareTo(NILAI_MAKS) > 0) {
            throw new IllegalStateException(label + " harus berada pada rentang 0 sampai 100.");
        }
    }

    public Optional<PenilaianMagang> cariById(int id) throws SQLException {
        return penilaianDAO.findById(id);
    }

    public List<PenempatanMagang> daftarPenempatanBelumDinilai() throws SQLException {
        return penilaianDAO.findPenempatanBelumDinilai();
    }

    public Optional<PenilaianMagang> penilaianById(int id)
            throws SQLException {
        return penilaianDAO.findById(id);
    }

    public Optional<PenempatanMagang> penempatanById(int id)
            throws SQLException {
        return penempatanDAO.findById(id);
    }
}
