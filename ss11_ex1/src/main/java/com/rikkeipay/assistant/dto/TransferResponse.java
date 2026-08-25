package com.rikkeipay.assistant.dto;

import java.math.BigDecimal;
import java.time.Instant;

public class TransferResponse {

    private String transactionId;
    private String status;
    private String message;
    private String traceId;
    private String spanId;
    private BigDecimal amount;
    private Instant processedAt;
    private long executionTimeMs;

    public TransferResponse() {
    }

    public TransferResponse(String transactionId, String status, String message, String traceId, String spanId, BigDecimal amount, Instant processedAt, long executionTimeMs) {
        this.transactionId = transactionId;
        this.status = status;
        this.message = message;
        this.traceId = traceId;
        this.spanId = spanId;
        this.amount = amount;
        this.processedAt = processedAt;
        this.executionTimeMs = executionTimeMs;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getTraceId() {
        return traceId;
    }

    public void setTraceId(String traceId) {
        this.traceId = traceId;
    }

    public String getSpanId() {
        return spanId;
    }

    public void setSpanId(String spanId) {
        this.spanId = spanId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public Instant getProcessedAt() {
        return processedAt;
    }

    public void setProcessedAt(Instant processedAt) {
        this.processedAt = processedAt;
    }

    public long getExecutionTimeMs() {
        return executionTimeMs;
    }

    public void setExecutionTimeMs(long executionTimeMs) {
        this.executionTimeMs = executionTimeMs;
    }
}
