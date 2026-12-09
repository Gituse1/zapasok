package com.zapasok.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.zapasok.domain.Batch;
import com.zapasok.domain.Product;
import com.zapasok.domain.Supplier;
import com.zapasok.repository.BatchRepository;
import com.zapasok.repository.ProductRepository;
import com.zapasok.repository.SupplierRepository;
import com.zapasok.service.mapper.PurchaseModelMapper;
import com.zapasok.service.model.PurchaseModels.PurchaseItemResponse;
import com.zapasok.service.model.PurchaseModels.PurchasePlanResponse;
import com.zapasok.service.model.PurchaseModels.SupplierPurchaseCardResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class PurchaseService {

	private final ProductRepository productRepository;
	private final SupplierRepository supplierRepository;
	private final BatchRepository batchRepository;
	private final PurchaseModelMapper mapper;

	public PurchasePlanResponse plan() {
		Map<Long, List<PurchaseItemResponse>> itemsBySupplier = new LinkedHashMap<>();

		for (Product product : productRepository.findAllByArchivedFalseOrderByIdAsc()) {
			Supplier supplier = supplierRepository.findByIdAndArchivedFalse(product.getSupplierId()).orElse(null);
			if (supplier == null || product.getDailyConsumption().compareTo(BigDecimal.ZERO) <= 0) {
				continue;
			}

			List<Batch> activeBatches = batchRepository
					.findByProductIdAndRemainingQuantityGreaterThanOrderByExpiryDateAscIdAsc(product.getId(), BigDecimal.ZERO);
			BigDecimal currentStock = CatalogService.sumBatchRemaining(activeBatches);
			BigDecimal daysRemaining = CatalogService.calculateDaysRemaining(currentStock, product.getDailyConsumption());

			BigDecimal targetStock = product.getDailyConsumption()
					.multiply(BigDecimal.valueOf(supplier.getDeliveryDays() + 7L));
			BigDecimal rawOrder = targetStock.subtract(currentStock);

			if (rawOrder.compareTo(BigDecimal.ZERO) > 0) {
				BigDecimal pkg = product.getPackageSize();
				BigDecimal roundedQty = rawOrder.divide(pkg, 0, RoundingMode.CEILING).multiply(pkg);
				boolean urgent = daysRemaining.compareTo(BigDecimal.valueOf(supplier.getDeliveryDays())) < 0;

				itemsBySupplier.computeIfAbsent(supplier.getId(), ignored -> new ArrayList<>())
						.add(mapper.toPurchaseItem(product, roundedQty, urgent));
			}
		}

		List<SupplierPurchaseCardResponse> cards = itemsBySupplier.entrySet().stream()
				.map(entry -> supplierRepository.findById(entry.getKey())
						.map(s -> mapper.toSupplierCard(s, entry.getValue(), formatOrderMessage(s, entry.getValue())))
						.orElse(null))
				.filter(c -> c != null)
				.toList();

		int totalItems = cards.stream().mapToInt(c -> c.items().size()).sum();
		return mapper.toPurchasePlan(Instant.now(), cards.size(), totalItems, cards);
	}

	public String csvFileName() {
		return "purchase-" + LocalDate.now() + ".csv";
	}

	public String toCsv() {
		PurchasePlanResponse plan = plan();
		StringBuilder sb = new StringBuilder();
		sb.append("Постачальник,Телефон,Днів доставки,Продукт,Кількість,Одиниця,Терміново\n");
		for (SupplierPurchaseCardResponse supplier : plan.suppliers()) {
			for (PurchaseItemResponse item : supplier.items()) {
				sb.append(escapeCsv(supplier.supplierName())).append(',')
						.append(escapeCsv(supplier.phone())).append(',')
						.append(supplier.deliveryDays()).append(',')
						.append(escapeCsv(item.productName())).append(',')
						.append(item.quantity().stripTrailingZeros().toPlainString()).append(',')
						.append(item.unit().getLabelUk()).append(',')
						.append(item.urgent() ? "Так" : "Ні")
						.append('\n');
			}
		}
		return sb.toString();
	}

	private static String formatOrderMessage(Supplier supplier, List<PurchaseItemResponse> items) {
		StringBuilder sb = new StringBuilder("Добрий день! Замовлення для кав’ярні «Сім зерен»:\n\n");
		for (PurchaseItemResponse item : items) {
			sb.append("• ").append(item.productName())
					.append(" — ")
					.append(item.quantity().stripTrailingZeros().toPlainString())
					.append(' ').append(item.unit().getLabelUk())
					.append('\n');
		}
		if (supplier.getDeliveryNote() != null && !supplier.getDeliveryNote().isBlank()) {
			sb.append('\n').append(supplier.getDeliveryNote()).append(". Дякуємо!");
		} else {
			sb.append("\nДякуємо!");
		}
		return sb.toString();
	}

	private static String escapeCsv(String value) {
		if (value == null) {
			return "";
		}
		return "\"" + value.replace("\"", "\"\"") + "\"";
	}

}
