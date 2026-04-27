package com.buzz.accounting.voucher.repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.buzz.accounting.ledger.entity.LedgerType;
import com.buzz.accounting.voucher.entity.VoucherLine;

@Repository
public interface VoucherLineRepository extends JpaRepository<VoucherLine, Long> {
	@Query("""
		    SELECT SUM(COALESCE(v.debitAmount,0) - COALESCE(v.creditAmount,0))
		    FROM VoucherLine v
		    WHERE v.ledger.company.id = :companyId
		      AND v.ledger.type = :type
		      AND v.voucher.voucherDate BETWEEN :fromDate AND :toDate
		""")
		BigDecimal getTotalByLedgerType(
		        Long companyId,
		        LedgerType type,
		        LocalDate fromDate,
		        LocalDate toDate
		);
	
	@Query("""
			    SELECT v.ledger.name,
			           v.ledger.type,
			           SUM(COALESCE(v.debitAmount,0)),
			           SUM(COALESCE(v.creditAmount,0))
			    FROM VoucherLine v
			    WHERE v.ledger.company.id = :companyId
			    AND v.voucher.voucherDate BETWEEN :fromDate AND :toDate
			      AND (v.ledger.type = 'INCOME' OR v.ledger.type = 'EXPENSE')
			    GROUP BY v.ledger.name, v.ledger.type
			""")
	List<Object[]> getProfitAndLossRaw(
			Long companyId, 
			LocalDate fromDate,
	        LocalDate toDate);

	@Query("""
		    SELECT v.ledger.id,
		           SUM(COALESCE(v.debitAmount,0)),
		           SUM(COALESCE(v.creditAmount,0))
		    FROM VoucherLine v
		    WHERE v.ledger.company.id = :companyId
		      AND v.voucher.voucherDate BETWEEN :fromDate AND :toDate
		    GROUP BY v.ledger.id
		""")
		List<Object[]> getTrialBalanceRaw(
		        Long companyId,
		        LocalDate fromDate,
		        LocalDate toDate
		);
	@Query("""
			SELECT v.voucherDate,
			       v.referenceNo,
			       vl.debitAmount,
			       vl.creditAmount
			FROM VoucherLine vl
			JOIN vl.voucher v
			WHERE vl.ledger.id = :ledgerId
			  AND v.voucherDate BETWEEN :fromDate AND :toDate
			ORDER BY v.voucherDate ASC
			""")
	List<Object[]> getLedgerTransactions(Long ledgerId, LocalDate fromDate, LocalDate toDate);

	@Query("""
			SELECT COALESCE(SUM(vl.debitAmount),0),
			       COALESCE(SUM(vl.creditAmount),0)
			FROM VoucherLine vl
			JOIN vl.voucher v
			WHERE vl.ledger.id = :ledgerId
			  AND v.voucherDate < :fromDate
			""")
	Object[] getOpeningBalance(Long ledgerId, LocalDate fromDate);

	@Query("""
		    SELECT v.ledger.id,
		           v.ledger.type,
		           SUM(COALESCE(v.debitAmount,0)),
		           SUM(COALESCE(v.creditAmount,0))
		    FROM VoucherLine v
		    WHERE v.ledger.company.id = :companyId
		      AND v.voucher.voucherDate <= :asOnDate
		    GROUP BY v.ledger.id, v.ledger.type
		""")
		List<Object[]> getBalanceSheetRaw(
		        Long companyId,
		        LocalDate asOnDate
		);
	
	@Query("""
			SELECT COALESCE(SUM(vl.debitAmount),0),
			       COALESCE(SUM(vl.creditAmount),0)
			FROM VoucherLine vl
			JOIN vl.voucher v
			JOIN vl.ledger l
			WHERE l.company.id = :companyId
			  AND l.type = 'ASSET'
			  AND l.name IN ('Cash','Bank')
			  AND v.voucherDate BETWEEN :fromDate AND :toDate
			""")
	Object[] getCashFlowData(Long companyId, LocalDate fromDate, LocalDate toDate);

	@Query("SELECT SUM(v.debitAmount) FROM VoucherLine v WHERE v.ledger.id = :ledgerId")
	BigDecimal sumDebitByLedgerId(Long ledgerId);

	@Query("SELECT SUM(v.creditAmount) FROM VoucherLine v WHERE v.ledger.id = :ledgerId")
	BigDecimal sumCreditByLedgerId(Long ledgerId);

}
