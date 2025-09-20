package com.Indianstocks.services;


import com.Indianstocks.entities.Price;
import com.Indianstocks.repositories.PriceRepository;
import com.Indianstocks.repositories.UserHoldingRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Random;

@Component
public class PriceFetcher {

    private final UserHoldingRepository holdingRepo;
    private final PriceRepository priceRepo;
    private final Random rnd = new Random();

    public PriceFetcher(UserHoldingRepository holdingRepo, PriceRepository priceRepo) {
        this.holdingRepo = holdingRepo;
        this.priceRepo = priceRepo;
    }

    // every hour on the hour
    @Scheduled(cron = "0 0 * * * *")
    public void fetchPrices() {
        List<String> symbols = holdingRepo.findDistinctSymbols();
        for (String symbol : symbols) {
            BigDecimal price = BigDecimal.valueOf(100 + rnd.nextDouble() * 4900)
                    .setScale(4, java.math.RoundingMode.HALF_UP);
            Price p = Price.builder().symbol(symbol).priceInr(price).source("HYPOTHETICAL_RANDOM").capturedAt(OffsetDateTime.now()).build();
            priceRepo.save(p);
        }
    }
}
