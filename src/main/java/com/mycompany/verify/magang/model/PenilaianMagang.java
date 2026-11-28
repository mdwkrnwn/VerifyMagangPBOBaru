package com.mycompany.verify.magang.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;


public class PenilaianMagang {

  
    public static final BigDecimal BOBOT_MITRA = new BigDecimal("0.40");
    public static final BigDecimal BOBOT_DOSEN = new BigDecimal("0.60");
    
    private int id;
    private int penempatanId;
    private int dosenId;
    
    private BigDecimal nilaiMitra;
    private BigDecimal nilaiDosen;
    private BigDecimal nilaiAkhir;
    private String catatan;
    private LocalDate tanggalPenilaian;
    private String namaMahasiswa;
    private String namaDosen;

    public PenilaianMagang() {
    }

    public PenilaianMagang(int id, int penempatanId, int dosenId, BigDecimal nilaiMitra,
            BigDecimal nilaiDosen, BigDecimal nilaiAkhir, String catatan, LocalDate tanggalPenilaian) {
        this.id = id;
        this.penempatanId = penempatanId;
        this.dosenId = dosenId;
        this.nilaiMitra = nilaiMitra;
        this.nilaiDosen = nilaiDosen;
        this.nilaiAkhir = nilaiAkhir;
        this.catatan = catatan;
        this.tanggalPenilaian = tanggalPenilaian;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getPenempatanId() {
        return penempatanId;
    }

    public void setPenempatanId(int penempatanId) {
        this.penempatanId = penempatanId;
    }

    public int getDosenId() {
        return dosenId;
    }

    public void setDosenId(int dosenId) {
        this.dosenId = dosenId;
    }

    public BigDecimal getNilaiMitra() {
        return nilaiMitra;
    }

    public void setNilaiMitra(BigDecimal nilaiMitra) {
        this.nilaiMitra = nilaiMitra;
    }

    public BigDecimal getNilaiDosen() {
        return nilaiDosen;
    }

    public void setNilaiDosen(BigDecimal nilaiDosen) {
        this.nilaiDosen = nilaiDosen;
    }

    public BigDecimal getNilaiAkhir() {
        return nilaiAkhir;
    }

    public void setNilaiAkhir(BigDecimal nilaiAkhir) {
        this.nilaiAkhir = nilaiAkhir;
    }

    public String getCatatan() {
        return catatan;
    }

    public void setCatatan(String catatan) {
        this.catatan = catatan;
    }

    public LocalDate getTanggalPenilaian() {
        return tanggalPenilaian;
    }

    public void setTanggalPenilaian(LocalDate tanggalPenilaian) {
        this.tanggalPenilaian = tanggalPenilaian;
    }

    public String getNamaMahasiswa() {
        return namaMahasiswa;
    }

    public void setNamaMahasiswa(String namaMahasiswa) {
        this.namaMahasiswa = namaMahasiswa;
    }

    public String getNamaDosen() {
        return namaDosen;
    }

    public void setNamaDosen(String namaDosen) {
        this.namaDosen = namaDosen;
    }

    public BigDecimal hitungNilaiAkhir() {
        if (nilaiMitra == null || nilaiDosen == null) {
            return null;
        }
        this.nilaiAkhir = nilaiMitra.multiply(BOBOT_MITRA)
                .add(nilaiDosen.multiply(BOBOT_DOSEN))
                .setScale(2, RoundingMode.HALF_UP);
        return this.nilaiAkhir;
    }


    public String getHurufMutu() {
        if (nilaiAkhir == null) {
            return null;
        }
        double n = nilaiAkhir.doubleValue();
        if (n >= 85) {
            return "A";
        } else if (n >= 75) {
            return "B";
        } else if (n >= 65) {
            return "C";
        } else if (n >= 50) {
            return "D";
        }
        return "E";
    }

    @Override
    public String toString() {
        return "PenilaianMagang{id=" + id + ", penempatanId=" + penempatanId
                + ", nilaiAkhir=" + nilaiAkhir + '}';
    }
}
