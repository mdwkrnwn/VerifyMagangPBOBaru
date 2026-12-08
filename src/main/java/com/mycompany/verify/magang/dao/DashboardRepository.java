/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.verify.magang.dao;

import com.mycompany.verify.magang.model.DashboardMahasiswa;
import java.sql.SQLException;
import java.util.Optional;

public interface DashboardRepository {
    Optional<DashboardMahasiswa> findByMahasiswaId(int mahasiswaId) throws SQLException;
}