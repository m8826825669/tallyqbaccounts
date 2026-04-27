package com.buzz.accounting.ledger.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.buzz.accounting.company.entity.Company;
@Entity
@Table(name = "ledgers")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Ledger {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @ManyToOne(optional = false)
    @JoinColumn(name = "company_id")
    private Company company;

    private String gstNumber;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private LedgerType type;

    @ManyToOne
    @JoinColumn(name = "parent_id")
    private Ledger parent;

    private BigDecimal openingBalance;

    private Boolean isDebit;

    private Boolean gstApplicable;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}