package com.buzz.accounting.ledger.repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.buzz.accounting.dto.PeriodTrialBalanceRow;
import com.buzz.accounting.dto.TrialBalanceRow;
import com.buzz.accounting.ledger.entity.Ledger;
import com.buzz.accounting.ledger.entity.LedgerType;

@Repository
public interface LedgerRepository extends JpaRepository<Ledger, Long> {

	List<Ledger> findByCompanyId(Long companyId);

	List<Ledger> findByCompanyIdAndType(Long companyId, LedgerType type);

	@Query("""
			    SELECT SUM(COALESCE(v.debitAmount,0) - COALESCE(v.creditAmount,0))
			    FROM VoucherLine v
			    WHERE v.ledger.company.id = :companyId
			      AND v.ledger.type = :type
			""")
	BigDecimal getTotalByLedgerType(Long companyId, LedgerType type);

	@Query("""
			SELECT new com.buzz.accounting.dto.TrialBalanceRow(
			    l.id,
			    l.name,
			    COALESCE(SUM(vl.debitAmount), 0),
			    COALESCE(SUM(vl.creditAmount), 0)
			)
			FROM Ledger l
			LEFT JOIN VoucherLine vl ON vl.ledger.id = l.id
			LEFT JOIN Voucher v ON vl.voucher.id = v.id
			WHERE l.company.id = :companyId
			GROUP BY l.id, l.name
			""")
	List<TrialBalanceRow> getTrialBalance(Long companyId);

	@Query("""
			SELECT new com.buzz.accounting.dto.PeriodTrialBalanceRow(
			    l.id,
			    l.name,

			    COALESCE(SUM(
			        CASE WHEN v.voucherDate < :fromDate
			             THEN vl.debitAmount ELSE 0 END
			    ),0),

			    COALESCE(SUM(
			        CASE WHEN v.voucherDate < :fromDate
			             THEN vl.creditAmount ELSE 0 END
			    ),0),

			    COALESCE(SUM(
			        CASE WHEN v.voucherDate BETWEEN :fromDate AND :toDate
			             THEN vl.debitAmount ELSE 0 END
			    ),0),

			    COALESCE(SUM(
			        CASE WHEN v.voucherDate BETWEEN :fromDate AND :toDate
			             THEN vl.creditAmount ELSE 0 END
			    ),0)
			)
			FROM Ledger l
			LEFT JOIN VoucherLine vl ON vl.ledger.id = l.id
			LEFT JOIN Voucher v ON vl.voucher.id = v.id
			WHERE l.company.id = :companyId
			GROUP BY l.id, l.name
			""")
	List<PeriodTrialBalanceRow> getPeriodTrialBalance(Long companyId, LocalDate fromDate, LocalDate toDate);

	@Query("""
			SELECT l.name,
			       COALESCE(SUM(vl.debitAmount),0),
			       COALESCE(SUM(vl.creditAmount),0)
			FROM Ledger l
			LEFT JOIN VoucherLine vl ON vl.ledger.id = l.id
			LEFT JOIN Voucher v ON vl.voucher.id = v.id
			WHERE l.company.id = :companyId
			  AND l.type IN ('INCOME','EXPENSE')
			  AND v.voucherDate BETWEEN :fromDate AND :toDate
			GROUP BY l.name
			""")
	List<Object[]> getProfitLossData(Long companyId, LocalDate fromDate, LocalDate toDate);

	@Query("""
			SELECT l.name,
			       l.type,
			       COALESCE(SUM(vl.debitAmount),0),
			       COALESCE(SUM(vl.creditAmount),0)
			FROM Ledger l
			LEFT JOIN VoucherLine vl ON vl.ledger.id = l.id
			LEFT JOIN Voucher v ON vl.voucher.id = v.id
			WHERE l.company.id = :companyId
			  AND l.type IN ('ASSET','LIABILITY','EQUITY')
			  AND v.voucherDate <= :asOnDate
			GROUP BY l.name, l.type
			""")
	List<Object[]> getBalanceSheetData(Long companyId, LocalDate asOnDate);

}
