package com.buzz.accounting.dto;

import java.math.BigDecimal;
import java.util.List;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class BalanceSheetResponse {

	private List<BalanceSheetRow> assets;
    private List<BalanceSheetRow> liabilities;
    private List<BalanceSheetRow> equity;

    private BigDecimal totalAssets;
    private BigDecimal totalLiabilities;
    private BigDecimal totalEquity;
}
