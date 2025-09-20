package com.Indianstocks.services;

import com.Indianstocks.entities.LedgerAccount;
import com.Indianstocks.entities.LedgerEntry;
import com.Indianstocks.repositories.LedgerAccountRepository;
import com.Indianstocks.repositories.LedgerEntryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.*;

@Service
public class LedgerService {

    private final LedgerAccountRepository accountRepo;
    private final LedgerEntryRepository entryRepo;

    public LedgerService(LedgerAccountRepository accountRepo, LedgerEntryRepository entryRepo) {
        this.accountRepo = accountRepo;
        this.entryRepo = entryRepo;
    }

    /**
     * Persist a set of ledger entries as a single transaction.
     * Validates that sum(debits) == sum(credits) before persisting.
     */
    @Transactional
    public void applyEntries(List<LedgerEntry> entries) {
        if (entries == null || entries.isEmpty()) {
            throw new IllegalArgumentException("entries cannot be empty");
        }

        UUID txId = entries.getFirst().getTransactionId();
        for (LedgerEntry e : entries) {
            if (!txId.equals(e.getTransactionId())) {
                throw new IllegalArgumentException("All entries must share same transactionId");
            }
        }

        BigDecimal sumDebits = entries.stream()
                .map(e -> e.getDebit() == null ? BigDecimal.ZERO : e.getDebit())
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal sumCredits = entries.stream()
                .map(e -> e.getCredit() == null ? BigDecimal.ZERO : e.getCredit())
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        if (sumDebits.compareTo(sumCredits) != 0) {
            throw new IllegalStateException("Ledger entries do not balance. debits=" + sumDebits + " credits=" + sumCredits);
        }

        OffsetDateTime now = OffsetDateTime.now();
        entries.forEach(e -> e.setCreatedAt(now));
        entryRepo.saveAll(entries);
    }

    public List<LedgerEntry> findEntriesByTransactionId(UUID txId) {
        return entryRepo.findByTransactionId(txId);
    }

    /**
     * Finds an account by code or creates it if absent.
     */
    public LedgerAccount findAccountOrCreate(String code, String name, String type) {
        return accountRepo.findByCode(code)
                .orElseGet(() -> accountRepo.save(
                        LedgerAccount.builder()
                                .code(code)
                                .name(name)
                                .type(type)
                                .balance(BigDecimal.ZERO)
                                .build()
                ));
    }

    // Helper builders
    public LedgerEntry debit(UUID txId, LedgerAccount account, BigDecimal amount, String desc) {
        return LedgerEntry.builder()
                .transactionId(txId)
                .accountId(account.getId())
                .debit(amount)
                .credit(BigDecimal.ZERO)
                .description(desc)
                .build();
    }

    public LedgerEntry credit(UUID txId, LedgerAccount account, BigDecimal amount, String desc) {
        return LedgerEntry.builder()
                .transactionId(txId)
                .accountId(account.getId())
                .debit(BigDecimal.ZERO)
                .credit(amount)
                .description(desc)
                .build();
    }

    /**
     * Updates LedgerAccount balance based on debit/credit
     */
    @Transactional
    public void updateBalance(LedgerAccount account, BigDecimal amount, boolean isDebit) {
        if (account.getBalance() == null) {
            account.setBalance(BigDecimal.ZERO);
        }

        BigDecimal newBalance = account.getBalance();

        // Simple accounting logic (expandable by account type if needed)
        if (isDebit) {
            newBalance = newBalance.add(amount);
        } else {
            newBalance = newBalance.subtract(amount);
        }

        account.setBalance(newBalance);
        accountRepo.save(account);
    }
}
