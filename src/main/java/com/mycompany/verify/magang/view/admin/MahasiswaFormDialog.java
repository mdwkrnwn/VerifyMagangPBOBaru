/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.verify.magang.view.admin;

import com.mycompany.verify.magang.model.Mahasiswa;
import java.awt.Component;
import java.awt.GridLayout;
import javax.swing.*;

/** Hanya mengurus tampilan form tambah/ubah mahasiswa. */
public class MahasiswaFormDialog {

    private final JTextField nim = new JTextField();
    private final JTextField nama = new JTextField();
    private final JTextField jurusan = new JTextField();
    private final JTextField angkatan = new JTextField();
    private final JTextField noHp = new JTextField();
    private final JTextField alamat = new JTextField();
    private final JTextField username = new JTextField();
    private final JPasswordField password = new JPasswordField();
    private final JPanel panel = new JPanel(new GridLayout(0, 2, 8, 8));

    public MahasiswaFormDialog(boolean denganAkun) {
        baris("NIM:", nim);
        baris("Nama:", nama);
        baris("Jurusan:", jurusan);
        baris("Angkatan:", angkatan);
        baris("No. HP:", noHp);
        baris("Alamat:", alamat);
        if (denganAkun) {
            baris("Username:", username);
            baris("Password:", password);
        }
    }

    private void baris(String label, JComponent input) {
        panel.add(new JLabel(label));
        panel.add(input);
    }

    public void isiDari(Mahasiswa m) {
        nim.setText(m.getNim());
        nama.setText(m.getNama());
        jurusan.setText(m.getJurusan());
        angkatan.setText(String.valueOf(m.getAngkatan()));
        noHp.setText(m.getNoHp());
        alamat.setText(m.getAlamat());
    }

    public boolean tampil(Component induk, String judul) {
        return JOptionPane.showConfirmDialog(induk, panel, judul,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION;
    }

    public void salinKe(Mahasiswa m) {
        m.setNim(nim.getText());
        m.setNama(nama.getText());
        m.setJurusan(jurusan.getText());
        m.setAngkatan(Integer.parseInt(angkatan.getText().trim()));
        m.setNoHp(noHp.getText());
        m.setAlamat(alamat.getText());
    }

    public String getUsername() {
        return username.getText();
    }

    public String getPassword() {
        return new String(password.getPassword());
    }
}

