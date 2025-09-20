package com.Indianstocks.dto;
import lombok.*;
import org.antlr.v4.runtime.misc.NotNull;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotBlank;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RewardRequest {
    private String rewardId;

    @NotNull
    private Long userId;

    @NotBlank
    private String symbol;

    @NotNull
    @DecimalMin(value = "0.000001", inclusive = true)
    private BigDecimal quantity;

    private BigDecimal pricePerShareInr; // optional
    private String timestamp; // optional ISO string
    private String metadata; // optional JSON string
}
