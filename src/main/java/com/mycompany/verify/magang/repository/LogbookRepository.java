
package com.mycompany.verify.magang.repository;

import com.mycompany.verify.magang.model.LogbookHarian;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface LogbookRepository {

    int insert(LogbookHarian logbook) throws SQLException;

    boolean update(LogbookHarian logbook) throws SQLException;

    boolean delete(int id) throws SQLException;

    Optional<LogbookHarian> findById(int id) throws SQLException;

    List<LogbookHarian> findByPenempatan(int penempatanId) throws SQLException;

    List<LogbookHarian> findByMahasiswa(int mahasiswaId) throws SQLException;

    List<LogbookHarian> findByDosen(int dosenId) throws SQLException;

    List<LogbookHarian> findAllDetail() throws SQLException;

    List<LogbookHarian> findByStatus(String status) throws SQLException;

    boolean verifikasi(int id, String status, String catatanDosen)
            throws SQLException;

    boolean existsByTanggal(int penempatanId, LocalDate tanggal)
            throws SQLException;

    int countDiverifikasi(int penempatanId) throws SQLException;
}
