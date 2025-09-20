package com.Indianstocks.controllers;

import com.Indianstocks.entities.RewardEvent;
import com.Indianstocks.repositories.RewardEventRepository;
import com.Indianstocks.services.PriceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/historical-inr")
public class HistoricalController {

    @Autowired
    private RewardEventRepository rewardEventRepository;

    @Autowired
    private PriceService priceService;

    @GetMapping("/{userId}")
    public ResponseEntity<Map<String, BigDecimal>> getHistoricalInr(@PathVariable Long userId) {
        List<RewardEvent> rewards = rewardEventRepository.findByUserId(userId);

        Map<String, BigDecimal> inrValue = rewards.stream()
                .collect(Collectors.groupingBy(
                        RewardEvent::getSymbol,
                        Collectors.mapping(
                                r -> r.getQuantity().multiply(priceService.getCurrentPrice(r.getSymbol())),
                                Collectors.reducing(BigDecimal.ZERO, BigDecimal::add)
                        )
                ));

        return ResponseEntity.ok(inrValue);
    }
}
