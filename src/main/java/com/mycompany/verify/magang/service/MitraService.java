/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.verify.magang.service;
import com.mycompany.verify.magang.dao.MitraDAO;
import com.mycompany.verify.magang.model.Mitra;
import java.sql.SQLException;
import java.util.Optional;
/**
 *
 * @author arief
 */
public class MitraService {
    private final MitraDAO dao = new MitraDAO();

    // Menambah mitra baru
    public void tambah(Mitra mitra) throws SQLException {
        if (mitra.getNama() == null || mitra.getNama().trim().isEmpty()) {
            throw new IllegalArgumentException("Nama mitra harus diisi!");
        }

        dao.insert(mitra);
    }

    // Mengubah mitra
    public void ubah(Mitra mitra) throws SQLException {
        if (mitra.getNama() == null || mitra.getNama().trim().isEmpty()) {
            throw new IllegalArgumentException("Nama mitra harus diisi!");
        }

        dao.update(mitra);
    }

    // Mengambil data mitra berdasarkan ID
    public Optional<Mitra> cariById(int id) throws SQLException {
        return dao.findById(id);
    }
}
