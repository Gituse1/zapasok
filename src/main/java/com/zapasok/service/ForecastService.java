package com.zapasok.service;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

import com.zapasok.domain.Batch;
import com.zapasok.domain.Category;
import com.zapasok.domain.Product;
import com.zapasok.domain.StockStatus;
import com.zapasok.domain.Supplier;
import com.zapasok.domain.Unit;
import com.zapasok.repository.BatchRepository;
import com.zapasok.repository.ProductRepository;
import com.zapasok.repository.SupplierRepository;
import com.zapasok.service.mapper.ForecastModelMapper;
import com.zapasok.service.model.ProductModels.ProductListResponse;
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

	public TodayResponse today() {
		List<Product> activeProducts = productRepository.findAllByArchivedFalseOrderByIdAsc();
		LocalDate today = LocalDate.now();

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

				lowStock.add(mapper.toLowStockAlert(product, daysRemaining, recommended, severity));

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
		var banner = mapper.toPurchaseBanner((int) distinctLowSuppliers, lowStock.size(), urgentNotice);
		var chart = mapper.toConsumptionChart(
				1L,
				"Молоко 3,2 %",
				Unit.L,
				new BigDecimal("6.0"),
				List.of(
						new ConsumptionPoint(today.minusDays(2), new BigDecimal("5.8")),
						new ConsumptionPoint(today.minusDays(1), new BigDecimal("6.2")),
						new ConsumptionPoint(today, new BigDecimal("6.0"))
				)
		);

		return mapper.toTodayResponse(
				Instant.now(),
				alertsCount,
				summary,
				expiringToday,
				useFirst,
				lowStock,
				banner,
				chart
		);
	}

	public ProductListResponse stockOverview(String search, Category category) {
		return catalogService.listProducts(search, category);
	}

}
