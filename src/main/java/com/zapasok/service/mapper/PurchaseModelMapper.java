package com.zapasok.service.mapper;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import com.zapasok.domain.Product;
import com.zapasok.domain.Supplier;
import com.zapasok.service.model.PurchaseModels.PurchaseItemResponse;
import com.zapasok.service.model.PurchaseModels.PurchasePlanResponse;
import com.zapasok.service.model.PurchaseModels.SupplierPurchaseCardResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface PurchaseModelMapper {

	@Mapping(target = "productId", source = "product.id")
	@Mapping(target = "productName", source = "product.name")
	PurchaseItemResponse toPurchaseItem(Product product, BigDecimal quantity, boolean urgent);

	@Mapping(target = "supplierId", source = "supplier.id")
	@Mapping(target = "supplierName", source = "supplier.name")
	SupplierPurchaseCardResponse toSupplierCard(
			Supplier supplier,
			List<PurchaseItemResponse> items,
			String formattedMessage
	);

	PurchasePlanResponse toPurchasePlan(
			Instant generatedAt,
			int suppliersCount,
			int itemsCount,
			List<SupplierPurchaseCardResponse> suppliers
	);

}
