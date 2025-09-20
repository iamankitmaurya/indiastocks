package com.Indianstocks.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;

@Entity
@Table(name = "reward_events", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"idempotency_key"})
})
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RewardEvent {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String rewardId;
    private String idempotencyKey;
    private Long userId;
    private String symbol;
    @Column(precision=18, scale=6)
    private BigDecimal quantity;
    @Column(precision=18, scale=4)
    private BigDecimal pricePerShareInr;
    @Column(precision=18, scale=4)
    private BigDecimal totalCostInr;
    @Column(precision=18, scale=4)
    private BigDecimal feesInr;
    private String status;
    @Column(name = "created_at")
    private OffsetDateTime createdAt;
    private OffsetDateTime processedAt;
    @Column(columnDefinition = "JSON")
    private String metadata;


    // getters/setters/constructors
}
