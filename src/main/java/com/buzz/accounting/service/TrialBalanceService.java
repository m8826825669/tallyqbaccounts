package com.buzz.accounting.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;

import com.buzz.accounting.dto.PeriodTrialBalanceRow;
import com.buzz.accounting.dto.TrialBalanceRow;
import com.buzz.accounting.ledger.repository.LedgerRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TrialBalanceService {

    private final LedgerRepository ledgerRepository;

    public List<TrialBalanceRow> generate(Long companyId) {

        List<TrialBalanceRow> rows =
                ledgerRepository.getTrialBalance(companyId);

        BigDecimal totalDebit = BigDecimal.ZERO;
        BigDecimal totalCredit = BigDecimal.ZERO;

        for (TrialBalanceRow row : rows) {
            totalDebit = totalDebit.add(row.getDebit());
            totalCredit = totalCredit.add(row.getCredit());
        }

        if (totalDebit.compareTo(totalCredit) != 0) {
            throw new RuntimeException(
                    "Trial Balance mismatch! Debit and Credit are not equal."
            );
        }

        return rows;
    }
    
    public List<PeriodTrialBalanceRow> generatePeriodTrialBalance(
            Long companyId,
            LocalDate fromDate,
            LocalDate toDate) {

        List<PeriodTrialBalanceRow> rows =
                ledgerRepository.getPeriodTrialBalance(
                        companyId, fromDate, toDate);

        BigDecimal totalDebit = BigDecimal.ZERO;
        BigDecimal totalCredit = BigDecimal.ZERO;

        for (PeriodTrialBalanceRow row : rows) {

            BigDecimal closingDebit =
                    row.getOpeningDebit().add(row.getPeriodDebit());

            BigDecimal closingCredit =
                    row.getOpeningCredit().add(row.getPeriodCredit());

            totalDebit = totalDebit.add(closingDebit);
            totalCredit = totalCredit.add(closingCredit);
        }

        if (totalDebit.compareTo(totalCredit) != 0) {
            throw new RuntimeException(
                    "Trial Balance mismatch for selected period."
            );
        }

        return rows;
    }
}