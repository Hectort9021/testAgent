package com.opencode.calculator.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "history")
public class HistoryEntity {

    @Id
    @GeneratedValue
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private AppUserEntity user;

    @Column(nullable = false)
    private String expression;

    @Column(name = "operation_type")
    private String operationType;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected HistoryEntity() {
    }

    public HistoryEntity(UUID id, AppUserEntity user, String expression, String operationType, Instant createdAt) {
        this.id = id;
        this.user = user;
        this.expression = expression;
        this.operationType = operationType;
        this.createdAt = createdAt;
    }

    public UUID getId() {
        return id;
    }

    public AppUserEntity getUser() {
        return user;
    }

    public String getExpression() {
        return expression;
    }

    public String getOperationType() {
        return operationType;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
