package com.Indianstocks.dto;


import lombok.*;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RewardResponse {
    private Long eventId;
    private String status;
    private Long userId;
    private String symbol;
    private BigDecimal quantity;
    private BigDecimal pricePerShareINR;
    private BigDecimal totalCostINR;
    private BigDecimal feesINR;
    private String timestamp;
}
