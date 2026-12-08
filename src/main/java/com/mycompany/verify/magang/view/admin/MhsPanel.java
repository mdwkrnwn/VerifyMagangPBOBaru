/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package com.mycompany.verify.magang.view.admin;

import com.mycompany.verify.magang.model.Mahasiswa;
import com.mycompany.verify.magang.service.MahasiswaService;

import java.sql.SQLException;
import java.util.List;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
/**
 *
 * @author User
 */
public class MhsPanel extends javax.swing.JPanel {

    /**
     * Creates new form MhsPanel
     */
    private final MahasiswaService mahasiswaService = new MahasiswaService();

    public MhsPanel() {
        initComponents();

        aturTabel();
        pasangEvent();
        tampilkanMahasiswa();
    }

    private void aturTabel() {
        DefaultTableModel model = new DefaultTableModel(
                new Object[][]{},
                new String[]{
                    "NIM", "Nama", "Jurusan", "Angkatan",
                    "No. HP", "Alamat", "ID", "User ID"
                }
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        jTable1.setModel(model);

        // Sembunyikan kolom ID dan User ID.
        jTable1.removeColumn(jTable1.getColumnModel().getColumn(7));
        jTable1.removeColumn(jTable1.getColumnModel().getColumn(6));

        jTable1.setSelectionMode(
                javax.swing.ListSelectionModel.SINGLE_SELECTION
        );
    }

    private void pasangEvent() {
        jButton1.addActionListener(e -> tambahMahasiswa());
        jButton2.addActionListener(e -> ubahMahasiswa());
        jButton4.addActionListener(e -> hapusMahasiswa());

        // Pencarian langsung saat pengguna mengetik.
        jTextField1.setText("");
        jTextField1.setToolTipText("Cari berdasarkan NIM, nama, atau jurusan");

        jTextField1.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                cariMahasiswa();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                cariMahasiswa();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                cariMahasiswa();
            }
        });
    }

    private void tampilkanMahasiswa() {
        try {
            List<Mahasiswa> daftar = mahasiswaService.daftarMahasiswa();
            isiTabel(daftar);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Gagal mengambil data mahasiswa:\n" + e.getMessage(),
                    "Kesalahan Database",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void cariMahasiswa() {
        try {
            String keyword = jTextField1.getText().trim();
            List<Mahasiswa> daftar = mahasiswaService.cari(keyword);
            isiTabel(daftar);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Gagal mencari data:\n" + e.getMessage(),
                    "Kesalahan Database",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void isiTabel(List<Mahasiswa> daftar) {
        DefaultTableModel model = (DefaultTableModel) jTable1.getModel();

        model.setRowCount(0);

        for (Mahasiswa m : daftar) {
            model.addRow(new Object[]{
                m.getNim(),
                m.getNama(),
                m.getJurusan(),
                m.getAngkatan(),
                m.getNoHp(),
                m.getAlamat(),
                m.getId(),
                m.getUserId()
            });
        }
    }

    private void tambahMahasiswa() {
        MahasiswaFormDialog form = new MahasiswaFormDialog(true);

        if (!form.tampil(this, "Tambah Mahasiswa")) {
            return;
        }

        try {
            Mahasiswa m = new Mahasiswa();
            form.salinKe(m);

            mahasiswaService.tambah(m, form.getUsername(), form.getPassword());

            JOptionPane.showMessageDialog(
                    this, "Data mahasiswa berhasil ditambahkan.");

            tampilkanMahasiswa();

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Angkatan harus berupa angka.");
        } catch (SQLException | IllegalStateException e) {
            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage(),
                    "Gagal Menambahkan Mahasiswa",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void ubahMahasiswa() {
        Mahasiswa m = ambilMahasiswaTerpilih();

        if (m == null) {
            JOptionPane.showMessageDialog(
                    this, "Pilih mahasiswa yang ingin diubah terlebih dahulu.");
            return;
        }

        MahasiswaFormDialog form = new MahasiswaFormDialog(false);
        form.isiDari(m);

        if (!form.tampil(this, "Ubah Data Mahasiswa")) {
            return;
        }

        try {
            form.salinKe(m);
            mahasiswaService.ubah(m);

            JOptionPane.showMessageDialog(
                    this, "Data mahasiswa berhasil diperbarui.");

            tampilkanMahasiswa();

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Angkatan harus berupa angka.");
        } catch (SQLException | IllegalStateException e) {
            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage(),
                    "Gagal Mengubah Data",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void resetPassword() {
        Mahasiswa m = ambilMahasiswaTerpilih();

        if (m == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Pilih mahasiswa terlebih dahulu."
            );
            return;
        }

        JPasswordField passwordBaru = new JPasswordField();

        int hasil = JOptionPane.showConfirmDialog(
                this,
                new Object[]{
                    "Reset password untuk: " + m.getNama(),
                    "Masukkan password baru:",
                    passwordBaru
                },
                "Reset Password",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (hasil != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            mahasiswaService.resetPassword(
                    m.getUserId(),
                    new String(passwordBaru.getPassword())
            );

            JOptionPane.showMessageDialog(
                    this,
                    "Password berhasil direset."
            );

        } catch (SQLException | IllegalStateException e) {
            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage(),
                    "Gagal Reset Password",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void hapusMahasiswa() {
        Mahasiswa m = ambilMahasiswaTerpilih();

        if (m == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Pilih mahasiswa yang ingin dihapus terlebih dahulu."
            );
            return;
        }

        int konfirmasi = JOptionPane.showConfirmDialog(
                this,
                "Apakah Anda yakin ingin menghapus mahasiswa "
                + m.getNama() + "?\nAkun login terkait juga akan dihapus.",
                "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (konfirmasi != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            mahasiswaService.hapus(m.getId());

            JOptionPane.showMessageDialog(
                    this,
                    "Data mahasiswa berhasil dihapus."
            );

            tampilkanMahasiswa();

        } catch (SQLException | IllegalStateException e) {
            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage(),
                    "Gagal Menghapus Data",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private Mahasiswa ambilMahasiswaTerpilih() {
        int baris = jTable1.getSelectedRow();

        if (baris == -1) {
            return null;
        }

        int barisModel = jTable1.convertRowIndexToModel(baris);

        DefaultTableModel model = (DefaultTableModel) jTable1.getModel();

        Mahasiswa m = new Mahasiswa();

        m.setNim(model.getValueAt(barisModel, 0).toString());
        m.setNama(model.getValueAt(barisModel, 1).toString());
        m.setJurusan(model.getValueAt(barisModel, 2).toString());
        m.setAngkatan(Integer.parseInt(
                model.getValueAt(barisModel, 3).toString()
        ));

        Object noHp = model.getValueAt(barisModel, 4);
        Object alamat = model.getValueAt(barisModel, 5);

        m.setNoHp(noHp == null ? "" : noHp.toString());
        m.setAlamat(alamat == null ? "" : alamat.toString());

        m.setId(Integer.parseInt(
                model.getValueAt(barisModel, 6).toString()
        ));

        m.setUserId(Integer.parseInt(
                model.getValueAt(barisModel, 7).toString()
        ));

        return m;
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jTextField1 = new javax.swing.JTextField();
        jButton1 = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();
        jButton3 = new javax.swing.JButton();
        jButton4 = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        jLabel2 = new javax.swing.JLabel();
        jLabel1 = new javax.swing.JLabel();
        jPanel2 = new javax.swing.JPanel();
        jButton5 = new javax.swing.JButton();
        jLabel13 = new javax.swing.JLabel();
        jLabel12 = new javax.swing.JLabel();

        setBackground(new java.awt.Color(245, 247, 250));
        setPreferredSize(new java.awt.Dimension(696, 231));

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));

        jTextField1.setText("Cari data.....");
        jTextField1.addActionListener(this::jTextField1ActionPerformed);

        jButton1.setBackground(new java.awt.Color(0, 102, 255));
        jButton1.setText("Tambah");

        jButton2.setText("Ubah");

        jButton3.setText("Reset Password");
        jButton3.addActionListener(this::jButton3ActionPerformed);

        jButton4.setText("Hapus");

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null}
            },
            new String [] {
                "NIM", "Nama", "Jurusan", "Angkatan", "No. HP", "Alamat"
            }
        ));
        jScrollPane1.setViewportView(jTable1);
        if (jTable1.getColumnModel().getColumnCount() > 0) {
            jTable1.getColumnModel().getColumn(0).setResizable(false);
            jTable1.getColumnModel().getColumn(1).setResizable(false);
            jTable1.getColumnModel().getColumn(2).setResizable(false);
            jTable1.getColumnModel().getColumn(3).setResizable(false);
            jTable1.getColumnModel().getColumn(4).setResizable(false);
            jTable1.getColumnModel().getColumn(5).setResizable(false);
        }

        jLabel2.setForeground(new java.awt.Color(99, 115, 158));
        jLabel2.setText("Kelola data mahasiswa beserta akun login-nya");

        jLabel1.setFont(new java.awt.Font("Poppins", 1, 24)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(15, 30, 61));
        jLabel1.setText("Data Mahasiswa");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addComponent(jLabel2)
                .addGap(0, 0, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jScrollPane1)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, 201, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 314, Short.MAX_VALUE)
                        .addComponent(jButton1, javax.swing.GroupLayout.PREFERRED_SIZE, 86, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jButton2)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jButton3)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jButton4)))
                .addGap(29, 29, 29))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addComponent(jLabel1)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel2)
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jTextField1, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jButton1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jButton2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jButton3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jButton4))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 549, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(90, Short.MAX_VALUE))
        );

        jPanel2.setBackground(new java.awt.Color(153, 153, 153));

        jButton5.setText("KELUAR");
        jButton5.addActionListener(this::jButton5ActionPerformed);

        jLabel13.setBackground(new java.awt.Color(0, 153, 255));
        jLabel13.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel13.setForeground(new java.awt.Color(0, 102, 255));
        jLabel13.setText("ADMIN");

        jLabel12.setBackground(new java.awt.Color(100, 116, 139));
        jLabel12.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel12.setForeground(new java.awt.Color(0, 0, 0));
        jLabel12.setText("Selamat Datang, Administrator Magang");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel2Layout.createSequentialGroup()
                .addGap(29, 29, 29)
                .addComponent(jLabel12)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jLabel13)
                .addGap(18, 18, 18)
                .addComponent(jButton5)
                .addGap(20, 20, 20))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(jLabel12)
                        .addComponent(jLabel13))
                    .addComponent(jButton5))
                .addContainerGap(23, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(21, 21, 21)
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
            .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(40, 40, 40)
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void jTextField1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField1ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jTextField1ActionPerformed

    private void jButton3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton3ActionPerformed
        // TODO add your handling code here:
        resetPassword();
    }//GEN-LAST:event_jButton3ActionPerformed

    private void jButton5ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton5ActionPerformed
        // TODO add your handling code here:
        com.mycompany.verify.magang.view.common.Logout.konfirmasi(this);
    }//GEN-LAST:event_jButton5ActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton3;
    private javax.swing.JButton jButton4;
    private javax.swing.JButton jButton5;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable jTable1;
    private javax.swing.JTextField jTextField1;
    // End of variables declaration//GEN-END:variables
}
