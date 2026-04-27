package com.buzz.accounting.company.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.buzz.accounting.company.dto.CompanyRequest;
import com.buzz.accounting.company.dto.CompanyResponse;
import com.buzz.accounting.company.entity.Company;
import com.buzz.accounting.company.repository.CompanyRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CompanyService {

	private final CompanyRepository repository;
	
	public CompanyResponse create(CompanyRequest request) {
		
		Company company = new Company();
		company.setName(request.getName());
        company.setGstNumber(request.getGstNumber());
        company.setStateCode(request.getStateCode());
        company.setAddress(request.getAddress());
        Company saved = repository.save(company);

        return CompanyResponse.builder()
                .id(saved.getId())
                .name(saved.getName())
                .gstNumber(saved.getGstNumber())
                .stateCode(saved.getStateCode())
                .address(saved.getAddress())
                .build();
	}
	
	public List<CompanyResponse> getAll(){
		 return repository.findAll()
	                .stream()
	                .map(company -> CompanyResponse.builder()
	                        .id(company.getId())
	                        .name(company.getName())
	                        .gstNumber(company.getGstNumber())
	                        .stateCode(company.getStateCode())
	                        .address(company.getAddress())
	                        .build())
	                .collect(Collectors.toList());
	}
}
