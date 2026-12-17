
package com.payflow.wallet.entity;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

@Entity
@Table(name = "wallet_holds")
public class WalletHold {

    @Id
    private UUID id;

    @Column(name = "transfer_id", nullable = false, unique = true)
    private UUID transferId;

    @Column(name = "wallet_id", nullable = false)
    private UUID walletId;

    @Column(name = "destination_wallet_id", nullable = false)
    private UUID destinationWalletId;

    @Column(name = "amount_paise", nullable = false)
    private long amountPaise;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private HoldStatus status;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected WalletHold() {
    }

    public WalletHold(UUID transferId, UUID walletId,
                      UUID destinationWalletId, long amountPaise,
                      HoldStatus status) {

        if (transferId == null || walletId == null
                || destinationWalletId == null) {
            throw new IllegalArgumentException("Wallet hold IDs cannot be null");
        }

        if (walletId.equals(destinationWalletId)) {
            throw new IllegalArgumentException("Source and destination must differ");
        }

        if (amountPaise <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }

        if (status == null) {
            throw new IllegalArgumentException("Status cannot be null");
        }

        this.id = UUID.randomUUID();
        this.transferId = transferId;
        this.walletId = walletId;
        this.destinationWalletId = destinationWalletId;
        this.amountPaise = amountPaise;
        this.status = status;
    }

    public void settle() {
        if (this.status != HoldStatus.HELD) {
            throw new IllegalStateException(
                    "Only HELD hold can be settled");
        }

        this.status = HoldStatus.SETTLED;
    }

    public void release() {
        if (this.status != HoldStatus.HELD) {
            throw new IllegalStateException(
                    "Only HELD hold can be released");
        }

        this.status = HoldStatus.RELEASED;
    }

    @PrePersist
    protected void onCreate() {
        Instant now = Instant.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = Instant.now();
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

    public UUID getDestinationWalletId() {
        return destinationWalletId;
    }

    public long getAmountPaise() {
        return amountPaise;
    }

    public HoldStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
