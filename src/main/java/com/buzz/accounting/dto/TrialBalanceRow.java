package com.buzz.accounting.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
public class TrialBalanceRow {

    private Long ledgerId;
    private String ledgerName;
    private BigDecimal debit;
    private BigDecimal credit;
}