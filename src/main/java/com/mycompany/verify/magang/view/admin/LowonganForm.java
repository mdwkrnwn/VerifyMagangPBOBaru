/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JDialog.java to edit this template
 */
package com.mycompany.verify.magang.view.admin;

import com.mycompany.verify.magang.model.LowonganMagang;
import com.mycompany.verify.magang.model.Mitra;
import com.mycompany.verify.magang.model.PeriodeMagang;

import com.mycompany.verify.magang.service.LowonganService;
import com.mycompany.verify.magang.service.PeriodeMagangService;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

import javax.swing.DefaultComboBoxModel;
import javax.swing.JOptionPane;

import javax.swing.DefaultListCellRenderer;
import java.awt.Component;

/**
 *
 * @author Valencza
 */
public class LowonganForm extends javax.swing.JDialog {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(LowonganForm.class.getName());

    private final LowonganService lowonganService = new LowonganService();
    private final PeriodeMagangService periodeService = new PeriodeMagangService();

    private LowonganMagang lowonganEdit;
    private boolean berhasilDisimpan = false;

    private List<Mitra> daftarMitra = new java.util.ArrayList<>();
    private List<PeriodeMagang> daftarPeriode = new java.util.ArrayList<>();

    /**
     * Creates new form LowonganForm
     */
    public LowonganForm(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();

        aturForm();
        muatPilihanMitra();
        muatPilihanPeriode();

        aturRendererMitra();
        aturRendererPeriode();
    }

