package com.Indianstocks.repositories;

import com.Indianstocks.entities.RewardEvent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;

import java.time.OffsetDateTime;
import java.util.List;




public interface RewardEventRepository extends JpaRepository<RewardEvent, Long> {
    List<RewardEvent> findAllByCreatedAtBetween(LocalDateTime start, LocalDateTime end);

    boolean existsByIdempotencyKey(String idempotencyKey);

  //  List<RewardEvent> findByUserIdAndTimestampBetween(Long userId, LocalDateTime start, LocalDateTime end);
    //List<RewardEvent> findByUserIdAndCreatedAtBetween(Long userId, LocalDateTime start, LocalDateTime end);
    List<RewardEvent> findByUserIdAndCreatedAtBetween(Long userId, OffsetDateTime start, OffsetDateTime end);

    List<RewardEvent> findByUserId(Long userId);
}
