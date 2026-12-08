/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package com.mycompany.verify.magang.dao;

import com.mycompany.verify.magang.model.Mahasiswa;
import com.mycompany.verify.magang.model.User;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface MahasiswaRepository extends MahasiswaLookup {
    List<Mahasiswa> findAll() throws SQLException;
    List<Mahasiswa> cari(String keyword) throws SQLException;
    Optional<Mahasiswa> findByNim(String nim) throws SQLException;
    int tambahDenganAkun(User user, Mahasiswa mahasiswa) throws SQLException;
    boolean update(Mahasiswa mahasiswa) throws SQLException;
    boolean hapus(int mahasiswaId) throws SQLException;
    int hitungPendaftaran(int mahasiswaId) throws SQLException;
}
