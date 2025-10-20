package com.skillbox.data.model;

import com.skillbox.controller.dto.TransactionFilterDto;
import com.skillbox.controller.option.AggregateOption;
import com.skillbox.controller.option.GroupOption;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Класс, хранящий результаты расчета аналитики транзакций
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Analytic {
    private LocalDateTime calculationDate;
    private TransactionFilterDto filters;
    private GroupOption grouping;
    private AggregateOption aggregation;
    private Map<String, Object> data = new HashMap<>();

    public Analytic(TransactionFilterDto filters, GroupOption grouping,
                    AggregateOption aggregation, Map<String, Object> data) {
        this.calculationDate = LocalDateTime.now();
        this.filters = filters;
        this.grouping = grouping;
        this.aggregation = aggregation;
        this.data = data;
    }

    public void addResult(String group, Object value) {
        data.put(group, value);
    }

    public Object getResult(String group) {
        return data.get(group);
    }

    public BigDecimal getResultAsBigDecimal(String group) {
        Object value = data.get(group);
        if (value == null) {
            return null;
        }
        if (value instanceof BigDecimal) {
            return (BigDecimal) value;
        }
        if (value instanceof Number) {
            return BigDecimal.valueOf(((Number) value).doubleValue());
        }
        return null;
    }

    public String toFormattedString() {

        StringBuilder result = new StringBuilder();
        result.append("==================================================\n");
        result.append("Дата: ").append(formatDate(calculationDate)).append("\n");
        result.append("Имя: '").append(getAnalysisName()).append("'\n");
        result.append("Фильтр: ").append(formatFilters()).append("\n");
        result.append("---\n");
        result.append("Аналитика:\n\n");

        if (isEmpty()) {
            result.append("Нет данных для отображения\n");
        } else {
            for (Map.Entry<String, Object> entry : data.entrySet()) {
                result.append(entry.getKey()).append(": ").append(formatValue(entry.getValue())).append("\n");
            }
        }
        return result.toString();
    }

    public boolean isEmpty() {
        if (data == null || data.isEmpty()) {
            return true;
        } else {
            return false;
        }
    }

    private String formatDate(LocalDateTime date) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        return date.format(formatter);
    }

    private String getAnalysisName() {
        String groupName = grouping != null ? grouping.toString() : "без группировки";
        String aggName = aggregation != null ? aggregation.toString() : "суммирование";
        return String.format("группировка по %s (функция %s)", groupName, aggName);
    }

    private String formatFilters() {
        if (filters == null) {
            return "фильтры не заданы";
        }
        List<String> filterParts = new ArrayList<>();

        if (filters.getStartDate() != null) {
            filterParts.add("начальная дата — " + filters.getStartDate().toString());
        }
        if (filters.getEndDate() != null) {
            filterParts.add("конечная дата — " + filters.getEndDate().toString());
        }
        if (filters.getMinAmount() != null) {
            filterParts.add("минимальная сумма — " + formatValue(filters.getMinAmount()));
        }
        if (filters.getMaxAmount() != null) {
            filterParts.add("максимальная сумма — " + formatValue(filters.getMaxAmount()));
        }

        return filterParts.isEmpty() ?
                "фильтры не заданы" :
                String.join(", ", filterParts);
    }

    private String formatValue(Object value) {
        if (value == null) {
            return "0";
        }

        if (value instanceof Number) {
            double doubleValue = ((Number) value).doubleValue();

            if (doubleValue == (long) doubleValue) {
                return String.valueOf((long) doubleValue);
            } else {
                return String.format("%.2f", doubleValue).replace(",", ".");
            }
        }
        return value.toString();
    }
}
