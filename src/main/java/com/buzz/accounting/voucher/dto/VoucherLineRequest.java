package com.buzz.accounting.voucher.dto;

import java.math.BigDecimal;

import lombok.Data;

@Data
public class VoucherLineRequest {

	private Long ledgerId;

	private BigDecimal debit;

	private BigDecimal credit;
}
