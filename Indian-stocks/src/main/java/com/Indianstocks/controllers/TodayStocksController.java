package com.Indianstocks.controllers;

import com.Indianstocks.entities.RewardEvent;
import com.Indianstocks.repositories.RewardEventRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/today-stocks")
public class TodayStocksController {

    @Autowired
    private RewardEventRepository rewardEventRepository;

    @GetMapping("/{userId}")
    public ResponseEntity<Map<String, BigDecimal>> getTodayStocks(@PathVariable Long userId) {
        OffsetDateTime start = OffsetDateTime.now(ZoneOffset.UTC).toLocalDate().atStartOfDay().atOffset(ZoneOffset.UTC);
        OffsetDateTime end = start.plusDays(1).minusNanos(1);

        List<RewardEvent> todayRewards = rewardEventRepository
                .findByUserIdAndCreatedAtBetween(userId, start, end);

        Map<String, BigDecimal> result = todayRewards.stream()
                .collect(Collectors.groupingBy(
                        RewardEvent::getSymbol,
                        Collectors.mapping(
                                RewardEvent::getQuantity,
                                Collectors.reducing(BigDecimal.ZERO, BigDecimal::add)
                        )
                ));

        return ResponseEntity.ok(result);
    }
}
