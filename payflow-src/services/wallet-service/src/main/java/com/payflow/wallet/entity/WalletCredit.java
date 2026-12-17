
package com.payflow.wallet.entity;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
@Table(name = "wallet_credits")
public class WalletCredit {

    @Id
    private UUID id;

    @Column(name = "transfer_id", nullable = false, unique = true)
    private UUID transferId;

    @Column(name = "wallet_id", nullable = false)
    private UUID walletId;

    @Column(name = "amount_paise", nullable = false)
    private long amountPaise;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected WalletCredit() {
    }

    public WalletCredit(UUID transferId, UUID walletId, long amountPaise) {

        if (transferId == null || walletId == null) {
            throw new IllegalArgumentException("IDs cannot be null");
        }

        if (amountPaise <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }

        this.id = UUID.randomUUID();
        this.transferId = transferId;
        this.walletId = walletId;
        this.amountPaise = amountPaise;
    }

    @PrePersist
    protected void onCreate() {
        this.createdAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public UUID getTransferId() {
        return transferId;
    }

    public UUID getWalletId() {
        return walletId;
    }

    public long getAmountPaise() {
        return amountPaise;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
