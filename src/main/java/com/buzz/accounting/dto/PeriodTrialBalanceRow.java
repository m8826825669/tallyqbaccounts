package com.buzz.accounting.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
public class PeriodTrialBalanceRow {

    private Long ledgerId;
    private String ledgerName;

    private BigDecimal openingDebit;
    private BigDecimal openingCredit;

    private BigDecimal periodDebit;
    private BigDecimal periodCredit;
}