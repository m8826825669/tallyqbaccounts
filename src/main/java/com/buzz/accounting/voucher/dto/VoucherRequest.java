package com.buzz.accounting.voucher.dto;

import java.time.LocalDate;
import java.util.List;

import com.buzz.accounting.voucher.entity.VoucherLine;

import lombok.Data;

@Data
public class VoucherRequest {

	 private Long companyId;

	    private LocalDate voucherDate;

	    private String voucherType;
	    private String referenceNo;

	    private List<VoucherLine> lines;
}
