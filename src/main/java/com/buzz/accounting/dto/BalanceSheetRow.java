package com.buzz.accounting.dto;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class BalanceSheetRow {

	private String ledgerName;
	private BigDecimal amount;
}
