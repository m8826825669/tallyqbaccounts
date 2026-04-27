package com.buzz.accounting.ledger.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;

import com.buzz.accounting.ledger.entity.Ledger;
import com.buzz.accounting.ledger.entity.LedgerType;
import com.buzz.accounting.ledger.repository.LedgerRepository;
import com.buzz.accounting.voucher.repository.VoucherLineRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class LedgerService {

	private final LedgerRepository ledgerRepository;
	private final VoucherLineRepository voucherLineRepository;
	
	public Ledger createLedger(Ledger ledger) {
		return ledgerRepository.save(ledger);
	}
	
	public List<Ledger> getCompanyLedgers(Long companyId){
		return ledgerRepository.findByCompanyId(companyId);
	}
	
	public BigDecimal getTotalByLedgerType(Long companyId, LedgerType type) {

	        List<Ledger> ledgers =
	                ledgerRepository.findByCompanyIdAndType(companyId, type);

	        BigDecimal total = BigDecimal.ZERO;

	        for (Ledger ledger : ledgers) {

	            BigDecimal debit = voucherLineRepository
	                    .sumDebitByLedgerId(ledger.getId());

	            BigDecimal credit = voucherLineRepository
	                    .sumCreditByLedgerId(ledger.getId());

	            debit = debit == null ? BigDecimal.ZERO : debit;
	            credit = credit == null ? BigDecimal.ZERO : credit;

	            total = total.add(debit.subtract(credit));
	        }

	        return total;
	    }
	
}
