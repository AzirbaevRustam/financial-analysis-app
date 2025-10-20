package com.skillbox.data.repository;

import com.skillbox.data.model.Account;
import com.skillbox.data.model.AccountType;
import com.skillbox.exception.FileProcessingException;

import java.io.BufferedReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

public class AccountRepositoryData implements AccountRepository {
    private String filename;

    public AccountRepositoryData(String filename) {
        this.filename = filename;
    }

    @Override
    public List<Account> readAll() {
        try (BufferedReader reader = Files.newBufferedReader(Path.of(filename))) {
            return reader.lines()
                    .filter(line -> line != null && !line.trim().isEmpty())
                    .map(line -> line.split(","))
                    .filter(parts -> parts.length == 3)
                    .map(parts -> {
                        try {
                            int accountId = Integer.parseInt(parts[0].trim());
                            int accountTypeCode = Integer.parseInt(parts[1].trim());
                            int userId = Integer.parseInt(parts[2].trim());

                            AccountType accountType = AccountType.of(accountTypeCode);
                            if (accountType == null) {
                                System.err.println("Неизвестный тип счета: " + accountTypeCode);
                                return null;
                            }
                            return new Account(accountId, userId, accountType,
                                    BigDecimal.ZERO, new ArrayList<>());

                        } catch (NumberFormatException e) {
                            System.err.println("Ошибка парсинга данных счета: " + String.join(",", parts));
                            return null;
                        }
                    })
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());

        } catch (IOException e) {
            throw new FileProcessingException("Ошибка чтения файла счетов: " + filename, e);
        }
    }
}