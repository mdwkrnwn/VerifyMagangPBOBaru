/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package com.mycompany.verify.magang.view.admin;

import com.mycompany.verify.magang.model.PenempatanMagang;
import com.mycompany.verify.magang.model.PenilaianMagang;
import com.mycompany.verify.magang.service.PenilaianService;

import java.sql.SQLException;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JOptionPane;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 *
 * @author User
 */
public class FormPenilaian extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(FormPenilaian.class.getName());
    private final PenilaianService penilaianService = new PenilaianService();

    private java.util.List<PenempatanMagang> daftarPenempatan
            = new java.util.ArrayList<>();

    private int idPenilaian = 0;
    private boolean modeEdit = false;
    private PenilaianMagang dataEdit;
    private Runnable onSuccess;

    /**
     * Creates new form FormPenilaian
     */
    public FormPenilaian() {
        initComponents();
        inisialisasiPerhitunganNilai();
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        txtDosen.setEditable(false);

        muatPenempatanBelumDinilai();
    }

    public FormPenilaian(int idPenilaian) {
        initComponents();
        inisialisasiPerhitunganNilai();
        this.idPenilaian = idPenilaian;
        this.modeEdit = true;

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        txtDosen.setEditable(false);

        muatDataPenilaian();
    }

    public FormPenilaian(Runnable onSuccess) {
        this();
        this.onSuccess = onSuccess;
    }

