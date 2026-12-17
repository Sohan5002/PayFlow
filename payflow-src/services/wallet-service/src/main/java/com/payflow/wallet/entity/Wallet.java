
package com.payflow.wallet.entity;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

@Entity
@Table(name = "wallets")
public class Wallet {

    @Id
    private UUID id;

    @Column(name = "user_id", nullable = false, unique = true)
    private UUID userId;

    @Column(name = "balance_paise", nullable = false)
    private long balancePaise;

    @Column(name = "held_paise", nullable = false)
    private long heldPaise;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected Wallet() {
    }

    public Wallet(UUID userId) {
        this.id = UUID.randomUUID();
        this.userId = userId;
        this.balancePaise = 0L;
        this.heldPaise = 0L;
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

    public void reserve(long amount) {
        if (amount <= 0 || getAvailablePaise() < amount) {
            throw new IllegalStateException("Insufficient available balance");
        }

        this.heldPaise = Math.addExact(this.heldPaise, amount);
    }

    public void settleDebit(long amount) {
        if (amount <= 0 || this.heldPaise < amount
                || this.balancePaise < amount) {
            throw new IllegalStateException("Invalid settlement amount");
        }

        this.balancePaise = Math.subtractExact(this.balancePaise, amount);
        this.heldPaise = Math.subtractExact(this.heldPaise, amount);
    }

    public void release(long amount) {
        if (amount <= 0 || this.heldPaise < amount) {
            throw new IllegalStateException("Invalid release amount");
        }

        this.heldPaise = Math.subtractExact(this.heldPaise, amount);
    }

    public void credit(long amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Credit amount must be positive");
        }

        this.balancePaise = Math.addExact(this.balancePaise, amount);
    }

    public long getAvailablePaise() {
        return Math.subtractExact(this.balancePaise, this.heldPaise);
    }

    public UUID getId() {
        return id;
    }

    public UUID getUserId() {
        return userId;
    }

    public long getBalancePaise() {
        return balancePaise;
    }

    public long getHeldPaise() {
        return heldPaise;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
