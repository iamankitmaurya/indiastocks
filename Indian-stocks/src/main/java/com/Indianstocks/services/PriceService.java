package com.Indianstocks.services;

import com.Indianstocks.entities.Price;
import com.Indianstocks.repositories.PriceRepository;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.Random;

@Service
public class PriceService {
    private final PriceRepository priceRepo;
    private final Random rnd = new Random();

    public PriceService(PriceRepository priceRepo) {
        this.priceRepo = priceRepo;
    }

    /**
     * Return latest price if recent (1 hour), else generate & persist a new random price.
     */
    public BigDecimal getLatestPrice(String symbol) {
        Optional<Price> opt = priceRepo.findTopBySymbolOrderByCapturedAtDesc(symbol);
        if (opt.isPresent()) {
            Price p = opt.get();
            if (p.getCapturedAt().isAfter(OffsetDateTime.now().minusHours(1))) {
                return p.getPriceInr();
            }
        }
        BigDecimal price = BigDecimal.valueOf(100 + rnd.nextDouble() * 4900)
                .setScale(4, java.math.RoundingMode.HALF_UP);
        Price newP = Price.builder()
                .symbol(symbol)
                .priceInr(price)
                .source("HYPOTHETICAL_RANDOM")
                .capturedAt(OffsetDateTime.now())
                .build();
        priceRepo.save(newP);
        return price;
    }

    /**
     * Fetch from market (for PriceFetcher) - here same as getLatestPrice but always persists a new snapshot.
     */
    public BigDecimal fetchFromMarket(String symbol) {
        BigDecimal price = BigDecimal.valueOf(100 + rnd.nextDouble() * 4900)
                .setScale(4, java.math.RoundingMode.HALF_UP);
        Price newP = Price.builder().symbol(symbol).priceInr(price).source("HYPOTHETICAL_RANDOM").capturedAt(OffsetDateTime.now()).build();
        priceRepo.save(newP);
        return price;
    }

    public BigDecimal getCurrentPrice(String symbol) {
        return priceRepo.findTopBySymbolOrderByCapturedAtDesc(symbol)
                .map(Price::getPriceInr)
                .orElseGet(() -> getLatestPrice(symbol));
    }

}
