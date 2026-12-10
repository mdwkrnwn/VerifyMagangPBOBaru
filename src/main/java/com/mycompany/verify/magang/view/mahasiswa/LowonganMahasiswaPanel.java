/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package com.mycompany.verify.magang.view.mahasiswa;

import com.mycompany.verify.magang.model.LowonganMagang;
import com.mycompany.verify.magang.service.LowonganService;
import com.mycompany.verify.magang.model.PeriodeMagang;
import com.mycompany.verify.magang.service.PeriodeMagangService;

import java.util.ArrayList;
import java.sql.SQLException;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import com.mycompany.verify.magang.app.SessionManager;

/**
 *
 * @author Valencza
 */
public class LowonganMahasiswaPanel extends javax.swing.JPanel {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(LowonganMahasiswaPanel.class.getName());

    private final LowonganService lowonganService = new LowonganService();
    private final PeriodeMagangService periodeService = new PeriodeMagangService();

    private List<PeriodeMagang> daftarPeriode = new ArrayList<>();
    private boolean sedangMemuatFilter = false;

    /**
     * Creates new form LowonganMahasiswaPanel
     */
    public LowonganMahasiswaPanel() {
        initComponents();
        aturTabel();
        muatFilterPeriode();
        terapkanFilter();
    }

    private void aturTabel() {
        DefaultTableModel model = new DefaultTableModel(
                new Object[]{
                    "ID", "No", "Posisi", "Mitra", "Lokasi",
                    "Kuota", "Tanggal Tutup", "Status"
                }, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tblLowongan.setModel(model);

        // Sembunyikan kolom ID
        tblLowongan.getColumnModel().getColumn(0).setMinWidth(0);
        tblLowongan.getColumnModel().getColumn(0).setMaxWidth(0);
        tblLowongan.getColumnModel().getColumn(0).setWidth(0);
    }

    private void muatDataLowongan(String keyword) {
        txtCari.setText(keyword == null ? "" : keyword);
        terapkanFilter();
    }

    private void muatFilterPeriode() {
        sedangMemuatFilter = true;

        try {
            daftarPeriode = periodeService.daftarSemua();

            cmbPeriode.removeAllItems();
            cmbPeriode.addItem("Semua Periode");

            for (PeriodeMagang periode : daftarPeriode) {
                cmbPeriode.addItem(periode.getNama());
            }

            cmbFilter.removeAllItems();
            cmbFilter.addItem("Semua Status");
            cmbFilter.addItem("BUKA");
            cmbFilter.addItem("TUTUP");

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Gagal memuat filter periode: " + e.getMessage(),
                    "Kesalahan",
                    JOptionPane.ERROR_MESSAGE
            );
        } finally {
            sedangMemuatFilter = false;
        }
    }

    private void terapkanFilter() {
        if (sedangMemuatFilter) {
            return;
        }

        try {
            String keyword = txtCari.getText().trim();

            List<LowonganMagang> daftar
                    = lowonganService.cariLowongan(keyword);

            int indexPeriode = cmbPeriode.getSelectedIndex();
            String status = (String) cmbFilter.getSelectedItem();

            List<LowonganMagang> hasil = new ArrayList<>();

            for (LowonganMagang lowongan : daftar) {

                // Filter periode
                if (indexPeriode > 0) {
                    int periodeId = daftarPeriode
                            .get(indexPeriode - 1)
                            .getId();

                    if (lowongan.getPeriodeId() == null
                            || lowongan.getPeriodeId() != periodeId) {
                        continue;
                    }
                }

                // Filter status
                if (status != null
                        && !status.equals("Semua Status")
                        && !status.equalsIgnoreCase(lowongan.getStatus())) {
                    continue;
                }

                hasil.add(lowongan);
            }

            tampilkanDataLowongan(hasil);

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Gagal menerapkan filter: " + e.getMessage(),
                    "Kesalahan",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void tampilkanDataLowongan(List<LowonganMagang> daftar) {
        DefaultTableModel model
                = (DefaultTableModel) tblLowongan.getModel();

        model.setRowCount(0);

        int no = 1;

        for (LowonganMagang lowongan : daftar) {
            model.addRow(new Object[]{
                lowongan.getId(),
                no++,
                lowongan.getJudul(),
                lowongan.getNamaMitra(),
                lowongan.getLokasi(),
                lowongan.getKuota(),
                lowongan.getTanggalTutup(),
                lowongan.getStatus()
            });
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

        jLabel3 = new javax.swing.JLabel();
        txtCari = new javax.swing.JTextField();
        btnCari = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblLowongan = new javax.swing.JTable();
        cmbPeriode = new javax.swing.JComboBox<>();
        cmbFilter = new javax.swing.JComboBox<>();
        btnRefresh = new javax.swing.JButton();
        btnDetail = new javax.swing.JButton();
        lblJudul = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();

        jLabel3.setText("Cari Lowongan");

        btnCari.setText("Cari");
        btnCari.addActionListener(this::btnCariActionPerformed);

        tblLowongan.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null}
            },
            new String [] {
                "No", "Posisi", "Mitra", "Lokasi", "Kuota", "Tanggal Tutup", "Status"
            }
        ));
        jScrollPane1.setViewportView(tblLowongan);

