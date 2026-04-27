package com.buzz.accounting.company.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.buzz.accounting.company.entity.Company;

@Repository
public interface CompanyRepository extends JpaRepository<Company, Long> {

}
