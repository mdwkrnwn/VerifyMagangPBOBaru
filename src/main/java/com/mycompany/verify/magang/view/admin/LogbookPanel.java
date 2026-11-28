/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package com.mycompany.verify.magang.view.admin;

import com.mycompany.verify.magang.model.LogbookHarian;
import com.mycompany.verify.magang.service.LogbookService;

import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

import javax.swing.RowFilter;
import javax.swing.table.TableRowSorter;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.util.ArrayList;

/**
 *
 * @author User
 */
public class LogbookPanel extends javax.swing.JPanel {

    private final LogbookService logbookService = new LogbookService();
    private TableRowSorter<DefaultTableModel> sorter;

    private final DefaultTableModel modelLogbook
            = new DefaultTableModel(
                    new Object[]{
                        "Tanggal",
                        "Mahasiswa",
                        "Jam",
                        "Kegiatan",
                        "Kendala",
                        "Status",
                        "ID"
                    }, 0
            ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }

    };

    /**
     * Creates new form MhsPanel
     */
    public LogbookPanel() {
        initComponents();

        tblLogbook.setModel(modelLogbook);

        sorter = new TableRowSorter<>(modelLogbook);
        tblLogbook.setRowSorter(sorter);

        cmbStatus.setModel(new javax.swing.DefaultComboBoxModel<>(
                new String[]{
                    "Semua Status",
                    "MENUNGGU",
                    "DIVERIFIKASI",
                    "REVISI"
                }
        ));

        txtCari.setText("");
        txtCari.setToolTipText(
                "Cari nama mahasiswa, tanggal, kegiatan, atau kendala..."
        );

        // Pencarian real-time
        txtCari.getDocument().addDocumentListener(
                new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                terapkanFilter();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                terapkanFilter();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                terapkanFilter();
            }
        }
        );

        // Filter status
        cmbStatus.addActionListener(e -> terapkanFilter());

        muatDataLogbook();
        javax.swing.table.TableColumn kolomId
                = tblLogbook.getColumnModel().getColumn(6);

        kolomId.setMinWidth(0);
        kolomId.setMaxWidth(0);
        kolomId.setPreferredWidth(0);
    }

    private void terapkanFilter() {

        String keyword = txtCari.getText().trim();
        String status = cmbStatus.getSelectedItem().toString();

        java.util.List<RowFilter<Object, Object>> filters
                = new ArrayList<>();

        if (!keyword.isEmpty()) {
            filters.add(
                    RowFilter.regexFilter(
                            "(?i)" + java.util.regex.Pattern.quote(keyword)
                    )
            );
        }

        // Filter status
        if (!status.equals("Semua Status")) {
            filters.add(
                    RowFilter.regexFilter(
                            "^" + status + "$",
                            5
                    )
            );
        }

        if (filters.isEmpty()) {
            sorter.setRowFilter(null);
        } else {
            sorter.setRowFilter(RowFilter.andFilter(filters));
        }
    }

    private void muatDataLogbook() {
        try {
            List<LogbookHarian> daftar
                    = logbookService.daftarSemua();

            modelLogbook.setRowCount(0);

            DateTimeFormatter formatJam
                    = DateTimeFormatter.ofPattern("HH:mm");

            for (LogbookHarian lb : daftar) {

                String jam = "-";

                if (lb.getJamMulai() != null
                        && lb.getJamSelesai() != null) {

                    jam = lb.getJamMulai().format(formatJam)
                            + " - "
                            + lb.getJamSelesai().format(formatJam);

                } else if (lb.getJamMulai() != null) {
                    jam = lb.getJamMulai().format(formatJam);

                } else if (lb.getJamSelesai() != null) {
                    jam = lb.getJamSelesai().format(formatJam);
                }

                modelLogbook.addRow(new Object[]{
                    lb.getTanggal(),
                    lb.getNamaMahasiswa(),
                    jam,
                    lb.getKegiatan(),
                    lb.getKendala(),
                    lb.getStatusVerifikasi(),
                    lb.getId()
                });
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Gagal memuat data logbook: " + e.getMessage(),
                    "Kesalahan Database",
                    JOptionPane.ERROR_MESSAGE
            );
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

        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jPanel1 = new javax.swing.JPanel();
        txtCari = new javax.swing.JTextField();
        btnVerifikasi = new javax.swing.JButton();
        btnRevisi = new javax.swing.JButton();
        btnHapus = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblLogbook = new javax.swing.JTable();
        cmbStatus = new javax.swing.JComboBox<>();

        setBackground(new java.awt.Color(245, 247, 250));
        setPreferredSize(new java.awt.Dimension(696, 231));

        jLabel1.setFont(new java.awt.Font("Poppins", 1, 18)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(15, 30, 61));
        jLabel1.setText("Logbook Magang");

        jLabel2.setForeground(new java.awt.Color(99, 115, 158));
        jLabel2.setText("Pantau catatan harian mahasiswa dan verifikasinya");

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));

        txtCari.setText("Cari data.....");
        txtCari.addActionListener(this::txtCariActionPerformed);

        btnVerifikasi.setText("Verifikasi");
        btnVerifikasi.addActionListener(this::btnVerifikasiActionPerformed);

        btnRevisi.setText("Minta Revisi");
        btnRevisi.addActionListener(this::btnRevisiActionPerformed);

        btnHapus.setText("Hapus");
        btnHapus.addActionListener(this::btnHapusActionPerformed);

        tblLogbook.setBackground(new java.awt.Color(255, 255, 255));
        tblLogbook.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null}
            },
            new String [] {
                "Tanggal", "Mahasiswa", "Jam", "Kegiatan", "Kendala", "Status"
            }
        ));
        tblLogbook.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblLogbookMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(tblLogbook);
        if (tblLogbook.getColumnModel().getColumnCount() > 0) {
            tblLogbook.getColumnModel().getColumn(0).setResizable(false);
            tblLogbook.getColumnModel().getColumn(1).setResizable(false);
            tblLogbook.getColumnModel().getColumn(2).setResizable(false);
            tblLogbook.getColumnModel().getColumn(3).setResizable(false);
            tblLogbook.getColumnModel().getColumn(4).setResizable(false);
            tblLogbook.getColumnModel().getColumn(5).setResizable(false);
        }

        cmbStatus.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        cmbStatus.addActionListener(this::cmbStatusActionPerformed);

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(txtCari)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(cmbStatus, javax.swing.GroupLayout.PREFERRED_SIZE, 141, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(285, 285, 285)
                        .addComponent(btnVerifikasi, javax.swing.GroupLayout.PREFERRED_SIZE, 86, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnRevisi)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnHapus))
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 875, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(19, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(txtCari)
                    .addComponent(btnRevisi, javax.swing.GroupLayout.DEFAULT_SIZE, 33, Short.MAX_VALUE)
                    .addComponent(btnVerifikasi, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(btnHapus, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(cmbStatus))
                .addGap(18, 18, 18)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 537, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(25, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(21, 21, 21)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel1)
                    .addComponent(jLabel2))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(11, 11, 11)
                .addComponent(jLabel1)
                .addGap(4, 4, 4)
                .addComponent(jLabel2)
                .addGap(18, 18, 18)
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void txtCariActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtCariActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtCariActionPerformed

    private void cmbStatusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbStatusActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbStatusActionPerformed

    private void btnVerifikasiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnVerifikasiActionPerformed
        // TODO add your handling code here:
        int selectedRow = tblLogbook.getSelectedRow();

        // Pastikan ada baris yang dipilih
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Pilih logbook yang ingin diverifikasi terlebih dahulu.",
                    "Peringatan",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        // Konversi indeks tampilan ke indeks model
        int modelRow = tblLogbook.convertRowIndexToModel(selectedRow);

        // Ambil ID dari kolom tersembunyi
        int logbookId = (int) modelLogbook.getValueAt(modelRow, 6);

        // Ambil status logbook
        String status = modelLogbook.getValueAt(modelRow, 5).toString();

        if (!LogbookHarian.STATUS_MENUNGGU.equalsIgnoreCase(status)) {
            JOptionPane.showMessageDialog(
                    this,
                    "Hanya logbook dengan status MENUNGGU yang dapat diverifikasi.",
                    "Peringatan",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        int konfirmasi = JOptionPane.showConfirmDialog(
                this,
                "Apakah kamu yakin ingin memverifikasi logbook ini?",
                "Konfirmasi Verifikasi",
                JOptionPane.YES_NO_OPTION
        );

        if (konfirmasi != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            boolean berhasil = logbookService.verifikasi(logbookId, null);

            if (berhasil) {
                JOptionPane.showMessageDialog(
                        this,
                        "Logbook berhasil diverifikasi.",
                        "Berhasil",
                        JOptionPane.INFORMATION_MESSAGE
                );

                muatDataLogbook();
            } else {
                JOptionPane.showMessageDialog(
                        this,
                        "Logbook gagal diverifikasi.",
                        "Gagal",
                        JOptionPane.ERROR_MESSAGE
                );
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Terjadi kesalahan database: " + e.getMessage(),
                    "Kesalahan",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }//GEN-LAST:event_btnVerifikasiActionPerformed

    private void btnRevisiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRevisiActionPerformed
        // TODO add your handling code here:
        int selectedRow = tblLogbook.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Pilih logbook yang ingin direvisi terlebih dahulu.",
                    "Peringatan",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        // Konversi indeks tampilan ke indeks model
        int modelRow = tblLogbook.convertRowIndexToModel(selectedRow);

        // Ambil ID dan status
        int logbookId = (int) modelLogbook.getValueAt(modelRow, 6);
        String status = modelLogbook.getValueAt(modelRow, 5).toString();

        if (!LogbookHarian.STATUS_MENUNGGU.equalsIgnoreCase(status)) {
            JOptionPane.showMessageDialog(
                    this,
                    "Hanya logbook berstatus MENUNGGU yang dapat diminta revisi.",
                    "Peringatan",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        // Input catatan revisi
        String catatan = JOptionPane.showInputDialog(
                this,
                "Masukkan catatan revisi untuk mahasiswa:",
                "Minta Revisi Logbook",
                JOptionPane.QUESTION_MESSAGE
        );

        // Jika Admin menekan Cancel
        if (catatan == null) {
            return;
        }

        // Validasi catatan
        if (catatan.isBlank()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Catatan revisi wajib diisi.",
                    "Peringatan",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        int konfirmasi = JOptionPane.showConfirmDialog(
                this,
                "Yakin ingin meminta revisi logbook ini?",
                "Konfirmasi Revisi",
                JOptionPane.YES_NO_OPTION
        );

        if (konfirmasi != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            boolean berhasil = logbookService.mintaRevisi(
                    logbookId,
                    catatan.trim()
            );

            if (berhasil) {
                JOptionPane.showMessageDialog(
                        this,
                        "Permintaan revisi berhasil dikirim.",
                        "Berhasil",
                        JOptionPane.INFORMATION_MESSAGE
                );

                muatDataLogbook();

            } else {
                JOptionPane.showMessageDialog(
                        this,
                        "Gagal mengirim permintaan revisi.",
                        "Gagal",
                        JOptionPane.ERROR_MESSAGE
                );
            }

        } catch (SQLException | IllegalStateException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Gagal meminta revisi: " + e.getMessage(),
                    "Kesalahan",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }//GEN-LAST:event_btnRevisiActionPerformed

    private void btnHapusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHapusActionPerformed
        // TODO add your handling code here:
        int selectedRow = tblLogbook.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Pilih logbook yang ingin dihapus terlebih dahulu.",
                    "Peringatan",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        // Konversi indeks tampilan ke indeks model
        int modelRow = tblLogbook.convertRowIndexToModel(selectedRow);

        // Ambil ID dan status logbook
        int logbookId = (int) modelLogbook.getValueAt(modelRow, 6);
        String status = modelLogbook.getValueAt(modelRow, 5).toString();

        if (LogbookHarian.STATUS_DIVERIFIKASI.equalsIgnoreCase(status)) {
            JOptionPane.showMessageDialog(
                    this,
                    "Logbook yang sudah diverifikasi tidak dapat dihapus.",
                    "Peringatan",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        int konfirmasi = JOptionPane.showConfirmDialog(
                this,
                "Apakah kamu yakin ingin menghapus logbook ini?",
                "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (konfirmasi != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            boolean berhasil = logbookService.hapusLogbook(logbookId);

            if (berhasil) {
                JOptionPane.showMessageDialog(
                        this,
                        "Logbook berhasil dihapus.",
                        "Berhasil",
                        JOptionPane.INFORMATION_MESSAGE
                );

                muatDataLogbook();

            } else {
                JOptionPane.showMessageDialog(
                        this,
                        "Logbook gagal dihapus.",
                        "Gagal",
                        JOptionPane.ERROR_MESSAGE
                );
            }

        } catch (SQLException | IllegalStateException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Gagal menghapus logbook: " + e.getMessage(),
                    "Kesalahan",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }//GEN-LAST:event_btnHapusActionPerformed

    private void tblLogbookMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblLogbookMouseClicked
        // TODO add your handling code here:
    }//GEN-LAST:event_tblLogbookMouseClicked


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnHapus;
    private javax.swing.JButton btnRevisi;
    private javax.swing.JButton btnVerifikasi;
    private javax.swing.JComboBox<String> cmbStatus;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable tblLogbook;
    private javax.swing.JTextField txtCari;
    // End of variables declaration//GEN-END:variables
}