        cmbPeriode.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        cmbPeriode.addActionListener(this::cmbPeriodeActionPerformed);

        cmbFilter.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        cmbFilter.addActionListener(this::cmbFilterActionPerformed);

        btnRefresh.setText("Refresh");
        btnRefresh.addActionListener(this::btnRefreshActionPerformed);

        btnDetail.setText("Detail");
        btnDetail.addActionListener(this::btnDetailActionPerformed);

        lblJudul.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblJudul.setText("Lowongan Magang");

        jLabel2.setText("Daftar Lowongan Magang yang Tersedia");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(148, 148, 148)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel2)
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                                .addComponent(lblJudul)
                                .addGap(58, 58, 58)))
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 548, Short.MAX_VALUE))
                    .addGroup(layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jLabel3)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtCari)
                        .addGap(18, 18, 18)
                        .addComponent(btnCari))
                    .addGroup(layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(cmbPeriode, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(cmbFilter, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnDetail))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(btnRefresh)))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblJudul)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel2)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3)
                    .addComponent(txtCari, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnCari))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(cmbPeriode, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cmbFilter, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnDetail))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnRefresh)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 275, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap())
        );
    }// </editor-fold>//GEN-END:initComponents

    private void btnCariActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCariActionPerformed
        terapkanFilter();
    }//GEN-LAST:event_btnCariActionPerformed

    private void btnRefreshActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRefreshActionPerformed
        sedangMemuatFilter = true;

        txtCari.setText("");
        cmbPeriode.setSelectedIndex(0);
        cmbFilter.setSelectedIndex(0);

        sedangMemuatFilter = false;

        terapkanFilter();
    }//GEN-LAST:event_btnRefreshActionPerformed

    private void btnDetailActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnDetailActionPerformed
        int selectedRow = tblLowongan.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Pilih lowongan terlebih dahulu.",
                    "Informasi",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        try {
            int modelRow = tblLowongan.convertRowIndexToModel(selectedRow);

            int id = Integer.parseInt(
                    tblLowongan.getModel().getValueAt(modelRow, 0).toString()
            );

            LowonganMagang lowongan = lowonganService.detailLowongan(id)
                    .orElseThrow(()
                            -> new IllegalArgumentException("Lowongan tidak ditemukan.")
                    );

            String detail = "POSISI MAGANG\n"
                    + lowongan.getJudul() + "\n\n"
                    + "MITRA: " + lowongan.getNamaMitra() + "\n"
                    + "LOKASI: " + lowongan.getLokasi() + "\n"
                    + "KUOTA: " + lowongan.getKuota() + "\n"
                    + "TUNJANGAN: " + lowongan.getTunjangan() + "\n"
                    + "STATUS: " + lowongan.getStatus() + "\n"
                    + "TANGGAL BUKA: " + lowongan.getTanggalBuka() + "\n"
                    + "TANGGAL TUTUP: " + lowongan.getTanggalTutup() + "\n\n"
                    + "DESKRIPSI:\n" + lowongan.getDeskripsi() + "\n\n"
                    + "PERSYARATAN:\n" + lowongan.getPersyaratan();

            JOptionPane.showMessageDialog(
                    this,
                    detail,
                    "Detail Lowongan Magang",
                    JOptionPane.INFORMATION_MESSAGE
            );

        } catch (SQLException | IllegalArgumentException e) {
            JOptionPane.showMessageDialog(
                    this,
                    e.getMessage(),
                    "Kesalahan",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }//GEN-LAST:event_btnDetailActionPerformed

    private void cmbPeriodeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbPeriodeActionPerformed
        terapkanFilter();
    }//GEN-LAST:event_cmbPeriodeActionPerformed

    private void cmbFilterActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbFilterActionPerformed
        terapkanFilter();
    }//GEN-LAST:event_cmbFilterActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCari;
    private javax.swing.JButton btnDetail;
    private javax.swing.JButton btnRefresh;
    private javax.swing.JComboBox<String> cmbFilter;
    private javax.swing.JComboBox<String> cmbPeriode;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblJudul;
    private javax.swing.JTable tblLowongan;
    private javax.swing.JTextField txtCari;
    // End of variables declaration//GEN-END:variables
}
