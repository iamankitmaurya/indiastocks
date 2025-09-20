package com.Indianstocks.repositories;
import com.Indianstocks.entities.Price;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface PriceRepository extends JpaRepository<Price, Long> {
    Optional<Price> findTopBySymbolOrderByCapturedAtDesc(String symbol);
}