package com.Indianstocks.dto;

import lombok.*;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PortfolioResponse {

    private Long userId;

    // Total current portfolio value in INR
    private BigDecimal totalValueInr;

    // List of holdings per stock symbol
    private List<Holding> holdings;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class Holding {
        private String symbol;                // e.g. RELIANCE
        private BigDecimal totalShares;       // e.g. 10.500000
        private BigDecimal avgAcquisitionPriceInr; // average buy price per share
        private BigDecimal currentPriceInr;   // current per-share price
        private BigDecimal holdingValueInr;   // totalShares × currentPriceInr
        private BigDecimal investedValueInr;  // totalShares × avgAcquisitionPriceInr
        private BigDecimal profitOrLossInr;   // holdingValueInr - investedValueInr

        // Constructor for only current holding values


        // Constructor with acquisition details
        public Holding(String symbol, BigDecimal totalShares, BigDecimal avgAcquisitionPriceInr,
                       BigDecimal currentPriceInr) {
            this.symbol = symbol;
            this.totalShares = totalShares;
            this.avgAcquisitionPriceInr = avgAcquisitionPriceInr;
            this.currentPriceInr = currentPriceInr;

            this.holdingValueInr = totalShares.multiply(currentPriceInr);
            this.investedValueInr = totalShares.multiply(avgAcquisitionPriceInr);
            this.profitOrLossInr = holdingValueInr.subtract(investedValueInr);
        }
    }
}
