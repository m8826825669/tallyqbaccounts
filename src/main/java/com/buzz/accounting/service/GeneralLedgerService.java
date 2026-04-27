package com.buzz.accounting.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.buzz.accounting.dto.GeneralLedgerResponse;
import com.buzz.accounting.dto.GeneralLedgerRow;
import com.buzz.accounting.ledger.entity.Ledger;
import com.buzz.accounting.ledger.repository.LedgerRepository;
import com.buzz.accounting.voucher.repository.VoucherLineRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class GeneralLedgerService {

    private final VoucherLineRepository voucherLineRepository;
    private final LedgerRepository ledgerRepository;

    public GeneralLedgerResponse generate(
            Long ledgerId,
            LocalDate fromDate,
            LocalDate toDate) {

        Ledger ledger = ledgerRepository.findById(ledgerId)
                .orElseThrow(() -> new RuntimeException("Ledger not found"));

        Object[] openingRaw =
                voucherLineRepository.getOpeningBalance(ledgerId, fromDate);

        BigDecimal openingDebit = (BigDecimal) openingRaw[0];
        BigDecimal openingCredit = (BigDecimal) openingRaw[1];

        BigDecimal runningBalance =
                openingDebit.subtract(openingCredit);

        List<Object[]> raw =
                voucherLineRepository.getLedgerTransactions(
                        ledgerId, fromDate, toDate);

        List<GeneralLedgerRow> rows = new ArrayList<>();

        for (Object[] row : raw) {

            LocalDate date = (LocalDate) row[0];
            String voucherNumber = (String) row[1];
            BigDecimal debit = (BigDecimal) row[2];
            BigDecimal credit = (BigDecimal) row[3];

            runningBalance =
                    runningBalance.add(debit).subtract(credit);

            rows.add(new GeneralLedgerRow(
                    date,
                    voucherNumber,
                    debit,
                    credit,
                    runningBalance
            ));
        }

        return GeneralLedgerResponse.builder()
                .ledgerName(ledger.getName())
                .openingBalance(openingDebit.subtract(openingCredit))
                .entries(rows)
                .closingBalance(runningBalance)
                .build();
    }
}