package com.zapasok.service.mapper;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import com.zapasok.domain.Batch;
import com.zapasok.domain.Product;
import com.zapasok.domain.StockStatus;
import com.zapasok.domain.Unit;
import com.zapasok.service.model.TodayModels.ConsumptionChart;
import com.zapasok.service.model.TodayModels.ConsumptionPoint;
import com.zapasok.service.model.TodayModels.ExpiringBatchAlert;
import com.zapasok.service.model.TodayModels.LowStockAlert;
import com.zapasok.service.model.TodayModels.PurchaseBanner;
import com.zapasok.service.model.TodayModels.TodayResponse;
import com.zapasok.service.model.TodayModels.TodaySummary;
import com.zapasok.service.model.TodayModels.UrgentPurchaseNotice;
import com.zapasok.service.model.TodayModels.UseFirstAlert;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ForecastModelMapper {

	@Mapping(target = "productId", source = "product.id")
	@Mapping(target = "productName", source = "product.name")
	@Mapping(target = "batchId", source = "batch.id")
	ExpiringBatchAlert toExpiringAlert(Product product, Batch batch, int daysOverdue);

	@Mapping(target = "productId", source = "product.id")
	@Mapping(target = "productName", source = "product.name")
	@Mapping(target = "batchId", source = "batch.id")
	@Mapping(target = "atRiskQuantity", source = "batch.remainingQuantity")
	@Mapping(target = "batchRemainingQuantity", source = "batch.remainingQuantity")
	UseFirstAlert toUseFirstAlert(Product product, Batch batch);

	@Mapping(target = "productId", source = "product.id")
	@Mapping(target = "productName", source = "product.name")
	LowStockAlert toLowStockAlert(
			Product product,
			BigDecimal daysRemaining,
			BigDecimal recommendedOrderQuantity,
			StockStatus status
	);

	@Mapping(target = "productId", source = "product.id")
	@Mapping(target = "productName", source = "product.name")
	UrgentPurchaseNotice toUrgentNotice(Product product, int supplierDeliveryDays, BigDecimal daysRemaining);

	TodaySummary toSummary(
			int expiringTodayCount,
			int useFirstCount,
			int lowStockCount,
			int totalProductsCount
	);

	PurchaseBanner toPurchaseBanner(int suppliersCount, int itemsCount, UrgentPurchaseNotice urgentNotice);

	ConsumptionChart toConsumptionChart(
			long productId,
			String productName,
			Unit unit,
			BigDecimal average7Days,
			List<ConsumptionPoint> points
	);

	TodayResponse toTodayResponse(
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
	);

}