// Constructor untuk edit penilaian + callback
    public FormPenilaian(int idPenilaian, Runnable onSuccess) {
        this(idPenilaian);
        this.onSuccess = onSuccess;
    }

    private void muatDataPenilaian() {
        try {
            PenilaianMagang p = penilaianService
                    .penilaianById(idPenilaian)
                    .orElseThrow(()
                            -> new IllegalStateException(
                                    "Data penilaian tidak ditemukan."
                            )
                    );

            dataEdit = p;

            PenempatanMagang penempatan = penilaianService
                    .penempatanById(p.getPenempatanId())
                    .orElseThrow(()
                            -> new IllegalStateException(
                                    "Data penempatan tidak ditemukan."
                            )
                    );

            daftarPenempatan.clear();
            daftarPenempatan.add(penempatan);

            DefaultComboBoxModel<String> model
                    = new DefaultComboBoxModel<>();

            model.addElement(
                    penempatan.getNamaMahasiswa()
                    + " - " + penempatan.getNamaMitra()
                    + " (ID: " + penempatan.getId() + ")"
            );

            cmbPenempatan.setModel(model);
            cmbPenempatan.setSelectedIndex(0);
            cmbPenempatan.setEnabled(false);

            txtDosen.setText(penempatan.getNamaDosen());

            txtNilaiMitra.setText(
                    p.getNilaiMitra().toPlainString()
            );

            txtNilaiDosen.setText(
                    p.getNilaiDosen().toPlainString()
            );

            txtCatatan.setText(p.getCatatan());

            hitungNilaiAkhir();

            btnSimpan.setText("Simpan Perubahan");

        } catch (SQLException | IllegalStateException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Gagal memuat penilaian: " + e.getMessage(),
                    "Kesalahan",
                    JOptionPane.ERROR_MESSAGE
            );

            dispose();
        }
    }

    private void hitungNilaiAkhir() {
        try {
            String nilaiMitra = txtNilaiMitra.getText().trim();
            String nilaiDosen = txtNilaiDosen.getText().trim();

            if (nilaiMitra.isEmpty() || nilaiDosen.isEmpty()) {
                txtNilaiAkhir.setText("00.00");
                return;
            }

            BigDecimal mitra = new BigDecimal(nilaiMitra);
            BigDecimal dosen = new BigDecimal(nilaiDosen);

            BigDecimal hasil = mitra
                    .multiply(new BigDecimal("0.40"))
                    .add(
                            dosen.multiply(new BigDecimal("0.60"))
                    )
                    .setScale(2, RoundingMode.HALF_UP);

            txtNilaiAkhir.setText(hasil.toPlainString());

        } catch (NumberFormatException e) {
            txtNilaiAkhir.setText("00.00");
        }
    }

    private void muatPenempatanBelumDinilai() {
        try {
            daftarPenempatan
                    = penilaianService.daftarPenempatanBelumDinilai();

            DefaultComboBoxModel<String> model
                    = new DefaultComboBoxModel<>();

            for (PenempatanMagang p : daftarPenempatan) {
                String item = p.getNamaMahasiswa()
                        + " - " + p.getNamaMitra()
                        + " (ID: " + p.getId() + ")";

                model.addElement(item);
            }

            cmbPenempatan.setModel(model);

            if (!daftarPenempatan.isEmpty()) {
                cmbPenempatan.setSelectedIndex(0);
                tampilkanDosenPembimbing();
            } else {
                txtDosen.setText("");
                JOptionPane.showMessageDialog(
                        this,
                        "Tidak ada penempatan yang belum dinilai."
                );
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Gagal memuat penempatan: " + e.getMessage()
            );
        }
    }

    private void tampilkanDosenPembimbing() {
        int index = cmbPenempatan.getSelectedIndex();

        if (index >= 0 && index < daftarPenempatan.size()) {
            PenempatanMagang p = daftarPenempatan.get(index);
            txtDosen.setText(p.getNamaDosen());
        } else {
            txtDosen.setText("");
        }
    }

    private void inisialisasiPerhitunganNilai() {
        DocumentListener listener = new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                hitungNilaiAkhir();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                hitungNilaiAkhir();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                hitungNilaiAkhir();
            }
        };

        txtNilaiMitra.getDocument().addDocumentListener(listener);
        txtNilaiDosen.getDocument().addDocumentListener(listener);
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel7 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        txtNilaiMitra = new javax.swing.JTextField();
        jLabel8 = new javax.swing.JLabel();
        jScrollPane3 = new javax.swing.JScrollPane();
        txtCatatan = new javax.swing.JTextArea();
        jLabel5 = new javax.swing.JLabel();
        txtNilaiDosen = new javax.swing.JTextField();
        jLabel10 = new javax.swing.JLabel();
        btnSimpan = new javax.swing.JButton();
        jLabel3 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        btnBatal = new javax.swing.JButton();
        cmbPenempatan = new javax.swing.JComboBox<>();
        txtDosen = new javax.swing.JTextField();
        jLabel1 = new javax.swing.JLabel();
        txtNilaiAkhir = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jLabel7.setFont(new java.awt.Font("Poppins Medium", 0, 12)); // NOI18N
        jLabel7.setText("Nilai Mitra (40%)");

        jLabel4.setFont(new java.awt.Font("Poppins Medium", 0, 12)); // NOI18N
        jLabel4.setText("Masukkan komponen nilai mahasiswa selama kegiatan magang");

        jLabel9.setFont(new java.awt.Font("Poppins Medium", 0, 12)); // NOI18N
        jLabel9.setText("NILAI AKHIR (OTOMATIS)");

        txtNilaiMitra.setBackground(new java.awt.Color(255, 255, 255));
        txtNilaiMitra.addActionListener(this::txtNilaiMitraActionPerformed);

        jLabel8.setFont(new java.awt.Font("Poppins Medium", 0, 12)); // NOI18N
        jLabel8.setText("Nilai Dosen (60%)");

        txtCatatan.setBackground(new java.awt.Color(255, 255, 255));
        txtCatatan.setColumns(20);
        txtCatatan.setRows(5);
        jScrollPane3.setViewportView(txtCatatan);

        jLabel5.setFont(new java.awt.Font("Poppins Medium", 0, 12)); // NOI18N
        jLabel5.setText("Mahasiswa / Penempatan");

        txtNilaiDosen.setBackground(new java.awt.Color(255, 255, 255));
        txtNilaiDosen.addActionListener(this::txtNilaiDosenActionPerformed);

        jLabel10.setFont(new java.awt.Font("Poppins Medium", 0, 12)); // NOI18N
        jLabel10.setText("Catatan Penilaian");

        btnSimpan.setBackground(new java.awt.Color(37, 99, 235));
        btnSimpan.setFont(new java.awt.Font("Poppins Medium", 0, 12)); // NOI18N
        btnSimpan.setText("Simpan Penilaian");
        btnSimpan.addActionListener(this::btnSimpanActionPerformed);

        jLabel3.setFont(new java.awt.Font("Poppins", 1, 18)); // NOI18N
        jLabel3.setText("Form Penilaian Magang");

        jLabel6.setFont(new java.awt.Font("Poppins Medium", 0, 12)); // NOI18N
        jLabel6.setText("Dosen Pembimbing");

        btnBatal.setFont(new java.awt.Font("Poppins Medium", 0, 12)); // NOI18N
        btnBatal.setText("Batal");
        btnBatal.addActionListener(this::btnBatalActionPerformed);

        cmbPenempatan.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        cmbPenempatan.addActionListener(this::cmbPenempatanActionPerformed);

        jLabel1.setFont(new java.awt.Font("Poppins Medium", 0, 14)); // NOI18N
        jLabel1.setText("Komponen Penilaian");

        txtNilaiAkhir.setFont(new java.awt.Font("Poppins", 1, 24)); // NOI18N
        txtNilaiAkhir.setForeground(new java.awt.Color(37, 99, 235));
        txtNilaiAkhir.setText("00.00");

        jLabel11.setText("40% nilai mitra + 60% nilai dosen");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(layout.createSequentialGroup()
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnBatal, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnSimpan))
                    .addGroup(javax.swing.GroupLayout.Alignment.LEADING, layout.createSequentialGroup()
                        .addGap(14, 14, 14)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(cmbPenempatan, javax.swing.GroupLayout.Alignment.TRAILING, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(txtDosen, javax.swing.GroupLayout.Alignment.TRAILING)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(txtNilaiMitra, javax.swing.GroupLayout.PREFERRED_SIZE, 199, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(txtNilaiDosen))
                            .addComponent(jScrollPane3)
                            .addGroup(layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel1)
                                    .addComponent(jLabel10)
                                    .addComponent(jLabel9)
                                    .addGroup(layout.createSequentialGroup()
                                        .addComponent(jLabel7)
                                        .addGap(149, 149, 149)
                                        .addComponent(jLabel8))
                                    .addComponent(jLabel6)
                                    .addComponent(jLabel5)
                                    .addComponent(jLabel4)
                                    .addComponent(jLabel3)
                                    .addComponent(txtNilaiAkhir)
                                    .addComponent(jLabel11))
                                .addGap(0, 61, Short.MAX_VALUE)))))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(jLabel3)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel4)
                .addGap(26, 26, 26)
                .addComponent(jLabel5)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(cmbPenempatan, javax.swing.GroupLayout.PREFERRED_SIZE, 46, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel6)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtDosen, javax.swing.GroupLayout.PREFERRED_SIZE, 47, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel7)
                    .addComponent(jLabel8))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(txtNilaiDosen, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtNilaiMitra, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addComponent(jLabel9)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(txtNilaiAkhir)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel11, javax.swing.GroupLayout.PREFERRED_SIZE, 16, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel10)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 57, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnBatal, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnSimpan, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(47, 47, 47))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void txtNilaiMitraActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtNilaiMitraActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtNilaiMitraActionPerformed

    private void txtNilaiDosenActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtNilaiDosenActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtNilaiDosenActionPerformed

    private void btnSimpanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSimpanActionPerformed

        try {
            // Validasi penempatan
            int index = cmbPenempatan.getSelectedIndex();

            if (index < 0 || index >= daftarPenempatan.size()) {
                JOptionPane.showMessageDialog(
                        this,
                        "Pilih penempatan mahasiswa terlebih dahulu."
                );
                return;
            }

            String nilaiMitraText = txtNilaiMitra.getText().trim();
            String nilaiDosenText = txtNilaiDosen.getText().trim();

            if (nilaiMitraText.isEmpty() || nilaiDosenText.isEmpty()) {
                JOptionPane.showMessageDialog(
                        this,
                        "Nilai Mitra dan Nilai Dosen wajib diisi."
                );
                return;
            }

            BigDecimal nilaiMitra = new BigDecimal(nilaiMitraText);
            BigDecimal nilaiDosen = new BigDecimal(nilaiDosenText);

            // Validasi rentang nilai
            if (nilaiMitra.compareTo(BigDecimal.ZERO) < 0
                    || nilaiMitra.compareTo(new BigDecimal("100")) > 0
                    || nilaiDosen.compareTo(BigDecimal.ZERO) < 0
                    || nilaiDosen.compareTo(new BigDecimal("100")) > 0) {

                JOptionPane.showMessageDialog(
                        this,
                        "Nilai harus berada dalam rentang 0 sampai 100."
                );
                return;
            }

            PenilaianMagang penilaian;

            if (modeEdit) {
                // Gunakan objek lama agar ID dan tanggal tetap dipertahankan
                penilaian = dataEdit;
            } else {
                penilaian = new PenilaianMagang();
                penilaian.setPenempatanId(
                        daftarPenempatan.get(index).getId()
                );
            }

            penilaian.setNilaiMitra(nilaiMitra);
            penilaian.setNilaiDosen(nilaiDosen);
            penilaian.setCatatan(txtCatatan.getText().trim());

            boolean berhasil;

            if (modeEdit) {
                if (dataEdit == null) {
                    JOptionPane.showMessageDialog(
                            this,
                            "Data penilaian belum berhasil dimuat.",
                            "Kesalahan",
                            JOptionPane.ERROR_MESSAGE
                    );
                    return;
                }

                penilaian = dataEdit;
                berhasil = penilaianService.ubahPenilaian(penilaian);
            } else {
                penilaianService.simpanPenilaian(penilaian);
                berhasil = true;
            }

            if (berhasil) {
                JOptionPane.showMessageDialog(
                        this,
                        modeEdit
                                ? "Penilaian berhasil diperbarui."
                                : "Penilaian berhasil disimpan.",
                        "Berhasil",
                        JOptionPane.INFORMATION_MESSAGE
                );
                if (onSuccess != null) {
                    onSuccess.run();
                }
                dispose();
            } else {
                JOptionPane.showMessageDialog(
                        this,
                        "Penilaian gagal disimpan."
                );
            }

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Masukkan nilai dalam format angka yang benar."
            );

        } catch (SQLException | IllegalStateException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Gagal menyimpan penilaian: " + e.getMessage(),
                    "Kesalahan",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }//GEN-LAST:event_btnSimpanActionPerformed

    private void btnBatalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBatalActionPerformed
        // TODO add your handling code here:
        dispose();
    }//GEN-LAST:event_btnBatalActionPerformed

    private void cmbPenempatanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbPenempatanActionPerformed
        // TODO add your handling code here:
        tampilkanDosenPembimbing();

    }//GEN-LAST:event_cmbPenempatanActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new FormPenilaian().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBatal;
    private javax.swing.JButton btnSimpan;
    private javax.swing.JComboBox<String> cmbPenempatan;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JTextArea txtCatatan;
    private javax.swing.JTextField txtDosen;
    private javax.swing.JLabel txtNilaiAkhir;
    private javax.swing.JTextField txtNilaiDosen;
    private javax.swing.JTextField txtNilaiMitra;
    // End of variables declaration//GEN-END:variables
}
