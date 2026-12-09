package com.zapasok.service.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import com.zapasok.domain.StockStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

public final class InventoryModels {

	private InventoryModels() {
	}

	public record CreateReceiptRequest(
			@NotNull(message = "REQUIRED")
			@Positive(message = "INVALID_FORMAT")
			Long productId,
			@NotNull(message = "REQUIRED")
			@Positive(message = "INVALID_FORMAT")
			BigDecimal quantity,
			@NotNull(message = "REQUIRED")
			LocalDate receivedDate,
			LocalDate expiryDate
	) {
	}

	public record ReceiptResponse(
			long batchId,
			long movementId,
			long productId,
			BigDecimal newStock,
			BigDecimal daysRemaining,
			StockStatus status
	) {
	}

	public record ShiftCloseItemRequest(
			@NotNull(message = "REQUIRED")
			@Positive(message = "INVALID_FORMAT")
			Long productId,
			@NotNull(message = "REQUIRED")
			@PositiveOrZero(message = "INVALID_FORMAT")
			BigDecimal usedQuantity,
			@NotNull(message = "REQUIRED")
			@PositiveOrZero(message = "INVALID_FORMAT")
			BigDecimal spoiledQuantity
	) {
	}

	public record ShiftCloseRequest(
			@NotEmpty(message = "REQUIRED")
			@Valid
			List<ShiftCloseItemRequest> items
	) {
	}

	public record ShiftCloseResponse(
			Instant closedAt,
			String performedBy,
			int processedItemsCount,
			int spoiledItemsCount
	) {
	}

}
