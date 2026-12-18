package shelfwise.service;

import shelfwise.model.LibraryRequest;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * One entry in the processing history (used by StatisticsService).
 *
 * @param request  the request that was processed
 * @param success  true if it went through
 * @param deskName desk that handled it ("-" if none)
 * @param income   money added to the budget (0 on failure)
 * @param time     when it was processed
 * @param message  short result / error text
 */
public record ProcessedRecord(LibraryRequest request,
                              boolean success,
                              String deskName,
                              BigDecimal income,
                              LocalDateTime time,
                              String message) {
}
