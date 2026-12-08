/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */

package com.mycompany.verify.magang.repository;

import com.mycompany.verify.magang.model.Dosen;
import java.sql.SQLException;
import java.util.List;

public interface DosenRepository {

    List<Dosen> findAll() throws SQLException;

    List<Dosen> search(String keyword) throws SQLException;

    boolean delete(int id) throws SQLException;
}

