package com.zapasok.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

import com.zapasok.domain.Batch;
import com.zapasok.domain.Category;
import com.zapasok.domain.MovementType;
import com.zapasok.domain.Product;
import com.zapasok.domain.Role;
import com.zapasok.domain.StockMovement;
import com.zapasok.domain.StockStatus;
import com.zapasok.domain.Supplier;
import com.zapasok.repository.BatchRepository;
import com.zapasok.repository.ProductRepository;
import com.zapasok.repository.StockMovementRepository;
import com.zapasok.repository.SupplierRepository;
import com.zapasok.security.UserContext;
import com.zapasok.service.mapper.ForecastModelMapper;
import com.zapasok.service.model.ProductModels.ProductListResponse;
import com.zapasok.service.model.TodayModels.ConsumptionChart;
import com.zapasok.service.model.TodayModels.ConsumptionPoint;
import com.zapasok.service.model.TodayModels.ExpiringBatchAlert;
import com.zapasok.service.model.TodayModels.LowStockAlert;
import com.zapasok.service.model.TodayModels.TodayResponse;
import com.zapasok.service.model.TodayModels.UrgentPurchaseNotice;
import com.zapasok.service.model.TodayModels.UseFirstAlert;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class ForecastService {

	private final CatalogService catalogService;
	private final ProductRepository productRepository;
	private final SupplierRepository supplierRepository;
	private final BatchRepository batchRepository;
	private final ForecastModelMapper mapper;
	private final Clock inventoryClock;
	private final UserContext userContext;
	private final StockMovementRepository movementRepository;

	public TodayResponse today() {
		List<Product> activeProducts = productRepository.findAllByArchivedFalseOrderByIdAsc();
		Instant updatedAt = inventoryClock.instant();
		LocalDate today = LocalDate.ofInstant(updatedAt, inventoryClock.getZone());
		boolean owner = userContext.getCurrentUser().getRole() == Role.OWNER;

		List<ExpiringBatchAlert> expiringToday = new ArrayList<>();
		List<UseFirstAlert> useFirst = new ArrayList<>();
		List<LowStockAlert> lowStock = new ArrayList<>();
		UrgentPurchaseNotice urgentNotice = null;

		for (Product product : activeProducts) {
			List<Batch> batches = batchRepository
					.findByProductIdAndRemainingQuantityGreaterThanOrderByExpiryDateAscIdAsc(product.getId(), BigDecimal.ZERO);

			for (Batch batch : batches) {
				if (batch.getExpiryDate() == null) {
					continue;
				}
				if (!batch.getExpiryDate().isAfter(today)) {
					int overdue = (int) Math.max(0, ChronoUnit.DAYS.between(batch.getExpiryDate(), today));
					expiringToday.add(mapper.toExpiringAlert(product, batch, overdue));
				} else if (!batch.getExpiryDate().isAfter(today.plusDays(3))) {
					useFirst.add(mapper.toUseFirstAlert(product, batch));
				}
			}

			BigDecimal stockQty = CatalogService.sumBatchRemaining(batches);
			BigDecimal daysRemaining = CatalogService.calculateDaysRemaining(stockQty, product.getDailyConsumption());
			if (daysRemaining.compareTo(new BigDecimal("5.0")) < 0) {
				StockStatus severity = daysRemaining.compareTo(new BigDecimal("3.0")) < 0
						? StockStatus.CRITICAL
						: StockStatus.LOW;
				int deliveryDays = supplierRepository.findById(product.getSupplierId())
						.map(Supplier::getDeliveryDays)
						.orElse(1);
				BigDecimal targetDays = BigDecimal.valueOf(deliveryDays + 7L);
				BigDecimal recommended = product.getDailyConsumption().multiply(targetDays).subtract(stockQty)
						.max(product.getPackageSize());

				lowStock.add(mapper.toLowStockAlert(product, daysRemaining, owner ? recommended : null, severity));

				if (urgentNotice == null && daysRemaining.compareTo(BigDecimal.valueOf(deliveryDays)) < 0) {
					urgentNotice = mapper.toUrgentNotice(product, deliveryDays, daysRemaining);
				}
			}
		}

		int alertsCount = expiringToday.size() + useFirst.size() + lowStock.size();
		long distinctLowSuppliers = activeProducts.stream()
				.filter(p -> lowStock.stream().anyMatch(ls -> ls.productId() == p.getId()))
				.map(Product::getSupplierId)
				.distinct()
				.count();

		var summary = mapper.toSummary(expiringToday.size(), useFirst.size(), lowStock.size(), activeProducts.size());
		var banner = owner && !lowStock.isEmpty()
				? mapper.toPurchaseBanner((int) distinctLowSuppliers, lowStock.size(), urgentNotice)
				: null;

		return mapper.toTodayResponse(
				updatedAt,
				today,
				inventoryClock.getZone().getId(),
				alertsCount,
				summary,
				expiringToday,
				useFirst,
				lowStock,
				banner,
				consumptionChart(activeProducts, today)
		);
	}

	private ConsumptionChart consumptionChart(List<Product> products, LocalDate today) {
		var zone = inventoryClock.getZone();
		Instant start = today.minusDays(14).atStartOfDay(zone).toInstant();
		Instant end = today.atStartOfDay(zone).toInstant();
		var usage = movementRepository.findByTypeAndCreatedAtGreaterThanEqualAndCreatedAtLessThan(
				MovementType.USED, start, end);
		Map<Long, TreeMap<LocalDate, BigDecimal>> dailyTotals = usage.stream().collect(Collectors.groupingBy(
				StockMovement::getProductId,
				Collectors.toMap(m -> LocalDate.ofInstant(m.getCreatedAt(), zone),
						StockMovement::getQuantity, BigDecimal::add, TreeMap::new)));

		// Products are ordered by ID. Missing dates are unknown, not zero consumption.
		for (Product product : products) {
			var totals = dailyTotals.get(product.getId());
			if (totals == null || totals.size() != 14) {
				continue;
			}
			var points = totals.entrySet().stream()
					.map(e -> new ConsumptionPoint(e.getKey(), e.getValue()))
					.toList();
			var average = totals.tailMap(today.minusDays(7)).values().stream()
					.reduce(BigDecimal.ZERO, BigDecimal::add)
					.divide(BigDecimal.valueOf(7), 3, RoundingMode.HALF_UP);
			return mapper.toConsumptionChart(product.getId(), product.getName(), product.getUnit(), average, points);
		}
		return null;
	}

	public ProductListResponse stockOverview(String search, Category category) {
		return catalogService.listProducts(search, category);
	}

}
