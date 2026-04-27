package com.buzz.accounting.report.controller;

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

import com.buzz.accounting.dto.TrialBalanceRow;
import com.buzz.accounting.report.service.ReportService;

import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/dashboard/")
public class DashboardController {

	private final ReportService reportService;

	@GetMapping("{companyId}")
	public Map<String, BigDecimal> dashboard(@PathVariable Long companyId, @RequestParam LocalDate fromDate,
			@RequestParam LocalDate toDate) {

		BigDecimal revenue = reportService.getTotalIncome(companyId);
		BigDecimal expense = reportService.getTotalExpense(companyId);
		BigDecimal cash = reportService.getCashBalance(companyId);

		BigDecimal netProfit = revenue.subtract(expense);

		Map<String, BigDecimal> response = new HashMap<>();
		response.put("revenue", revenue);
		response.put("expense", expense);
		response.put("cash", cash);
		response.put("netProfit", netProfit);

		return reportService.generateDashboard(companyId, fromDate, toDate);
	}

	@GetMapping("/trial-balance/{companyId}")
	public List<Map<String, Object>> trialBalance(@PathVariable Long companyId, @RequestParam LocalDate fromDate,
			@RequestParam LocalDate toDate) {

		// return trialBalanceService.generate(companyId);
		return reportService.generateTrialBalance(companyId, fromDate, toDate);
	}

	@GetMapping("/profit-loss/{companyId}")
	public Map<String, Object> profitLoss(@PathVariable Long companyId, @RequestParam LocalDate fromDate,
			@RequestParam LocalDate toDate) {
		return reportService.generateProfitAndLoss(companyId, fromDate, toDate);
	}
}
