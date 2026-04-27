package com.buzz.accounting.voucher.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.buzz.accounting.voucher.dto.VoucherRequest;
import com.buzz.accounting.voucher.entity.Voucher;
import com.buzz.accounting.voucher.entity.VoucherLine;
import com.buzz.accounting.voucher.repository.VoucherRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class VoucherService {

    private final VoucherRepository voucherRepository;

    public Voucher createVoucher(VoucherRequest request) {

        BigDecimal totalDebit = BigDecimal.ZERO;
        BigDecimal totalCredit = BigDecimal.ZERO;

        if(request.getVoucherType()== null) {
        	request.setVoucherType("JOURNAL");
        }
        // ✅ Create Voucher Entity
        Voucher voucher = new Voucher();
        voucher.setCompanyId(request.getCompanyId());
        voucher.setVoucherDate(request.getVoucherDate());
        voucher.setVoucherType(request.getVoucherType());
        
        voucher.setReferenceNo(generateReferenceNumber(request.getCompanyId()));

        List<VoucherLine> lines = new ArrayList<>();

        for (VoucherLine line : request.getLines()) {

            BigDecimal debit = line.getDebitAmount() == null ? BigDecimal.ZERO : line.getDebitAmount();
            BigDecimal credit = line.getCreditAmount() == null ? BigDecimal.ZERO : line.getCreditAmount();

            totalDebit = totalDebit.add(debit);
            totalCredit = totalCredit.add(credit);

            // ✅ FIX: attach entity, not request
            line.setVoucher(voucher);

            lines.add(line);
        }

        if (totalDebit.compareTo(totalCredit) != 0) {
            throw new RuntimeException("Debit and Credit must be equal.");
        }

        voucher.setLines(lines);

        return voucherRepository.save(voucher); // ✅ FIX
    }

    private String generateReferenceNumber(Long companyId) {

        Long count = voucherRepository.countByCompanyId(companyId);

        return "JV-" + String.format("%04d", count + 1);
    }
}