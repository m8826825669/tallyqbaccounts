package com.buzz.accounting.controller;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.buzz.accounting.dto.BalanceSheetResponse;
import com.buzz.accounting.dto.CashFlowResponse;
import com.buzz.accounting.dto.GeneralLedgerResponse;
import com.buzz.accounting.dto.PeriodTrialBalanceRow;
import com.buzz.accounting.dto.ProfitLossResponse;
import com.buzz.accounting.dto.TrialBalanceRow;
import com.buzz.accounting.report.service.ReportService;
import com.buzz.accounting.service.BalanceSheetService;
import com.buzz.accounting.service.CashFlowService;
import com.buzz.accounting.service.GeneralLedgerService;
import com.buzz.accounting.service.ProfitLossService;
import com.buzz.accounting.service.TrialBalanceService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/reports")
@RequiredArgsConstructor
public class ReportController {

    private final TrialBalanceService trialBalanceService;
    private final ProfitLossService profitLossService;
	private final BalanceSheetService balanceSheetService;
	private final GeneralLedgerService generalLedgerService;
	private final CashFlowService cashFlowService;
	private final ReportService reportService;

	@GetMapping("/dashboard/{companyId}")
	public Map<String, BigDecimal> dashboard(
			@PathVariable Long companyId, 
			@RequestParam(required = false) String fromDate,
			@RequestParam(required = false) String toDate) {

//		BigDecimal revenue = reportService.getTotalIncome(companyId);
//		BigDecimal expense = reportService.getTotalExpense(companyId);
//		BigDecimal cash = reportService.getCashBalance(companyId);
//
//		BigDecimal netProfit = revenue.subtract(expense);
//
//		Map<String, BigDecimal> response = new HashMap<>();
//		response.put("revenue", revenue);
//		response.put("expense", expense);
//		response.put("cash", cash);
//		response.put("netProfit", netProfit);
//
//        return reportService.generateDashboard(
//        		companyId,
//        		LocalDate.parse(fromDate),
//                LocalDate.parse(toDate)
//        		);
		LocalDate from = (fromDate == null || fromDate.isEmpty())
		        ? LocalDate.now().withDayOfMonth(1)
		        : LocalDate.parse(fromDate);

		    LocalDate to = (toDate == null || toDate.isEmpty())
		        ? LocalDate.now()
		        : LocalDate.parse(toDate);

		    return reportService.generateDashboard(companyId, from, to);
	}	
    @GetMapping("/trial-balance/{companyId}")
    public List<PeriodTrialBalanceRow> periodTrialBalance(
            @PathVariable Long companyId,
            @RequestParam String fromDate,
            @RequestParam String toDate) {

        return trialBalanceService.generatePeriodTrialBalance(
                companyId,
                LocalDate.parse(fromDate),
                LocalDate.parse(toDate)
        );
    }
  
    
    @GetMapping("/profit-loss/{companyId}")
    public ProfitLossResponse profitLoss(
            @PathVariable Long companyId,
            @RequestParam String fromDate,
            @RequestParam String toDate) {

        return profitLossService.generate(
                companyId,
                LocalDate.parse(fromDate),
                LocalDate.parse(toDate)
        );
    }
    
    
    @GetMapping("/balance-sheet/{companyId}")
    public Map<String, Object> balanceSheet(
            @PathVariable Long companyId,
            @RequestParam LocalDate asOnDate) {

        return reportService.generateBalanceSheet(companyId, asOnDate);
        
    }
    
    @GetMapping("/general-ledger")
    public GeneralLedgerResponse generalLedger(
            @RequestParam Long ledgerId,
            @RequestParam String fromDate,
            @RequestParam String toDate) {

        return generalLedgerService.generate(
                ledgerId,
                LocalDate.parse(fromDate),
                LocalDate.parse(toDate)
        );
    }
    
    @GetMapping("/cash-flow")
    public CashFlowResponse cashFlow(
            @RequestParam Long companyId,
            @RequestParam String fromDate,
            @RequestParam String toDate) {

        return cashFlowService.generate(
                companyId,
                LocalDate.parse(fromDate),
                LocalDate.parse(toDate)
        );
    }
}