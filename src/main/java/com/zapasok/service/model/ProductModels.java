package com.zapasok.service.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import com.zapasok.domain.Category;
import com.zapasok.domain.MovementType;
import com.zapasok.domain.StockStatus;
import com.zapasok.domain.Unit;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public final class ProductModels {

	private ProductModels() {
	}

	public record ProductSummaryResponse(
			long id,
			String name,
			Category category,
			Unit unit,
			long supplierId,
			String supplierName,
			Integer defaultShelfLifeDays,
			BigDecimal packageSize,
			BigDecimal currentStock,
			BigDecimal dailyConsumption,
			BigDecimal daysRemaining,
			LocalDate nearestExpiryDate,
			StockStatus status
	) {
	}

	public record ProductListResponse(
			int totalCount,
			int attentionCount,
			List<ProductSummaryResponse> items
	) {
	}

	public record ProductSupplierInfo(
			long id,
			String name,
			int deliveryDays
	) {
	}

	public record BatchItemResponse(
			long id,
			LocalDate receivedDate,
			LocalDate expiryDate,
			BigDecimal remainingQuantity,
			BigDecimal initialQuantity,
			StockStatus status
	) {
	}

	public record StockMovementItemResponse(
			long id,
			MovementType type,
			BigDecimal quantity,
			Instant createdAt,
			String performedBy
	) {
	}

	public record ProductDetailResponse(
			long id,
			String name,
			Category category,
			Unit unit,
			Integer defaultShelfLifeDays,
			BigDecimal packageSize,
			ProductSupplierInfo supplier,
			BigDecimal currentStock,
			BigDecimal dailyConsumption,
			BigDecimal daysRemaining,
			StockStatus status,
			List<BatchItemResponse> batches,
			List<StockMovementItemResponse> recentMovements
	) {
	}

	public record UpsertProductRequest(
			@NotBlank(message = "REQUIRED")
			@Size(max = 120, message = "TOO_LONG")
			String name,
			@NotNull(message = "REQUIRED")
			Category category,
			@NotNull(message = "REQUIRED")
			Unit unit,
			@NotNull(message = "REQUIRED")
			@Positive(message = "INVALID_FORMAT")
			Long supplierId,
			@Positive(message = "INVALID_FORMAT")
			Integer defaultShelfLifeDays,
			@NotNull(message = "REQUIRED")
			@Positive(message = "INVALID_FORMAT")
			BigDecimal packageSize,
			@NotNull(message = "REQUIRED")
			@PositiveOrZero(message = "INVALID_FORMAT")
			BigDecimal initialDailyConsumption
	) {
	}

}
