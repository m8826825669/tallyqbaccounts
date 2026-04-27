package com.buzz.accounting.voucher.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.buzz.accounting.voucher.entity.Voucher;

@Repository
public interface VoucherRepository extends JpaRepository<Voucher, Long> {

	Long countByCompanyId(Long companyId);

}
