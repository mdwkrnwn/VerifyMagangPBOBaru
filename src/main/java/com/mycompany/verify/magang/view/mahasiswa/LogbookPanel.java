/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package com.mycompany.verify.magang.view.mahasiswa;

import com.mycompany.verify.magang.model.LogbookHarian;
import com.mycompany.verify.magang.service.LogbookService;
import java.awt.Color;

import com.mycompany.verify.magang.model.PenempatanMagang;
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

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import javax.swing.JTextField;
import javax.swing.JTextArea;
import javax.swing.JScrollPane;
import javax.swing.JPanel;
import javax.swing.JLabel;
import com.mycompany.verify.magang.app.SessionManager;
import com.mycompany.verify.magang.dao.PenempatanDAO;
import java.sql.SQLException;
import javax.swing.JOptionPane;

/**
 *
 * @author User
 */
public class LogbookPanel extends javax.swing.JPanel {

    private final int mahasiswaId;
    private final int penempatanId;
    private final LogbookService logbookService = new LogbookService();
    private TableRowSorter<DefaultTableModel> sorter;
    private final DefaultTableModel modelLogbook
            = new DefaultTableModel(
                    new Object[]{
                        "Tanggal",
                        "Jam",
                        "Kegiatan",
                        "Kendala",
                        "Status",
                        "Catatan Dosen",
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
        this(
                SessionManager.getMahasiswaId(),
                ambilPenempatanAktif(SessionManager.getMahasiswaId())
        );
    }

    public LogbookPanel(int mahasiswaId) {
        this(
                mahasiswaId,
                ambilPenempatanAktif(mahasiswaId)
        );
    }

    private void nonaktifkanFormLogbook() {
        btnTmbhLogbook.setEnabled(false);
        btnUbah.setEnabled(false);
        btnHapus.setEnabled(false);
    }

    private static int ambilPenempatanAktif(int mahasiswaId) {
        try {
            return new PenempatanDAO()
                    .findAktifByMahasiswa(mahasiswaId)
                    .map(PenempatanMagang::getId)
                    .orElse(0);
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Gagal mengambil penempatan aktif mahasiswa.", e
            );
        }
    }

    public LogbookPanel(int mahasiswaId, int penempatanId) {
        this.mahasiswaId = mahasiswaId;
        this.penempatanId = penempatanId;
        initComponents();
        tblLogbook.setModel(modelLogbook);

        sorter = new TableRowSorter<>(modelLogbook);
        tblLogbook.setRowSorter(sorter);

        // Sembunyikan kolom ID
        javax.swing.table.TableColumn kolomId
                = tblLogbook.getColumnModel().getColumn(6);

        kolomId.setMinWidth(0);
        kolomId.setMaxWidth(0);
        kolomId.setPreferredWidth(0);

        // Pilihan status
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
                "Cari tanggal, kegiatan, kendala, atau catatan dosen..."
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
        // Nonaktifkan tombol jika belum memiliki penempatan aktif
        if (penempatanId <= 0) {
            nonaktifkanFormLogbook();
        }

        // Tetap tampilkan riwayat logbook
        muatDataLogbook();
    }

    private void terapkanFilter() {

        String keyword = txtCari.getText().trim();
        String status = cmbStatus.getSelectedItem().toString();

        java.util.List<RowFilter<Object, Object>> filters
                = new ArrayList<>();

        // Pencarian seluruh kolom yang terlihat
        if (!keyword.isEmpty()) {
            filters.add(
                    RowFilter.regexFilter(
                            "(?i)" + java.util.regex.Pattern.quote(keyword),
                            0, 1, 2, 3, 4, 5
                    )
            );
        }

        // Filter status
        if (!status.equals("Semua Status")) {
            filters.add(
                    RowFilter.regexFilter(
                            "^" + status + "$",
                            4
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
                    = logbookService.daftarByMahasiswa(mahasiswaId);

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
                    jam,
                    lb.getKegiatan(),
                    lb.getKendala(),
                    lb.getStatusVerifikasi(),
                    lb.getCatatanDosen(),
                    lb.getId()
                });
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Gagal memuat logbook: " + e.getMessage(),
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
        btnTmbhLogbook = new javax.swing.JButton();
        btnUbah = new javax.swing.JButton();
        btnHapus = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblLogbook = new javax.swing.JTable();
        cmbStatus = new javax.swing.JComboBox<>();

        setBackground(new java.awt.Color(245, 247, 250));
        setPreferredSize(new java.awt.Dimension(696, 231));

        jLabel1.setFont(new java.awt.Font("Poppins", 1, 18)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(15, 30, 61));
        jLabel1.setText("Logbook Saya");

        jLabel2.setForeground(new java.awt.Color(99, 115, 158));
        jLabel2.setText("Catatan kegiatan magang harian Anda");

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));

