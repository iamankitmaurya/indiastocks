package com.Indianstocks.controllers;

import com.Indianstocks.dto.PortfolioResponse;
import com.Indianstocks.entities.UserHolding;
import com.Indianstocks.repositories.UserHoldingRepository;
import com.Indianstocks.services.PriceService;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/portfolio")
public class PortfolioController {

    private final UserHoldingRepository holdingRepo;
    private final PriceService priceService;

    public PortfolioController(UserHoldingRepository holdingRepo, PriceService priceService) {
        this.holdingRepo = holdingRepo;
        this.priceService = priceService;
    }

    @GetMapping("/{userId}")
    public PortfolioResponse getPortfolio(@PathVariable Long userId) {
        List<UserHolding> holdings = holdingRepo.findByUserId(userId);

        List<PortfolioResponse.Holding> list = holdings.stream().map(h -> {
            BigDecimal currentPrice = priceService.getLatestPrice(h.getSymbol());

            // Use constructor jo avg acquisition aur profit/loss calculate kare
            return new PortfolioResponse.Holding(
                    h.getSymbol(),
                    h.getQuantity(),
                    h.getAvgAcquisitionPriceInr(),
                    currentPrice
            );
        }).collect(Collectors.toList());

        // Total portfolio value = sum of all holdings' current value
        BigDecimal total = list.stream()
                .map(PortfolioResponse.Holding::getHoldingValueInr) // correct getter
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new PortfolioResponse(userId, total, list);
    }
}
