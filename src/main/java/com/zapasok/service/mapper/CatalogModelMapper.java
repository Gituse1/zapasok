package com.zapasok.service.mapper;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import com.zapasok.domain.Batch;
import com.zapasok.domain.Product;
import com.zapasok.domain.StockMovement;
import com.zapasok.domain.StockStatus;
import com.zapasok.domain.Supplier;
import com.zapasok.service.model.ProductModels.BatchItemResponse;
import com.zapasok.service.model.ProductModels.ProductDetailResponse;
import com.zapasok.service.model.ProductModels.ProductSummaryResponse;
import com.zapasok.service.model.ProductModels.ProductSupplierInfo;
import com.zapasok.service.model.ProductModels.StockMovementItemResponse;
import com.zapasok.service.model.ProductModels.UpsertProductRequest;
import com.zapasok.service.model.SupplierModels.SupplierResponse;
import com.zapasok.service.model.SupplierModels.UpsertSupplierRequest;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface CatalogModelMapper {

	SupplierResponse toSupplierResponse(Supplier supplier);

	@Mapping(target = "id", ignore = true)
	@Mapping(target = "archived", constant = "false")
	@Mapping(target = "name", expression = "java(request.name().strip())")
	@Mapping(target = "phone", expression = "java(request.phone().strip())")
	Supplier toSupplier(UpsertSupplierRequest request);

	@Mapping(target = "id", ignore = true)
	@Mapping(target = "archived", ignore = true)
	@Mapping(target = "name", expression = "java(request.name().strip())")
	@Mapping(target = "phone", expression = "java(request.phone().strip())")
	void updateSupplier(@MappingTarget Supplier target, UpsertSupplierRequest request);

	@Mapping(target = "id", ignore = true)
	@Mapping(target = "archived", constant = "false")
	@Mapping(target = "name", expression = "java(request.name().strip())")
	@Mapping(target = "dailyConsumption", source = "initialDailyConsumption")
	Product toProduct(UpsertProductRequest request);

	@Mapping(target = "id", ignore = true)
	@Mapping(target = "archived", ignore = true)
	@Mapping(target = "name", expression = "java(request.name().strip())")
	@Mapping(target = "dailyConsumption", source = "initialDailyConsumption")
	void updateProduct(@MappingTarget Product target, UpsertProductRequest request);

	@Mapping(target = "supplierName", source = "supplierName")
	ProductSummaryResponse toProductSummary(
			Product product,
			String supplierName,
			BigDecimal currentStock,
			BigDecimal daysRemaining,
			LocalDate nearestExpiryDate,
			StockStatus status
	);

	ProductSupplierInfo toProductSupplierInfo(Supplier supplier);

	BatchItemResponse toBatchItem(Batch batch, StockStatus status);

	StockMovementItemResponse toMovementItem(StockMovement movement);

	List<StockMovementItemResponse> toMovementItems(List<StockMovement> movements);

	@Mapping(target = "id", source = "product.id")
	@Mapping(target = "name", source = "product.name")
	ProductDetailResponse toProductDetail(
			Product product,
			ProductSupplierInfo supplier,
			BigDecimal currentStock,
			BigDecimal daysRemaining,
			StockStatus status,
			List<BatchItemResponse> batches,
			List<StockMovementItemResponse> recentMovements
	);

}
