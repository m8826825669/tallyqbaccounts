package com.buzz.accounting.dto;

import java.math.BigDecimal;
import java.util.List;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class GeneralLedgerResponse {

	private String ledgerName;
	private BigDecimal openingBalance;
	private List<GeneralLedgerRow> entries;
	private BigDecimal closingBalance;
}
