/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.mycompany.verify.magang.dao;

import com.mycompany.verify.magang.model.Mahasiswa;
import java.sql.SQLException;
import java.util.Optional;

public interface MahasiswaLookup {
    Optional<Mahasiswa> findByUserId(int userId) throws SQLException;
}

