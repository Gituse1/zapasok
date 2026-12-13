package com.zapasok.service.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import com.zapasok.domain.StockStatus;
import com.zapasok.domain.Unit;

public final class TodayModels {

	private TodayModels() {
	}

	public record TodaySummary(
			int expiringTodayCount,
			int useFirstCount,
			int lowStockCount,
			int totalProductsCount
	) {
	}

	public record ExpiringBatchAlert(
			long productId,
			String productName,
			long batchId,
			BigDecimal remainingQuantity,
			Unit unit,
			LocalDate receivedDate,
			LocalDate expiryDate,
			int daysOverdue
	) {
	}

	public record UseFirstAlert(
			long productId,
			String productName,
			long batchId,
			BigDecimal atRiskQuantity,
			BigDecimal batchRemainingQuantity,
			Unit unit,
			LocalDate expiryDate
	) {
	}

	public record LowStockAlert(
			long productId,
			String productName,
			BigDecimal daysRemaining,
			BigDecimal recommendedOrderQuantity,
			Unit unit,
			StockStatus status
	) {
	}

	public record UrgentPurchaseNotice(
			long productId,
			String productName,
			int supplierDeliveryDays,
			BigDecimal daysRemaining
	) {
	}

	public record PurchaseBanner(
			int suppliersCount,
			int itemsCount,
			UrgentPurchaseNotice urgentNotice
	) {
	}

	public record ConsumptionPoint(
			LocalDate date,
			BigDecimal usedQuantity
	) {
	}

	public record ConsumptionChart(
			long productId,
			String productName,
			Unit unit,
			BigDecimal average7Days,
			List<ConsumptionPoint> points
	) {
	}

	public record TodayResponse(
			Instant updatedAt,
			LocalDate businessDate,
			String businessTimeZone,
			int alertsCount,
			TodaySummary summary,
			List<ExpiringBatchAlert> expiringToday,
			List<UseFirstAlert> useFirst,
			List<LowStockAlert> lowStock,
			PurchaseBanner purchaseBanner,
			ConsumptionChart consumptionChart
	) {
	}

}
