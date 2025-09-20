package com.Indianstocks.controllers;

import com.Indianstocks.dto.PortfolioResponse;
import com.Indianstocks.dto.RewardRequest;
import com.Indianstocks.dto.RewardResponse;
import com.Indianstocks.entities.RewardEvent;
import com.Indianstocks.entities.UserHolding;
import com.Indianstocks.exceptions.DuplicateRewardException;
import com.Indianstocks.repositories.RewardEventRepository;
import com.Indianstocks.repositories.UserHoldingRepository;
import com.Indianstocks.services.PriceService;
import com.Indianstocks.services.RewardService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/rewards")
public class RewardController {

    private final RewardService rewardService;
    private final UserHoldingRepository holdingRepo;
    private final PriceService priceService;
    private final RewardEventRepository rewardEventRepo;

    public RewardController(RewardService rewardService,
                            UserHoldingRepository holdingRepo,
                            PriceService priceService,
                            RewardEventRepository rewardEventRepo) {
        this.rewardService = rewardService;
        this.holdingRepo = holdingRepo;
        this.priceService = priceService;
        this.rewardEventRepo = rewardEventRepo;
    }

    // ---------------- Reward API ----------------
    @PostMapping("/reward")
    public ResponseEntity<?> reward(
            @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey,
            @Validated @RequestBody RewardRequest req) {
        try {
            RewardEvent ev = rewardService.reward(req, idempotencyKey);
            RewardResponse resp = new RewardResponse(
                    ev.getId(),
                    ev.getStatus(),
                    ev.getUserId(),
                    ev.getSymbol(),
                    ev.getQuantity(),
                    ev.getPricePerShareInr(),
                    ev.getTotalCostInr(),
                    ev.getFeesInr(),
                    ev.getCreatedAt() == null ? null : ev.getCreatedAt().toString()
            );
            return ResponseEntity.status(HttpStatus.CREATED).body(resp);
        } catch (DuplicateRewardException ex) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("message", ex.getMessage()));
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", ex.getMessage()));
        }
    }

    // ---------------- Portfolio API ----------------
    @GetMapping("/portfolio/{userId}")
    public ResponseEntity<?> getPortfolio(@PathVariable Long userId) {
        try {
            List<UserHolding> holdings = holdingRepo.findByUserId(userId);

            List<PortfolioResponse.Holding> list = holdings.stream().map(h -> {
                BigDecimal currentPrice = priceService.getLatestPrice(h.getSymbol());
                return new PortfolioResponse.Holding(
                        h.getSymbol(),
                        h.getQuantity(),
                        h.getAvgAcquisitionPriceInr(),
                        currentPrice
                );
            }).collect(Collectors.toList());

            BigDecimal total = list.stream()
                    .map(PortfolioResponse.Holding::getHoldingValueInr)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            PortfolioResponse resp = new PortfolioResponse(userId, total, list);
            return ResponseEntity.ok(resp);

        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", ex.getMessage()));
        }
    }

    // ---------------- Today Stocks API ----------------
    @GetMapping("/today-stocks")
    public ResponseEntity<?> getTodayStocks() {
        try {
            LocalDateTime startOfDay = LocalDateTime.now().toLocalDate().atStartOfDay();
            LocalDateTime endOfDay = startOfDay.plusDays(1).minusNanos(1);

            List<RewardEvent> todayRewards = rewardEventRepo.findAllByCreatedAtBetween(startOfDay, endOfDay);

            // Group by symbol → sum(quantity)
            Map<String, BigDecimal> todayStocks = todayRewards.stream()
                    .collect(Collectors.groupingBy(
                            RewardEvent::getSymbol,
                            Collectors.mapping(RewardEvent::getQuantity,
                                    Collectors.reducing(BigDecimal.ZERO, BigDecimal::add))
                    ));

            return ResponseEntity.ok(todayStocks);

        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", ex.getMessage()));
        }
    }
}
