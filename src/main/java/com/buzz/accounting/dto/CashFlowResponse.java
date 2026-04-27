package com.buzz.accounting.dto;

import java.math.BigDecimal;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class CashFlowResponse {

	private BigDecimal totalInFlow;
	private BigDecimal totalOutFlow;
	private BigDecimal netCashFlow;
	
}
