/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.mycompany.verify.magang.repository;
import com.mycompany.verify.magang.model.Mitra;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
/**
 *
 * @author arief
 */
public interface MitraRepository {
    List<Mitra> findAll() throws SQLException;

    List<Mitra> search(String keyword) throws SQLException;

    boolean delete(int id) throws SQLException;
    
    Optional<Mitra> findById(int id) throws SQLException;
}
