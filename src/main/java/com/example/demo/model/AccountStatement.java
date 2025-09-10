package com.example.demo.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class AccountStatement {
    private Long accountId;
    private LocalDate date;
    private String description;
    private BigDecimal amount;

    public AccountStatement(Long accountId, LocalDate date, String description, BigDecimal amount) {
        this.accountId = accountId;
        this.date = date;
        this.description = description;
        this.amount = amount;
    }

    public Long getAccountId() { return accountId; }
    public LocalDate getDate() { return date; }
    public String getDescription() { return description; }
    public BigDecimal getAmount() { return amount; }
}
