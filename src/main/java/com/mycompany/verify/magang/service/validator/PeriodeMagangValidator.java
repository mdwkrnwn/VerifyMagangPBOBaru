
package com.mycompany.verify.magang.service.validator;

import com.mycompany.verify.magang.model.PeriodeMagang;

/**
 * Bertanggung jawab melakukan validasi data periode magang.
 */
public class PeriodeMagangValidator {

    public void validasi(PeriodeMagang periode) {

        if (periode == null) {
            throw new IllegalArgumentException(
                "Data periode tidak boleh kosong."
            );
        }

        if (periode.getNama() == null
                || periode.getNama().isBlank()) {
            throw new IllegalArgumentException(
                "Nama periode wajib diisi."
            );
        }

        if (periode.getTanggalMulai() != null
                && periode.getTanggalSelesai() != null
                && periode.getTanggalSelesai()
                    .isBefore(periode.getTanggalMulai())) {
            throw new IllegalArgumentException(
                "Tanggal selesai tidak boleh sebelum tanggal mulai."
            );
        }
    }
}
