package com.buzz.accounting.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.buzz.accounting.dto.ProfitLossResponse;
import com.buzz.accounting.dto.ProfitLossRow;
import com.buzz.accounting.ledger.repository.LedgerRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProfitLossService {

	private final LedgerRepository ledgerRepository;
	
	public ProfitLossResponse generate(
			Long companyId,
			LocalDate fromDate,
			LocalDate toDate
			) {
		List<Object[]> raw = ledgerRepository.getProfitLossData(companyId, fromDate, toDate);
		System.out.println("profit loass Data count: "+raw.size());
		List<ProfitLossRow> incomes = new ArrayList<>();
		List<ProfitLossRow> expenses = new ArrayList<>();
		
		BigDecimal totalIncome = BigDecimal.ZERO;
		BigDecimal totalExpense = BigDecimal.ZERO;
		
		 for (Object[] row : raw) {

	            String ledgerName = (String) row[0];
	            BigDecimal debit = (BigDecimal) row[1];
	            BigDecimal credit = (BigDecimal) row[2];

	            BigDecimal balance = credit.subtract(debit);

	            if (balance.compareTo(BigDecimal.ZERO) > 0) {
	                incomes.add(new ProfitLossRow(ledgerName, balance));
	                totalIncome = totalIncome.add(balance);
	            } else {
	                BigDecimal expenseValue = balance.abs();
	                expenses.add(new ProfitLossRow(ledgerName, expenseValue));
	                totalExpense = totalExpense.add(expenseValue);
	            }
	        }

	        BigDecimal netProfit = totalIncome.subtract(totalExpense);

	        return ProfitLossResponse.builder()
	                .incomes(incomes)
	                .expenses(expenses)
	                .totalIncome(totalIncome)
	                .totalExpense(totalExpense)
	                .netProfit(netProfit)
	                .build();
	    }
	
}
