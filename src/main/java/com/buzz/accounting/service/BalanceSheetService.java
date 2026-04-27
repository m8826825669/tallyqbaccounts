package com.buzz.accounting.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.buzz.accounting.dto.BalanceSheetResponse;
import com.buzz.accounting.dto.BalanceSheetRow;
import com.buzz.accounting.ledger.entity.LedgerType;
import com.buzz.accounting.ledger.repository.LedgerRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class BalanceSheetService {

    private final LedgerRepository ledgerRepository;

    public BalanceSheetResponse generate(
            Long companyId,
            LocalDate asOnDate) {

        List<Object[]> raw =
                ledgerRepository.getBalanceSheetData(
                        companyId, asOnDate);

        List<BalanceSheetRow> assets = new ArrayList<>();
        List<BalanceSheetRow> liabilities = new ArrayList<>();
        List<BalanceSheetRow> equity = new ArrayList<>();

        BigDecimal totalAssets = BigDecimal.ZERO;
        BigDecimal totalLiabilities = BigDecimal.ZERO;
        BigDecimal totalEquity = BigDecimal.ZERO;

        for (Object[] row : raw) {
        	System.out.println(row[1]);
            String ledgerName = (String) row[0];
            String type =  ((LedgerType) row[1]).name();
            BigDecimal debit = (BigDecimal) row[2];
            BigDecimal credit = (BigDecimal) row[3];

            BigDecimal balance = debit.subtract(credit);

            switch (type) {

                case "ASSET":
                    if (balance.compareTo(BigDecimal.ZERO) > 0) {
                        assets.add(new BalanceSheetRow(ledgerName, balance));
                        totalAssets = totalAssets.add(balance);
                    }
                    break;

                case "LIABILITY":
                    BigDecimal liabilityValue = credit.subtract(debit);
                    if (liabilityValue.compareTo(BigDecimal.ZERO) > 0) {
                        liabilities.add(new BalanceSheetRow(ledgerName, liabilityValue));
                        totalLiabilities = totalLiabilities.add(liabilityValue);
                    }
                    break;

                case "EQUITY":
                    BigDecimal equityValue = credit.subtract(debit);
                    if (equityValue.compareTo(BigDecimal.ZERO) > 0) {
                        equity.add(new BalanceSheetRow(ledgerName, equityValue));
                        totalEquity = totalEquity.add(equityValue);
                    }
                    break;
            }
        }

        System.out.println("Total Assets : "+ totalAssets);
        System.out.println("Total Liabilities : "+ totalLiabilities);
        System.out.println("Total Equity : "+ totalEquity);
        
        if (totalAssets.compareTo(
                totalLiabilities.add(totalEquity)) != 0) {

            throw new RuntimeException(
                    "Balance Sheet is not balanced!");
        }

        return BalanceSheetResponse.builder()
                .assets(assets)
                .liabilities(liabilities)
                .equity(equity)
                .totalAssets(totalAssets)
                .totalLiabilities(totalLiabilities)
                .totalEquity(totalEquity)
                .build();
    }
}