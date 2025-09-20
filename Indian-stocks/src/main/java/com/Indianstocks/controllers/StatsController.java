package com.Indianstocks.controllers;

import com.Indianstocks.entities.RewardEvent;
import com.Indianstocks.entities.UserHolding;
import com.Indianstocks.repositories.RewardEventRepository;
import com.Indianstocks.repositories.UserHoldingRepository;
import com.Indianstocks.services.PriceService;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Data
@AllArgsConstructor
@NoArgsConstructor
class StatsResponse {
    private Map<String, BigDecimal> todayShares;
    private BigDecimal portfolioValueInr;
}

@RestController
@RequestMapping("/stats")
public class StatsController {

    @Autowired
    private RewardEventRepository rewardEventRepository;

    @Autowired
    private UserHoldingRepository userHoldingRepository;

    @Autowired
    private PriceService priceService;

    @GetMapping("/{userId}")
    public ResponseEntity<StatsResponse> getStats(@PathVariable Long userId) {
        // ✅ Today’s total shares (OffsetDateTime use karo)
        OffsetDateTime startOfDay = OffsetDateTime.now(ZoneOffset.UTC).toLocalDate().atStartOfDay().atOffset(ZoneOffset.UTC);
        OffsetDateTime endOfDay = startOfDay.plusDays(1).minusNanos(1);

        List<RewardEvent> todayRewards =
                rewardEventRepository.findByUserIdAndCreatedAtBetween(userId, startOfDay, endOfDay);

        Map<String, BigDecimal> todayShares = todayRewards.stream()
                .collect(Collectors.groupingBy(
                        RewardEvent::getSymbol,
                        Collectors.mapping(
                                RewardEvent::getQuantity,
                                Collectors.reducing(BigDecimal.ZERO, BigDecimal::add)
                        )
                ));


        List<UserHolding> holdings = userHoldingRepository.findByUserId(userId);
        BigDecimal portfolioValue = holdings.stream()
                .map(h -> h.getQuantity().multiply(priceService.getCurrentPrice(h.getSymbol())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return ResponseEntity.ok(new StatsResponse(todayShares, portfolioValue));
    }
}
