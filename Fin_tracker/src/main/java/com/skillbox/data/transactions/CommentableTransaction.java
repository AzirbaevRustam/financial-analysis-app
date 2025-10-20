package com.skillbox.data.transactions;

import com.skillbox.data.model.Commentable;
import com.skillbox.data.model.Transaction;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class CommentableTransaction extends Transaction implements Commentable {
    private List<String> comments;

    public CommentableTransaction(int accountId, int transactionId,
                                  LocalDateTime dateTime, String category,
                                  BigDecimal amount, List<String> comments) {
        super(accountId, transactionId, dateTime, category, amount, "Commentable");
        this.comments = comments != null ? comments : new ArrayList<>();
    }

    @Override
    public BigDecimal getFinalAmount() {
        return getAmount();
    }

    @Override
    public List<String> getComments() {
        return comments;
    }
}