    private void aturRendererMitra() {
        cmbMitra.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(
                    javax.swing.JList<?> list,
                    Object value,
                    int index,
                    boolean isSelected,
                    boolean cellHasFocus) {

                super.getListCellRendererComponent(
                        list, value, index, isSelected, cellHasFocus
                );

                if (value instanceof Mitra) {
                    setText(((Mitra) value).getNama());
                }

                return this;
            }
        });
    }

    private void aturRendererPeriode() {
        cmbPeriode.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(
                    javax.swing.JList<?> list,
                    Object value,
                    int index,
                    boolean isSelected,
                    boolean cellHasFocus) {

                super.getListCellRendererComponent(
                        list, value, index, isSelected, cellHasFocus
                );

                if (value instanceof PeriodeMagang) {
                    PeriodeMagang periode = (PeriodeMagang) value;

                    setText(
                            periode.getNama() + " - "
                            + periode.getTahunAkademik()
                            + " (" + periode.getSemester() + ")"
                    );
                }

                return this;
            }
        });
    }

    public boolean isBerhasilDisimpan() {
        return berhasilDisimpan;
    }

    private void aturForm() {
        cmbStatus.removeAllItems();
        cmbStatus.addItem(LowonganMagang.STATUS_BUKA);
        cmbStatus.addItem(LowonganMagang.STATUS_TUTUP);

        txtTanggalBuka.setToolTipText("Format: YYYY-MM-DD");
        txtTanggalTutup.setToolTipText("Format: YYYY-MM-DD");

        setLocationRelativeTo(getParent());
    }

    private void muatPilihanMitra() {
        try {
            daftarMitra = lowonganService.daftarMitraAktif();

            cmbMitra.removeAllItems();

            for (Mitra mitra : daftarMitra) {
                cmbMitra.addItem(mitra.getNama());
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Gagal memuat data mitra: " + e.getMessage()
            );
        }
    }

    private void muatPilihanPeriode() {
        try {
            daftarPeriode = periodeService.daftarSemua();

            cmbPeriode.removeAllItems();

            for (PeriodeMagang periode : daftarPeriode) {
                cmbPeriode.addItem(
                        periode.getNama() + " - "
                        + periode.getTahunAkademik() + " ("
                        + periode.getSemester() + ")"
                );
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Gagal memuat data periode: " + e.getMessage()
            );
        }
    }

    public void setDataLowongan(LowonganMagang lowongan) {
        this.lowonganEdit = lowongan;

        lblJudulForm.setText("Ubah Lowongan Magang");

        txtJudul.setText(lowongan.getJudul());
        txtDeskripsi.setText(lowongan.getDeskripsi());
        txtPersyaratan.setText(lowongan.getPersyaratan());
        txtKuota.setText(String.valueOf(lowongan.getKuota()));

        txtTunjangan.setText(
                lowongan.getTunjangan() == null
                ? ""
                : lowongan.getTunjangan().toPlainString()
        );

        txtLokasi.setText(lowongan.getLokasi());
        cmbStatus.setSelectedItem(lowongan.getStatus());

        txtTanggalBuka.setText(
                lowongan.getTanggalBuka() == null
                ? ""
                : lowongan.getTanggalBuka().toString()
        );

        txtTanggalTutup.setText(
                lowongan.getTanggalTutup() == null
                ? ""
                : lowongan.getTanggalTutup().toString()
        );

        // Memilih mitra berdasarkan ID
        for (int i = 0; i < daftarMitra.size(); i++) {
            if (daftarMitra.get(i).getId() == lowongan.getMitraId()) {
                cmbMitra.setSelectedIndex(i);
                break;
            }
        }

        // Memilih periode berdasarkan ID
        if (lowongan.getPeriodeId() != null) {
            for (int i = 0; i < daftarPeriode.size(); i++) {
                if (daftarPeriode.get(i).getId() == lowongan.getPeriodeId()) {
                    cmbPeriode.setSelectedIndex(i);
                    break;
                }
            }
        }
    }

    private void pilihMitra(int id) {
        for (int i = 0; i < daftarMitra.size(); i++) {
            if (daftarMitra.get(i).getId() == id) {
                cmbMitra.setSelectedIndex(i);
                return;
            }
        }
    }

    private void pilihPeriode(Integer id) {
        if (id == null) {
            cmbPeriode.setSelectedIndex(-1);
            return;
        }

        for (int i = 0; i < daftarPeriode.size(); i++) {
            if (daftarPeriode.get(i).getId() == id) {
                cmbPeriode.setSelectedIndex(i);
                return;
            }
        }
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblJudulForm = new javax.swing.JLabel();
        cmbMitra = new javax.swing.JComboBox<>();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        btnSimpan = new javax.swing.JButton();
        btnBatal = new javax.swing.JButton();
        cmbPeriode = new javax.swing.JComboBox<>();
        txtJudul = new javax.swing.JTextField();
        jScrollPane1 = new javax.swing.JScrollPane();
        txtPersyaratan = new javax.swing.JTextArea();
        jLabel11 = new javax.swing.JLabel();
        jScrollPane2 = new javax.swing.JScrollPane();
        txtDeskripsi = new javax.swing.JTextArea();
        txtKuota = new javax.swing.JTextField();
        txtTunjangan = new javax.swing.JTextField();
        txtLokasi = new javax.swing.JTextField();
        cmbStatus = new javax.swing.JComboBox<>();
        txtTanggalBuka = new javax.swing.JTextField();
        txtTanggalTutup = new javax.swing.JTextField();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);

        lblJudulForm.setText("Lowongan Magang");

        cmbMitra.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        jLabel1.setText("Mitra");

        jLabel2.setText("Period");

        jLabel3.setText("Lowongan");

        jLabel4.setText("Persyaratan");

        jLabel5.setText("Kuota");

        jLabel6.setText("Tunjangan");

        jLabel7.setText("Lokasi");

        jLabel8.setText("Status");

        jLabel9.setText("Tanggal Buka");

        jLabel10.setText("Tanggal Tutup");

        btnSimpan.setText("Simpan");
        btnSimpan.addActionListener(this::btnSimpanActionPerformed);

        btnBatal.setText("Batal");
        btnBatal.addActionListener(this::btnBatalActionPerformed);

        cmbPeriode.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        txtPersyaratan.setColumns(20);
        txtPersyaratan.setRows(5);
        jScrollPane1.setViewportView(txtPersyaratan);

        jLabel11.setText("Deskripsi");

        txtDeskripsi.setColumns(20);
        txtDeskripsi.setRows(5);
        jScrollPane2.setViewportView(txtDeskripsi);

        cmbStatus.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Buku", "Tutup" }));

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(143, 143, 143)
                        .addComponent(lblJudulForm))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(15, 15, 15)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(jLabel1)
                                .addGap(0, 0, Short.MAX_VALUE))
                            .addGroup(layout.createSequentialGroup()
                                .addGap(0, 0, Short.MAX_VALUE)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addGroup(layout.createSequentialGroup()
                                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                                                .addComponent(jLabel2)
                                                .addGap(48, 48, 48))
                                            .addGroup(layout.createSequentialGroup()
                                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                                    .addComponent(jLabel3)
                                                    .addComponent(jLabel11))
                                                .addGap(27, 27, 27)))
                                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                            .addComponent(jScrollPane2)
                                            .addComponent(cmbMitra, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                            .addComponent(cmbPeriode, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                            .addComponent(txtJudul)))
                                    .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addGroup(layout.createSequentialGroup()
                                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                                .addComponent(jLabel4)
                                                .addComponent(jLabel5)
                                                .addComponent(jLabel6)
                                                .addComponent(jLabel7)
                                                .addComponent(jLabel8))
                                            .addGap(18, 18, 18)
                                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                                .addComponent(txtKuota, javax.swing.GroupLayout.PREFERRED_SIZE, 71, javax.swing.GroupLayout.PREFERRED_SIZE)
                                                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                                .addComponent(txtTunjangan, javax.swing.GroupLayout.PREFERRED_SIZE, 116, javax.swing.GroupLayout.PREFERRED_SIZE)
                                                .addComponent(txtLokasi, javax.swing.GroupLayout.PREFERRED_SIZE, 176, javax.swing.GroupLayout.PREFERRED_SIZE)
                                                .addComponent(cmbStatus, javax.swing.GroupLayout.PREFERRED_SIZE, 128, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                            .addGroup(javax.swing.GroupLayout.Alignment.LEADING, layout.createSequentialGroup()
                                                .addComponent(jLabel10)
                                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                                .addComponent(txtTanggalTutup))
                                            .addGroup(javax.swing.GroupLayout.Alignment.LEADING, layout.createSequentialGroup()
                                                .addComponent(jLabel9)
                                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                                .addComponent(txtTanggalBuka, javax.swing.GroupLayout.PREFERRED_SIZE, 194, javax.swing.GroupLayout.PREFERRED_SIZE)))))))))
                .addContainerGap(83, Short.MAX_VALUE))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(btnBatal)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(btnSimpan)
                .addGap(12, 12, 12))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblJudulForm)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(cmbMitra, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel1))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(cmbPeriode, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3)
                    .addComponent(txtJudul, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel11)
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 51, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel4)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 58, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel5)
                    .addComponent(txtKuota, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel6)
                    .addComponent(txtTunjangan, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel7)
                    .addComponent(txtLokasi, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel8)
                    .addComponent(cmbStatus, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel9)
                    .addComponent(txtTanggalBuka, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel10)
                    .addComponent(txtTanggalTutup, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 33, Short.MAX_VALUE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnBatal)
                    .addComponent(btnSimpan))
                .addContainerGap())
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnBatalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBatalActionPerformed
        dispose();
    }//GEN-LAST:event_btnBatalActionPerformed

    private void btnSimpanActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSimpanActionPerformed
        try {
            int indexMitra = cmbMitra.getSelectedIndex();
            int indexPeriode = cmbPeriode.getSelectedIndex();

            if (indexMitra == -1) {
                throw new IllegalArgumentException("Pilih mitra terlebih dahulu.");
            }

            if (indexPeriode == -1) {
                throw new IllegalArgumentException("Pilih periode magang terlebih dahulu.");
            }

            Mitra mitra = daftarMitra.get(indexMitra);
            PeriodeMagang periode = daftarPeriode.get(indexPeriode);

            if (mitra == null) {
                throw new IllegalArgumentException("Silakan pilih mitra.");
            }

            String judul = txtJudul.getText().trim();

            if (judul.isEmpty()) {
                throw new IllegalArgumentException("Judul lowongan wajib diisi.");
            }

            int kuota = Integer.parseInt(txtKuota.getText().trim());

            String tunjanganText = txtTunjangan.getText().trim();
            BigDecimal tunjangan = tunjanganText.isEmpty()
                    ? null
                    : new BigDecimal(tunjanganText);

            String tanggalBukaText = txtTanggalBuka.getText().trim();
            String tanggalTutupText = txtTanggalTutup.getText().trim();

            LocalDate tanggalBuka = tanggalBukaText.isEmpty()
                    ? null : LocalDate.parse(tanggalBukaText);

            LocalDate tanggalTutup = tanggalTutupText.isEmpty()
                    ? null : LocalDate.parse(tanggalTutupText);

            LowonganMagang lowongan = lowonganEdit == null
                    ? new LowonganMagang()
                    : lowonganEdit;

            lowongan.setMitraId(mitra.getId());
            lowongan.setPeriodeId(periode == null ? null : periode.getId());
            lowongan.setJudul(judul);
            lowongan.setDeskripsi(txtDeskripsi.getText().trim());
            lowongan.setPersyaratan(txtPersyaratan.getText().trim());
            lowongan.setKuota(kuota);
            lowongan.setTunjangan(tunjangan);
            lowongan.setLokasi(txtLokasi.getText().trim());
            lowongan.setStatus((String) cmbStatus.getSelectedItem());
            lowongan.setTanggalBuka(tanggalBuka);
            lowongan.setTanggalTutup(tanggalTutup);

            if (lowonganEdit == null) {
                lowonganService.tambahLowongan(lowongan);
            } else {
                lowonganService.ubahLowongan(lowongan);
            }

            berhasilDisimpan = true;

            JOptionPane.showMessageDialog(
                    this,
                    "Data lowongan berhasil disimpan."
            );

            dispose();

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Kuota dan tunjangan harus berupa angka.");
        } catch (DateTimeParseException e) {
            JOptionPane.showMessageDialog(this, "Format tanggal harus YYYY-MM-DD.");
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Gagal menyimpan data: " + e.getMessage(),
                    "Kesalahan Database",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }//GEN-LAST:event_btnSimpanActionPerformed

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

        /* Create and display the dialog */
        java.awt.EventQueue.invokeLater(new Runnable() {
            @Override
            public void run() {
                LowonganForm dialog = new LowonganForm(new javax.swing.JFrame(), true);
                dialog.addWindowListener(new java.awt.event.WindowAdapter() {
                    @Override
                    public void windowClosing(java.awt.event.WindowEvent e) {
                        System.exit(0);
                    }
                });
                dialog.setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBatal;
    private javax.swing.JButton btnSimpan;
    private javax.swing.JComboBox<String> cmbMitra;
    private javax.swing.JComboBox<String> cmbPeriode;
    private javax.swing.JComboBox<String> cmbStatus;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JLabel lblJudulForm;
    private javax.swing.JTextArea txtDeskripsi;
    private javax.swing.JTextField txtJudul;
    private javax.swing.JTextField txtKuota;
    private javax.swing.JTextField txtLokasi;
    private javax.swing.JTextArea txtPersyaratan;
    private javax.swing.JTextField txtTanggalBuka;
    private javax.swing.JTextField txtTanggalTutup;
    private javax.swing.JTextField txtTunjangan;
    // End of variables declaration//GEN-END:variables
}
