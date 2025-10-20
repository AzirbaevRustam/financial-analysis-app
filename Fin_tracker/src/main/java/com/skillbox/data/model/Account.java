package com.skillbox.data.model;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Data
@AllArgsConstructor
public class Account implements AccountInfo, BalanceOperations, AccountStatement {

    private final int accountId;
    private final int userId;
    private AccountType accountType;
    private BigDecimal balance = BigDecimal.ZERO;
    private List<Transaction> transactions = new ArrayList<>();

    @Override
    public int getAccountId() {
        return accountId;
    }

    @Override
    public int getUserId() {
        return userId;
    }

    @Override
    public AccountType getAccountType() {
        return accountType;
    }

    @Override
    public List<Transaction> getTransactions() {
        return transactions;
    }

    @Override
    public BigDecimal getBalance() {
        return balance;
    }

    @Override
    public void addTransaction(Transaction transaction) {
        if (transaction == null) {
            throw new IllegalArgumentException("Transaction cannot be null");
        }
        BigDecimal finalAmount  = transaction.getFinalAmount();

        if (transaction.isIncome()) {
            balance = balance.add(finalAmount );
        } else if (transaction.isExpense()) {
            balance = balance.subtract(finalAmount.abs());
        }
        transactions.add(transaction);
    }
}
