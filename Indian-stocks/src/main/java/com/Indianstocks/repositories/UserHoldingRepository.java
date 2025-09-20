package com.Indianstocks.repositories;

import com.Indianstocks.entities.UserHolding;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.List;
import org.springframework.data.jpa.repository.Query;

public interface UserHoldingRepository extends JpaRepository<UserHolding, Long> {
    Optional<UserHolding> findByUserIdAndSymbol(Long userId, String symbol);
    List<UserHolding> findByUserId(Long userId);

    @Query("select distinct u.symbol from UserHolding u")
    List<String> findDistinctSymbols();
}