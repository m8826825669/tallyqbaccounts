package com.buzz.accounting.company.dto;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class CompanyResponse {

    private Long id;
    private String name;
    private String gstNumber;
    private String stateCode;
    private String address;
}