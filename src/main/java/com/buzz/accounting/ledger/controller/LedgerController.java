package com.buzz.accounting.ledger.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import com.buzz.accounting.ledger.entity.Ledger;
import com.buzz.accounting.ledger.service.LedgerService;

import java.util.List;

@RestController
@RequestMapping("/api/v1/ledgers")
@RequiredArgsConstructor
public class LedgerController {

    private final LedgerService ledgerService;

    @PostMapping
    public Ledger create(@RequestBody Ledger ledger) {
        return ledgerService.createLedger(ledger);
    }

    @GetMapping("/{companyId}")
    public List<Ledger> getByCompany(@PathVariable Long companyId) {
        return ledgerService.getCompanyLedgers(companyId);
    }
}