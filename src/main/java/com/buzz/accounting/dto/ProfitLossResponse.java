package com.buzz.accounting.dto;

import java.math.BigDecimal;
import java.util.List;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ProfitLossResponse {

	private List<ProfitLossRow> incomes;
	private List<ProfitLossRow> expenses;
	
	private BigDecimal totalIncome;
	private BigDecimal totalExpense;
	
	private BigDecimal netProfit;
}
