package com.Indianstocks.entities;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@Table(name = "prices")
@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Price {
    @Id
    @GeneratedValue
    private Long id;
    private String symbol;
    @Column(precision=18, scale=4)
    private BigDecimal priceInr;
    private String source;
    private OffsetDateTime capturedAt;
    // getters/setters
}
