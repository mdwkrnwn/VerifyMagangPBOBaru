
package com.mycompany.verify.magang.repository;

import com.mycompany.verify.magang.model.PenilaianMagang;
import com.mycompany.verify.magang.model.PenempatanMagang;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface PenilaianRepository {

    // CRUD Penilaian
    int insert(PenilaianMagang penilaian) throws SQLException;

    boolean update(PenilaianMagang penilaian) throws SQLException;

    boolean delete(int id) throws SQLException;

    // Pencarian Penilaian
    Optional<PenilaianMagang> findById(int id) throws SQLException;

    Optional<PenilaianMagang> findByPenempatan(int penempatanId)
            throws SQLException;

    List<PenilaianMagang> findAllDetail() throws SQLException;

    List<PenilaianMagang> findByDosen(int dosenId) throws SQLException;

    List<PenilaianMagang> findByMahasiswa(int mahasiswaId)
            throws SQLException;

    // Validasi dan statistik
    boolean existsByPenempatan(int penempatanId) throws SQLException;

    BigDecimal rataRataNilaiAkhir() throws SQLException;

    // Penempatan yang belum memiliki penilaian
    List<PenempatanMagang> findPenempatanBelumDinilai()
            throws SQLException;
}
