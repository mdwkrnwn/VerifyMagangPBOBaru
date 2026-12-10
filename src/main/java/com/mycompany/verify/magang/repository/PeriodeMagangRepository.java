package com.mycompany.verify.magang.repository;

import com.mycompany.verify.magang.model.PeriodeMagang;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface PeriodeMagangRepository {

    int insert(PeriodeMagang periode) throws SQLException;

    boolean update(PeriodeMagang periode) throws SQLException;

    boolean delete(int id) throws SQLException;

    Optional<PeriodeMagang> findById(int id) throws SQLException;

    List<PeriodeMagang> findAll() throws SQLException;

    Optional<PeriodeMagang> findAktif() throws SQLException;

    boolean aktifkan(int id) throws SQLException;
}