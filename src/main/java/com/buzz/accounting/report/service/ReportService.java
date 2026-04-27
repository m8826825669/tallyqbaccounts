package com.buzz.accounting.report.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.buzz.accounting.ledger.entity.Ledger;
import com.buzz.accounting.ledger.entity.LedgerType;
import com.buzz.accounting.ledger.repository.LedgerRepository;
import com.buzz.accounting.voucher.repository.VoucherLineRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ReportService {

	  private final LedgerRepository ledgerRepository;
	    private final VoucherLineRepository voucherLineRepository;

	    // ==============================
	    // DASHBOARD METHODS
	    // ==============================

	    public BigDecimal getTotalIncome(Long companyId) {
	        return ledgerRepository.getTotalByLedgerType(companyId, LedgerType.INCOME);
	    }

	    public BigDecimal getTotalExpense(Long companyId) {
	        return ledgerRepository.getTotalByLedgerType(companyId, LedgerType.EXPENSE);
	    }

	    public BigDecimal getCashBalance(Long companyId) {
	        return ledgerRepository.getTotalByLedgerType(companyId, LedgerType.ASSET);
	    }

	   

	    // ==============================
	    // TRIAL BALANCE
	    // ==============================

	    public List<Map<String, Object>> generateTrialBalance(Long companyId, LocalDate fromDate, LocalDate toDate) {

	        List<Object[]> rawData =
	                voucherLineRepository.getTrialBalanceRaw(companyId, fromDate, toDate);

	        Map<Long, Ledger> ledgerMap =
	                ledgerRepository.findByCompanyId(companyId)
	                        .stream()
	                        .collect(Collectors.toMap(Ledger::getId, l -> l));

	        List<Map<String, Object>> result = new ArrayList<>();

	        for (Object[] row : rawData) {

	            Long ledgerId = (Long) row[0];
	            BigDecimal debit = (BigDecimal) row[1];
	            BigDecimal credit = (BigDecimal) row[2];

	            Ledger ledger = ledgerMap.get(ledgerId);

	            Map<String, Object> record = new HashMap<>();
	            record.put("ledgerName", ledger.getName());
	            record.put("debit", debit == null ? BigDecimal.ZERO : debit);
	            record.put("credit", credit == null ? BigDecimal.ZERO : credit);

	            result.add(record);
	        }

	        return result;
	    }
	    
	    public Map<String, Object> generateProfitAndLoss(Long companyId,  LocalDate fromDate,
	            LocalDate toDate) {

	        List<Object[]> raw = voucherLineRepository.getProfitAndLossRaw(companyId, fromDate, toDate);

	        List<Map<String, Object>> revenueList = new ArrayList<>();
	        List<Map<String, Object>> expenseList = new ArrayList<>();

	        BigDecimal totalRevenue = BigDecimal.ZERO;
	        BigDecimal totalExpense = BigDecimal.ZERO;

	        for (Object[] row : raw) {

	            String ledgerName = (String) row[0];
	            String type = row[1].toString();
	            BigDecimal debit = (BigDecimal) row[2];
	            BigDecimal credit = (BigDecimal) row[3];

	            BigDecimal balance = debit.subtract(credit);

	            Map<String, Object> entry = new HashMap<>();
	            entry.put("ledgerName", ledgerName);
	            entry.put("amount", balance.abs());

	            if ("INCOME".equals(type)) {
	                revenueList.add(entry);
	                totalRevenue = totalRevenue.add(balance.abs());
	            } else {
	                expenseList.add(entry);
	                totalExpense = totalExpense.add(balance.abs());
	            }
	        }

	        BigDecimal netProfit = totalRevenue.subtract(totalExpense);

	        Map<String, Object> result = new HashMap<>();
	        result.put("income", revenueList);
	        result.put("expense", expenseList);
	        result.put("totalincome", totalRevenue);
	        result.put("totalExpense", totalExpense);
	        result.put("netProfit", netProfit);

	        return result;
	    }
	    
	    public Map<String, Object> generateBalanceSheet(
	            Long companyId,
	            LocalDate asOnDate
	    ) {

	        List<Object[]> raw =
	                voucherLineRepository.getBalanceSheetRaw(companyId, asOnDate);

	        List<Map<String, Object>> assets = new ArrayList<>();
	        List<Map<String, Object>> liabilities = new ArrayList<>();
	        List<Map<String, Object>> equity = new ArrayList<>();

	        BigDecimal totalAssets = BigDecimal.ZERO;
	        BigDecimal totalLiabilities = BigDecimal.ZERO;
	        BigDecimal totalEquity = BigDecimal.ZERO;

	        for (Object[] row : raw) {

	            Long ledgerId = (Long) row[0];
	            LedgerType type = (LedgerType) row[1];
	            BigDecimal debit = (BigDecimal) row[2];
	            BigDecimal credit = (BigDecimal) row[3];

	            BigDecimal balance = debit.subtract(credit);

	            Ledger ledger = ledgerRepository.findById(ledgerId)
	                    .orElseThrow();

	            Map<String, Object> record = new HashMap<>();
	            record.put("ledgerName", ledger.getName());
	            record.put("amount", balance.abs());

	            switch (type) {

	                case ASSET -> {
	                    assets.add(record);
	                    totalAssets = totalAssets.add(balance);
	                }

	                case LIABILITY -> {
	                    liabilities.add(record);
	                    totalLiabilities = totalLiabilities.add(balance.abs());
	                }

	                case EQUITY -> {
	                    equity.add(record);
	                    totalEquity = totalEquity.add(balance.abs());
	                }

	                default -> {
	                    // Revenue & Expense affect retained earnings
	                }
	            }
	        }

	        Map<String, Object> result = new HashMap<>();
	        result.put("assets", assets);
	        result.put("liabilities", liabilities);
	        result.put("equity", equity);
	        result.put("totalAssets", totalAssets);
	        result.put("totalLiabilities", totalLiabilities);
	        result.put("totalEquity", totalEquity);

	        return result;
	    }
	    
	    public Map<String, BigDecimal> generateDashboard(
	            Long companyId,
	            LocalDate fromDate,
	            LocalDate toDate
	    ) {

	        BigDecimal revenue = Optional.ofNullable(
	            voucherLineRepository.getTotalByLedgerType(
	                companyId, LedgerType.INCOME, fromDate, toDate
	            )
	        ).orElse(BigDecimal.ZERO);

	        BigDecimal expense = Optional.ofNullable(
	            voucherLineRepository.getTotalByLedgerType(
	                companyId, LedgerType.EXPENSE, fromDate, toDate
	            )
	        ).orElse(BigDecimal.ZERO);

	        BigDecimal cash = Optional.ofNullable(
	            voucherLineRepository.getTotalByLedgerType(
	                companyId, LedgerType.ASSET, fromDate, toDate
	            )
	        ).orElse(BigDecimal.ZERO);

	        BigDecimal netProfit = revenue.subtract(expense);

	        Map<String, BigDecimal> result = new HashMap<>();
	        result.put("revenue", revenue);
	        result.put("expense", expense);
	        result.put("cash", cash);
	        result.put("netProfit", netProfit);

	        return result;
	    }
}
