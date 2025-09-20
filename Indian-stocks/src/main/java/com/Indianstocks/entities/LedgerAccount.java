package com.Indianstocks.entities;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "ledger_accounts")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LedgerAccount {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Unique code for account (e.g., CASH, FEES_EXPENSE, USER_HOLDING_1_RELIANCE)
    @Column(nullable = false, unique = true, length = 100)
    private String code;


    // Human-readable account name
    @Column(nullable = false, length = 255)
    private String name;

    // Account type: ASSET, LIABILITY, EQUITY, INCOME, EXPENSE
    @Column(nullable = false, length = 50)
    private String type;

    // Track monetary balance in INR
    @Column(name = "balance_inr", precision = 18, scale = 4)
    private BigDecimal balance;

    // Optional: track stock units if it's a holding account
    @Column(name = "balance_units", precision = 18, scale = 6)
    private BigDecimal balanceUnits;
}
