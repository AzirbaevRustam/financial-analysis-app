package com.skillbox.data.repository;

import com.skillbox.data.model.Transaction;
import com.skillbox.exception.FileProcessingException;
import com.skillbox.factory.TransactionFactory;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public class TransactionRepositoryData implements TransactionRepository {
    private String filename;

    public TransactionRepositoryData(String filename) {
        this.filename = filename;
    }

    @Override
    public List<Transaction> readAll() {
        try (BufferedReader reader = Files.newBufferedReader(Path.of(filename))) {
            return reader.lines()
                    .filter(line -> line != null && !line.trim().isEmpty())
                    .map(line -> line.split(","))
                    .filter(parts -> parts.length >= 6)
                    .map(parts -> {
                        try {
                            return TransactionFactory.createTransaction(parts);
                        } catch (Exception e) {
                            System.err.println("Ошибка создания транзакции из данных: " + String.join(",", parts));
                            System.err.println("Причина: " + e.getMessage());
                            return null;
                        }
                    })
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());

        } catch (IOException e) {
            throw new FileProcessingException("Ошибка чтения файла транзакций: " + filename, e);
        }
    }
}