package com.buzz.accounting.company.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.buzz.accounting.company.dto.CompanyRequest;
import com.buzz.accounting.company.dto.CompanyResponse;
import com.buzz.accounting.company.entity.Company;
import com.buzz.accounting.company.service.CompanyService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/companies")
@RequiredArgsConstructor
public class CompanyController {

	private final CompanyService service;
	
	@PostMapping
	public CompanyResponse create(@RequestBody CompanyRequest request) {
		return service.create(request);
	}
	
	@GetMapping
	public List<CompanyResponse> getAll(){
		return service.getAll();
	}
}
