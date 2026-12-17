package shelfwise.service;

import shelfwise.model.Book;
import shelfwise.model.RequestType;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

public class StatisticsService {

    public long countProcessed(List<ProcessedRecord> history) {
        return history.stream().filter(ProcessedRecord::success).count();
    }

    public long countFailed(List<ProcessedRecord> history) {
        return history.stream().filter(r -> !r.success()).count();
    }

    public BigDecimal totalIncome(List<ProcessedRecord> history) {
        return history.stream()
                .filter(ProcessedRecord::success)
                .map(ProcessedRecord::income)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public Map<RequestType, Long> processedPerType(List<ProcessedRecord> history) {
        return history.stream()
                .filter(ProcessedRecord::success)
                .collect(Collectors.groupingBy(r -> r.request().getType(),
                        () -> new EnumMap<>(RequestType.class), Collectors.counting()));
    }

    public Optional<Map.Entry<String, Long>> mostRequestedBook(List<ProcessedRecord> history) {
        return history.stream()
                .flatMap(r -> r.request().getRequiredCopies().keySet().stream())
                .collect(Collectors.groupingBy(Book::title, Collectors.counting()))
                .entrySet().stream()
                .max(Map.Entry.<String, Long>comparingByValue().thenComparing(Map.Entry.comparingByKey(Comparator.reverseOrder())));
    }

    public List<String> lowStockTitles(InventoryManager inv) {
        return inv.snapshot().entrySet().stream()
                .filter(e -> e.getValue() < 2)
                .map(e -> e.getKey().title() + " (" + e.getValue() + ")")
                .sorted()
                .toList();
    }

        public List<String> buildReport(List<ProcessedRecord> history, InventoryManager inv) {
        List<String> out = new ArrayList<>();
        out.add("Processed requests : " + countProcessed(history));
        out.add("Failed requests    : " + countFailed(history));
        out.add("Total income       : $" + totalIncome(history).setScale(2, java.math.RoundingMode.HALF_UP));
        out.add("Processed per type :");
        Map<RequestType, Long> perType = processedPerType(history);
        if (perType.isEmpty()) out.add("   (none yet)");
        perType.forEach((t, c) -> out.add("   " + t + ": " + c));
        out.add("Most requested book: " + mostRequestedBook(history)
                .map(e -> e.getKey() + " (" + e.getValue() + " requests)").orElse("n/a"));
        List<String> low = lowStockTitles(inv);
        out.add("Books with < 2 copies: " + (low.isEmpty() ? "none" : String.join(", ", low)));
        return out;
    }
}
