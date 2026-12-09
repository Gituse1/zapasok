package com.zapasok.service.mapper;

import java.math.BigDecimal;
import java.time.Instant;

import com.zapasok.domain.Batch;
import com.zapasok.domain.MovementType;
import com.zapasok.domain.StockMovement;
import com.zapasok.domain.StockStatus;
import com.zapasok.service.model.InventoryModels.CreateReceiptRequest;
import com.zapasok.service.model.InventoryModels.ReceiptResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface InventoryModelMapper {

	@Mapping(target = "id", ignore = true)
	@Mapping(target = "initialQuantity", source = "quantity")
	@Mapping(target = "remainingQuantity", source = "quantity")
	Batch toNewBatch(CreateReceiptRequest request);

	@Mapping(target = "id", ignore = true)
	StockMovement toMovement(
			Long productId,
			Long batchId,
			MovementType type,
			BigDecimal quantity,
			Instant createdAt,
			String performedBy
	);

	@Mapping(target = "batchId", source = "batch.id")
	@Mapping(target = "movementId", source = "movement.id")
	@Mapping(target = "productId", source = "batch.productId")
	ReceiptResponse toReceiptResponse(
			Batch batch,
			StockMovement movement,
			BigDecimal newStock,
			BigDecimal daysRemaining,
			StockStatus status
	);

}
