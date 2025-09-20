package com.Indianstocks.services;

import com.Indianstocks.entities.LedgerAccount;
import com.Indianstocks.dto.RewardRequest;
import com.Indianstocks.entities.LedgerEntry;
import com.Indianstocks.entities.RewardEvent;
import com.Indianstocks.entities.UserHolding;
import com.Indianstocks.exceptions.DuplicateRewardException;
import com.Indianstocks.repositories.RewardEventRepository;
import com.Indianstocks.repositories.UserHoldingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.OffsetDateTime;
import java.util.*;

@Service
public class RewardService {

    private final RewardEventRepository rewardRepo;
    private final UserHoldingRepository holdingRepo;
    private final PriceService priceService;
    private final LedgerService ledgerService;

    public RewardService(RewardEventRepository rewardRepo,
                         UserHoldingRepository holdingRepo,
                         PriceService priceService,
                         LedgerService ledgerService) {
        this.rewardRepo = rewardRepo;
        this.holdingRepo = holdingRepo;
        this.priceService = priceService;
        this.ledgerService = ledgerService;
    }

    @Transactional
    public RewardEvent reward(RewardRequest req, String idempotencyKey) {
        // 1. Idempotency check
        if (idempotencyKey != null && rewardRepo.existsByIdempotencyKey(idempotencyKey)) {
            throw new DuplicateRewardException("Idempotency key already used: " + idempotencyKey);
        }

        // 2. Price determination
        BigDecimal price = req.getPricePerShareInr();
        if (price == null) {
            price = priceService.getLatestPrice(req.getSymbol());
        }

        BigDecimal totalCost = price.multiply(req.getQuantity()).setScale(4, RoundingMode.HALF_UP);
        BigDecimal fees = estimateFees(totalCost);

        // 3. Create RewardEvent
        RewardEvent ev = RewardEvent.builder()
                .rewardId(req.getRewardId())
                .idempotencyKey(idempotencyKey)
                .userId(req.getUserId())
                .symbol(req.getSymbol())
                .quantity(req.getQuantity())
                .pricePerShareInr(price)
                .totalCostInr(totalCost)
                .feesInr(fees)
                .status("REWARDED")
                .createdAt(OffsetDateTime.now())
                .metadata(req.getMetadata())
                .build();
        rewardRepo.save(ev);

        // 4. Ledger accounts (create if missing)
        Map<String, LedgerAccount> accounts = prepareAccounts(req);

        // 5. Ledger entries (balanced transaction)
        UUID txId = UUID.randomUUID();
        List<LedgerEntry> entries = new ArrayList<>();
        entries.add(ledgerService.debit(txId, accounts.get("USER_HOLDING"), totalCost,
                "Reward: " + req.getSymbol() + " to user " + req.getUserId()));
        entries.add(ledgerService.debit(txId, accounts.get("FEES_EXPENSE"), fees,
                "Brokerage/fees for purchase"));
        entries.add(ledgerService.credit(txId, accounts.get("CASH"), totalCost.add(fees),
                "Cash paid to broker for reward purchase"));

        // Validate & persist
        ledgerService.applyEntries(entries);

        // 6. Update LedgerAccount balances
        ledgerService.updateBalance(accounts.get("USER_HOLDING"), totalCost, true); // debit
        ledgerService.updateBalance(accounts.get("FEES_EXPENSE"), fees, true);      // debit
        ledgerService.updateBalance(accounts.get("CASH"), totalCost.add(fees), false); // credit

        // 7. Update User Holding
        UserHolding holding = holdingRepo.findByUserIdAndSymbol(req.getUserId(), req.getSymbol())
                .orElse(UserHolding.builder()
                        .userId(req.getUserId())
                        .symbol(req.getSymbol())
                        .quantity(BigDecimal.ZERO)
                        .avgAcquisitionPriceInr(BigDecimal.ZERO)
                        .build());

        BigDecimal prevQty = holding.getQuantity() == null ? BigDecimal.ZERO : holding.getQuantity();
        BigDecimal prevAvg = holding.getAvgAcquisitionPriceInr() == null ? BigDecimal.ZERO : holding.getAvgAcquisitionPriceInr();

        BigDecimal newQty = prevQty.add(req.getQuantity());

        BigDecimal newAvg = BigDecimal.ZERO;
        if (newQty.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal prevValue = prevQty.multiply(prevAvg);
            BigDecimal newValue = req.getQuantity().multiply(price);
            newAvg = prevValue.add(newValue).divide(newQty, 4, RoundingMode.HALF_UP);
        }

        holding.setQuantity(newQty);
        holding.setAvgAcquisitionPriceInr(newAvg);
        holding.setUpdatedAt(OffsetDateTime.now());
        holdingRepo.save(holding);

        return ev;
    }

    private Map<String, LedgerAccount> prepareAccounts(RewardRequest req) {
        Map<String, LedgerAccount> map = new HashMap<>();

        LedgerAccount cash = ledgerService.findAccountOrCreate(
                "CASH", "Company Cash", "ASSET");
        LedgerAccount feesAccount = ledgerService.findAccountOrCreate(
                "FEES_EXPENSE", "Fees Expense", "EXPENSE");
        LedgerAccount userHoldingAccount = ledgerService.findAccountOrCreate(
                "USER_HOLDING_" + req.getUserId() + "_" + req.getSymbol(),
                "User Holding " + req.getUserId() + ":" + req.getSymbol(),
                "ASSET"
        );

        map.put("CASH", cash);
        map.put("FEES_EXPENSE", feesAccount);
        map.put("USER_HOLDING", userHoldingAccount);

        return map;
    }

    private BigDecimal estimateFees(BigDecimal totalCost) {
        // Example: 0.25% brokerage + flat 10 INR + STT (0.1%)
        BigDecimal brokerage = totalCost.multiply(new BigDecimal("0.0025"));
        BigDecimal stt = totalCost.multiply(new BigDecimal("0.001"));
        BigDecimal flat = new BigDecimal("10");
        return brokerage.add(stt).add(flat).setScale(4, RoundingMode.HALF_UP);
    }
}
