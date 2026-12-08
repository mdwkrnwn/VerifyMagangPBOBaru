package com.mycompany.verify.magang.repository;

import com.mycompany.verify.magang.model.PenempatanMagang;
import java.sql.SQLException;
import java.util.Optional;

public interface PenempatanRepository {

    Optional<PenempatanMagang> findById(int id) throws SQLException;

    Optional<PenempatanMagang> findAktifByMahasiswa(int mahasiswaId)
            throws SQLException;
}