package com.zapasok.service.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import com.zapasok.domain.Unit;

public final class PurchaseModels {

	private PurchaseModels() {
	}

	public record PurchaseItemResponse(
			long productId,
			String productName,
			BigDecimal quantity,
			Unit unit,
			boolean urgent
	) {
	}

	public record SupplierPurchaseCardResponse(
			long supplierId,
			String supplierName,
			String phone,
			int deliveryDays,
			List<PurchaseItemResponse> items,
			String formattedMessage
	) {
	}

	public record PurchasePlanResponse(
			Instant generatedAt,
			int suppliersCount,
			int itemsCount,
			List<SupplierPurchaseCardResponse> suppliers
	) {
	}

}