        txtCari.setText("Cari data.....");
        txtCari.addActionListener(this::txtCariActionPerformed);

        btnTmbhLogbook.setText("Tambah Logbook");
        btnTmbhLogbook.addActionListener(this::btnTmbhLogbookActionPerformed);

        btnUbah.setText("Ubah");
        btnUbah.addActionListener(this::btnUbahActionPerformed);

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
                "Tanggal", "Jam", "Kegiatan", "Kendala", "Status", "Catatan Dosen"
            }
        ));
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
                        .addGap(232, 232, 232)
                        .addComponent(btnTmbhLogbook, javax.swing.GroupLayout.PREFERRED_SIZE, 139, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnUbah)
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
                    .addComponent(btnUbah, javax.swing.GroupLayout.DEFAULT_SIZE, 33, Short.MAX_VALUE)
                    .addComponent(btnTmbhLogbook, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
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

    private void btnTmbhLogbookActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTmbhLogbookActionPerformed
        // TODO add your handling code here:
        FormLogbook form = new FormLogbook(
                mahasiswaId,
                penempatanId,
                this::muatDataLogbook
        );

        form.setLocationRelativeTo(this);
        form.setVisible(true);
    }//GEN-LAST:event_btnTmbhLogbookActionPerformed

    private void btnUbahActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUbahActionPerformed
        // TODO add your handling code here:
        int selectedRow = tblLogbook.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Pilih logbook yang ingin diubah.",
                    "Peringatan",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        int modelRow = tblLogbook.convertRowIndexToModel(selectedRow);

        String status = tblLogbook.getModel()
                .getValueAt(modelRow, 4).toString();

        if ("DIVERIFIKASI".equalsIgnoreCase(status)) {
            JOptionPane.showMessageDialog(
                    this,
                    "Logbook yang sudah diverifikasi tidak dapat diubah."
            );
            return;
        }

        int logbookId = Integer.parseInt(
                tblLogbook.getModel().getValueAt(modelRow, 6).toString()
        );

        FormLogbook form = new FormLogbook(
                mahasiswaId,
                penempatanId,
                logbookId,
                this::muatDataLogbook
        );

        form.setLocationRelativeTo(this);
        form.setVisible(true);
    }//GEN-LAST:event_btnUbahActionPerformed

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

        int modelRow = tblLogbook.convertRowIndexToModel(selectedRow);
        int logbookId = Integer.parseInt(
                tblLogbook.getModel().getValueAt(modelRow, 6).toString()
        );

        String status = tblLogbook.getModel()
                .getValueAt(modelRow, 4).toString();

        if ("DIVERIFIKASI".equalsIgnoreCase(status)) {
            JOptionPane.showMessageDialog(
                    this,
                    "Logbook yang sudah diverifikasi tidak dapat dihapus.",
                    "Tidak Diizinkan",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        int konfirmasi = JOptionPane.showConfirmDialog(
                this,
                "Apakah Anda yakin ingin menghapus logbook ini?",
                "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION
        );

        if (konfirmasi == JOptionPane.YES_OPTION) {
            try {
                logbookService.hapusLogbook(logbookId);
                JOptionPane.showMessageDialog(this, "Logbook berhasil dihapus.");
                muatDataLogbook();
            } catch (SQLException | IllegalStateException e) {
                JOptionPane.showMessageDialog(
                        this,
                        e.getMessage(),
                        "Gagal Menghapus",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        }
    }//GEN-LAST:event_btnHapusActionPerformed

    private void cmbStatusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmbStatusActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cmbStatusActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnHapus;
    private javax.swing.JButton btnTmbhLogbook;
    private javax.swing.JButton btnUbah;
    private javax.swing.JComboBox<String> cmbStatus;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable tblLogbook;
    private javax.swing.JTextField txtCari;
    // End of variables declaration//GEN-END:variables
}
