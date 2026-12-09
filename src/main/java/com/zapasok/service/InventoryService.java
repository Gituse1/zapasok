package com.zapasok.service;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.zapasok.domain.Batch;
import com.zapasok.domain.MovementType;
import com.zapasok.domain.Product;
import com.zapasok.domain.StockMovement;
import com.zapasok.domain.StockStatus;
import com.zapasok.domain.exception.ValidationFailedException;
import com.zapasok.repository.BatchRepository;
import com.zapasok.repository.StockMovementRepository;
import com.zapasok.security.UserContext;
import com.zapasok.service.mapper.InventoryModelMapper;
import com.zapasok.service.model.InventoryModels.CreateReceiptRequest;
import com.zapasok.service.model.InventoryModels.ReceiptResponse;
import com.zapasok.service.model.InventoryModels.ShiftCloseItemRequest;
import com.zapasok.service.model.InventoryModels.ShiftCloseRequest;
import com.zapasok.service.model.InventoryModels.ShiftCloseResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
@RequiredArgsConstructor
public class InventoryService {

	private final CatalogService catalogService;
	private final BatchRepository batchRepository;
	private final StockMovementRepository movementRepository;
	private final UserContext userContext;
	private final InventoryModelMapper mapper;

	public ReceiptResponse receive(CreateReceiptRequest request) {
		String performedBy = userContext.getCurrentDisplayName();
		Product product = catalogService.requireActiveProduct(request.productId());
		if (request.expiryDate() != null && request.expiryDate().isBefore(request.receivedDate())) {
			throw new ValidationFailedException(
					"Expiry date cannot precede received date.",
					Map.of("expiryDate", List.of("INVALID_FORMAT"))
			);
		}

		Batch savedBatch = batchRepository.save(mapper.toNewBatch(request));
		StockMovement savedMovement = movementRepository.save(mapper.toMovement(
				product.getId(),
				savedBatch.getId(),
				MovementType.RECEIVED,
				request.quantity(),
				Instant.now(),
				performedBy
		));

		List<Batch> activeBatches = batchRepository
				.findByProductIdAndRemainingQuantityGreaterThanOrderByExpiryDateAscIdAsc(product.getId(), BigDecimal.ZERO);
		BigDecimal newStock = CatalogService.sumBatchRemaining(activeBatches);
		BigDecimal daysRemaining = CatalogService.calculateDaysRemaining(newStock, product.getDailyConsumption());
		LocalDate nearestExpiry = CatalogService.findNearestExpiry(activeBatches);
		StockStatus status = CatalogService.evaluateStockStatus(daysRemaining, nearestExpiry);

		return mapper.toReceiptResponse(savedBatch, savedMovement, newStock, daysRemaining, status);
	}

	public ShiftCloseResponse closeShift(ShiftCloseRequest request) {
		String performedBy = userContext.getCurrentDisplayName();
		Map<String, List<String>> errors = new LinkedHashMap<>();
		List<ShiftCloseItemRequest> items = request.items();

		for (int i = 0; i < items.size(); i++) {
			ShiftCloseItemRequest item = items.get(i);
			Product product = catalogService.requireActiveProduct(item.productId());
			List<Batch> activeBatches = batchRepository
					.findByProductIdAndRemainingQuantityGreaterThanOrderByExpiryDateAscIdAsc(product.getId(), BigDecimal.ZERO);
			BigDecimal available = CatalogService.sumBatchRemaining(activeBatches);
			BigDecimal totalWriteOff = item.usedQuantity().add(item.spoiledQuantity());
			if (totalWriteOff.compareTo(available) > 0) {
				errors.put("items[" + i + "].usedQuantity", List.of("INVALID_FORMAT"));
			}
		}

		if (!errors.isEmpty()) {
			throw new ValidationFailedException("Write-off exceeds available stock.", errors);
		}

		Instant now = Instant.now();
		int spoiledPositions = 0;

		for (ShiftCloseItemRequest item : items) {
			if (item.usedQuantity().compareTo(BigDecimal.ZERO) > 0) {
				allocateFefoWriteOff(item.productId(), item.usedQuantity(), MovementType.USED, performedBy, now);
			}
			if (item.spoiledQuantity().compareTo(BigDecimal.ZERO) > 0) {
				allocateFefoWriteOff(item.productId(), item.spoiledQuantity(), MovementType.SPOILED, performedBy, now);
				spoiledPositions++;
			}
		}

		return new ShiftCloseResponse(now, performedBy, items.size(), spoiledPositions);
	}

	private void allocateFefoWriteOff(
			Long productId,
			BigDecimal quantityToDeduct,
			MovementType movementType,
			String performedBy,
			Instant timestamp
	) {
		List<Batch> activeBatches = batchRepository
				.findByProductIdAndRemainingQuantityGreaterThanOrderByExpiryDateAscIdAsc(productId, BigDecimal.ZERO);

		BigDecimal remaining = quantityToDeduct;
		for (Batch batch : activeBatches) {
			if (remaining.compareTo(BigDecimal.ZERO) <= 0) {
				break;
			}
			BigDecimal deduction = remaining.min(batch.getRemainingQuantity());
			batch.setRemainingQuantity(batch.getRemainingQuantity().subtract(deduction));
			batchRepository.save(batch);

			movementRepository.save(mapper.toMovement(
					productId,
					batch.getId(),
					movementType,
					deduction,
					timestamp,
					performedBy
			));

			remaining = remaining.subtract(deduction);
		}
	}

}
