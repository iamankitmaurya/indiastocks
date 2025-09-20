package com.Indianstocks.entities;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "ledger_entries")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LedgerEntry {
    @Id @GeneratedValue
    private Long id;
    private UUID transactionId;
    private Long accountId;
    @Column(precision=18, scale=4)
    private BigDecimal debit = BigDecimal.ZERO;
    @Column(precision=18, scale=4)
    private BigDecimal credit = BigDecimal.ZERO;
    private String description;
    private OffsetDateTime createdAt;


}
