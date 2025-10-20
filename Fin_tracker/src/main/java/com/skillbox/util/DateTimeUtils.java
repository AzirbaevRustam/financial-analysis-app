package com.skillbox.util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public final class DateTimeUtils {

    private static final DateTimeFormatter ISO_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE_TIME;
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter DISPLAY_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public static LocalDateTime parseIsoDateTime(String dateTimeStr) {
        try {
            return LocalDateTime.parse(dateTimeStr, ISO_FORMATTER);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Неверный формат даты и времени: '" + dateTimeStr + "'. Ожидается: yyyy-MM-ddTHH:mm:ss");
        }
    }

    public static LocalDate parseDate(String dateStr) {
        if (dateStr == null || dateStr.trim().isEmpty()) {
            throw new IllegalArgumentException("Дата не может быть пустой");
        }

        String trimmedDate = dateStr.trim();
        try {
            return LocalDate.parse(trimmedDate, DATE_FORMATTER);
        } catch (DateTimeParseException e) {
            // Попробуем убрать возможные лишние символы
            String cleanDate = trimmedDate.replaceAll("[^0-9-]", "");
            if (!cleanDate.equals(trimmedDate)) {
                try {
                    return LocalDate.parse(cleanDate, DATE_FORMATTER);
                } catch (DateTimeParseException e2) {
                    // Если все равно не получается, выбросим оригинальную ошибку
                }
            }
            throw new IllegalArgumentException("Неверный формат даты: '" + dateStr + "'. Ожидается: ГГГГ-ММ-ДД (например: 2023-01-31)");
        }
    }

    public static String formatDisplayDateTime(LocalDateTime dateTime) {
        return dateTime.format(DISPLAY_FORMATTER);
    }

    public static String formatDisplayDate(LocalDate date) {
        return date.format(DATE_FORMATTER);
    }

    public static void validateDateRange(LocalDate startDate, LocalDate endDate) {
        if (startDate != null && endDate != null && startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("Начальная дата (" + startDate + ") не может быть позже конечной (" + endDate + ")");
        }
    }
}