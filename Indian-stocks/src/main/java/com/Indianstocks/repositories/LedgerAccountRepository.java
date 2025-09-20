package com.Indianstocks.repositories;


import com.Indianstocks.entities.LedgerAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface LedgerAccountRepository extends JpaRepository<LedgerAccount, Long> {
    Optional<LedgerAccount> findByCode(String code);  // ← code field ke liye


}

