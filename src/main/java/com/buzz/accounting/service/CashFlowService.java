package com.buzz.accounting.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.buzz.accounting.dto.CashFlowResponse;
import com.buzz.accounting.voucher.repository.VoucherLineRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CashFlowService {

    private final VoucherLineRepository voucherLineRepository;

    public CashFlowResponse generate(
            Long companyId,
            LocalDate fromDate,
            LocalDate toDate) {

        Object[] raw =
                voucherLineRepository.getCashFlowData(
                        companyId, fromDate, toDate);

        BigDecimal totalInflow = (BigDecimal) raw[0];
        BigDecimal totalOutflow = (BigDecimal) raw[1];

        BigDecimal netCashFlow =
                totalInflow.subtract(totalOutflow);

        return CashFlowResponse.builder()
                .totalInFlow(totalInflow)
                .totalOutFlow(totalOutflow)
                .netCashFlow(netCashFlow)
                .build();
    }
}