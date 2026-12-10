package com.mycompany.verify.magang.service;

import com.mycompany.verify.magang.dao.PeriodeMagangDAO;
import com.mycompany.verify.magang.model.PeriodeMagang;
import com.mycompany.verify.magang.service.validator.PeriodeMagangValidator;
import com.mycompany.verify.magang.repository.PeriodeMagangRepository;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Bertanggung jawab terhadap logika bisnis periode magang.
 */
public class PeriodeMagangService {

    private final PeriodeMagangRepository periodeDAO;
    private final PeriodeMagangValidator validator;

    public PeriodeMagangService() {
        this(
                new PeriodeMagangDAO(),
                new PeriodeMagangValidator()
        );
    }

    public PeriodeMagangService(
            PeriodeMagangRepository periodeDAO,
            PeriodeMagangValidator validator) {

        this.periodeDAO = periodeDAO;
        this.validator = validator;
    }

    public int tambahPeriode(PeriodeMagang periode)
            throws SQLException {

        validator.validasi(periode);

        return periodeDAO.insert(periode);
    }

    public boolean ubahPeriode(PeriodeMagang periode)
            throws SQLException {

        validator.validasi(periode);

        return periodeDAO.update(periode);
    }

    public boolean hapusPeriode(int periodeId)
            throws SQLException {

        return periodeDAO.delete(periodeId);
    }

    public List<PeriodeMagang> daftarSemua()
            throws SQLException {

        return periodeDAO.findAll();
    }

    public Optional<PeriodeMagang> periodeAktif()
            throws SQLException {

        return periodeDAO.findAktif();
    }

    public boolean aktifkan(int periodeId)
            throws SQLException {

        return periodeDAO.aktifkan(periodeId);
    }

    public Optional<PeriodeMagang> detail(int periodeId)
            throws SQLException {

        return periodeDAO.findById(periodeId);
    }
}
