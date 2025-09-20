package com.Indianstocks.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@Table(name = "user_holdings", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"user_id", "symbol"})
})
@Builder
@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserHolding {
    @Id
    @GeneratedValue
    private Long id;
    private Long userId;
    private String symbol;
    @Column(precision=18, scale=6)
    private BigDecimal quantity = BigDecimal.ZERO;
    @Column(precision=18, scale=4)
    private BigDecimal avgAcquisitionPriceInr = BigDecimal.ZERO;
    private OffsetDateTime updatedAt;
    // getters/setters
}
