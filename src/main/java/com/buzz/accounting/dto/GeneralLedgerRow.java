package com.buzz.accounting.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class GeneralLedgerRow {

	private LocalDate voucherDate;
    private String voucherNumber;
    private BigDecimal debit;
    private BigDecimal credit;
    private BigDecimal runningBalance;
}
