package com.zapasok.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

import com.zapasok.domain.Batch;
import com.zapasok.domain.Category;
import com.zapasok.domain.Product;
import com.zapasok.domain.StockStatus;
import com.zapasok.domain.Supplier;
import com.zapasok.domain.exception.ConflictException;
import com.zapasok.domain.exception.NotFoundException;
import com.zapasok.repository.BatchRepository;
import com.zapasok.repository.ProductRepository;
import com.zapasok.repository.StockMovementRepository;
import com.zapasok.repository.SupplierRepository;
import com.zapasok.service.mapper.CatalogModelMapper;
import com.zapasok.service.model.ProductModels.BatchItemResponse;
import com.zapasok.service.model.ProductModels.ProductDetailResponse;
import com.zapasok.service.model.ProductModels.ProductListResponse;
import com.zapasok.service.model.ProductModels.ProductSummaryResponse;
import com.zapasok.service.model.ProductModels.ProductSupplierInfo;
import com.zapasok.service.model.ProductModels.StockMovementItemResponse;
import com.zapasok.service.model.ProductModels.UpsertProductRequest;
import com.zapasok.service.model.SupplierModels.SupplierListResponse;
import com.zapasok.service.model.SupplierModels.SupplierResponse;
import com.zapasok.service.model.SupplierModels.UpsertSupplierRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class CatalogService {

	private final ProductRepository productRepository;
	private final SupplierRepository supplierRepository;
	private final BatchRepository batchRepository;
	private final StockMovementRepository movementRepository;
	private final CatalogModelMapper mapper;

	public ProductListResponse listProducts(String search, Category category) {
		String query = search != null ? search.strip().toLowerCase(Locale.ROOT) : "";
		List<ProductSummaryResponse> allActive = productRepository.findAllByArchivedFalseOrderByIdAsc()
				.stream()
				.map(this::buildProductSummary)
				.toList();

		int attentionCount = (int) allActive.stream()
				.filter(p -> p.status() != StockStatus.OK)
				.count();

		List<ProductSummaryResponse> filtered = allActive.stream()
				.filter(p -> category == null || p.category() == category)
				.filter(p -> query.isEmpty() || p.name().toLowerCase(Locale.ROOT).contains(query))
				.toList();

		return new ProductListResponse(allActive.size(), attentionCount, filtered);
	}

	public ProductDetailResponse getProductDetail(long id) {
		Product product = requireActiveProduct(id);
		ProductSupplierInfo supplierInfo = supplierRepository.findById(product.getSupplierId())
				.map(mapper::toProductSupplierInfo)
				.orElse(new ProductSupplierInfo(product.getSupplierId(), "—", 1));

		List<Batch> activeBatches = batchRepository
				.findByProductIdAndRemainingQuantityGreaterThanOrderByExpiryDateAscIdAsc(product.getId(), BigDecimal.ZERO);

		BigDecimal currentStock = sumBatchRemaining(activeBatches);
		BigDecimal daysRemaining = calculateDaysRemaining(currentStock, product.getDailyConsumption());
		StockStatus productStatus = evaluateStockStatus(daysRemaining, findNearestExpiry(activeBatches));

		List<BatchItemResponse> batchDtos = activeBatches.stream()
				.map(b -> mapper.toBatchItem(b, evaluateBatchStatus(b.getExpiryDate())))
				.toList();

		List<StockMovementItemResponse> movementDtos = mapper.toMovementItems(
				movementRepository.findTop20ByProductIdOrderByCreatedAtDesc(product.getId())
		);

		return mapper.toProductDetail(
				product,
				supplierInfo,
				currentStock,
				daysRemaining,
				productStatus,
				batchDtos,
				movementDtos
		);
	}

	@Transactional
	public ProductSummaryResponse createProduct(UpsertProductRequest request) {
		requireActiveSupplier(request.supplierId());
		Product saved = productRepository.save(mapper.toProduct(request));
		return buildProductSummary(saved);
	}

	@Transactional
	public ProductSummaryResponse updateProduct(long id, UpsertProductRequest request) {
		Product existing = requireActiveProduct(id);
		requireActiveSupplier(request.supplierId());
		mapper.updateProduct(existing, request);
		return buildProductSummary(productRepository.save(existing));
	}

	@Transactional
	public void archiveProduct(long id) {
		Product existing = requireActiveProduct(id);
		existing.setArchived(true);
		productRepository.save(existing);
	}

	public SupplierListResponse listSuppliers() {
		List<SupplierResponse> items = supplierRepository.findAllByArchivedFalseOrderByIdAsc()
				.stream()
				.map(mapper::toSupplierResponse)
				.toList();
		return new SupplierListResponse(items);
	}

	@Transactional
	public SupplierResponse createSupplier(UpsertSupplierRequest request) {
		Supplier saved = supplierRepository.save(mapper.toSupplier(request));
		return mapper.toSupplierResponse(saved);
	}

	@Transactional
	public SupplierResponse updateSupplier(long id, UpsertSupplierRequest request) {
		Supplier existing = requireActiveSupplier(id);
		mapper.updateSupplier(existing, request);
		return mapper.toSupplierResponse(supplierRepository.save(existing));
	}

	@Transactional
	public void archiveSupplier(long id) {
		Supplier existing = requireActiveSupplier(id);
		if (productRepository.existsBySupplierIdAndArchivedFalse(id)) {
			throw new ConflictException(
					"SUPPLIER_HAS_ACTIVE_PRODUCTS",
					"Cannot archive supplier with active products assigned."
			);
		}
		existing.setArchived(true);
		supplierRepository.save(existing);
	}

	public Product requireActiveProduct(long id) {
		return productRepository.findByIdAndArchivedFalse(id)
				.orElseThrow(() -> new NotFoundException("Product not found."));
	}

	public Supplier requireActiveSupplier(long id) {
		return supplierRepository.findByIdAndArchivedFalse(id)
				.orElseThrow(() -> new NotFoundException("Supplier not found."));
	}

	public ProductSummaryResponse buildProductSummary(Product p) {
		String supplierName = supplierRepository.findById(p.getSupplierId())
				.map(Supplier::getName)
				.orElse("—");
		List<Batch> activeBatches = batchRepository
				.findByProductIdAndRemainingQuantityGreaterThanOrderByExpiryDateAscIdAsc(p.getId(), BigDecimal.ZERO);

		BigDecimal currentStock = sumBatchRemaining(activeBatches);
		BigDecimal daysRemaining = calculateDaysRemaining(currentStock, p.getDailyConsumption());
		LocalDate nearestExpiry = findNearestExpiry(activeBatches);
		StockStatus status = evaluateStockStatus(daysRemaining, nearestExpiry);

		return mapper.toProductSummary(p, supplierName, currentStock, daysRemaining, nearestExpiry, status);
	}

	public static BigDecimal sumBatchRemaining(List<Batch> batches) {
		return batches.stream()
				.map(Batch::getRemainingQuantity)
				.reduce(BigDecimal.ZERO, BigDecimal::add);
	}

	public static LocalDate findNearestExpiry(List<Batch> sortedFefoBatches) {
		return sortedFefoBatches.stream()
				.map(Batch::getExpiryDate)
				.filter(d -> d != null)
				.findFirst()
				.orElse(null);
	}

	public static BigDecimal calculateDaysRemaining(BigDecimal stock, BigDecimal dailyConsumption) {
		if (dailyConsumption == null || dailyConsumption.compareTo(BigDecimal.ZERO) <= 0) {
			return BigDecimal.ZERO;
		}
		return stock.divide(dailyConsumption, 1, RoundingMode.HALF_UP);
	}

	public static StockStatus evaluateStockStatus(BigDecimal daysRemaining, LocalDate nearestExpiry) {
		LocalDate today = LocalDate.now();
		if (nearestExpiry != null && nearestExpiry.isBefore(today)) {
			return StockStatus.EXPIRED;
		}
		if (daysRemaining.compareTo(new BigDecimal("3.0")) < 0) {
			return StockStatus.CRITICAL;
		}
		if (nearestExpiry != null && !nearestExpiry.isAfter(today.plusDays(1))) {
			return StockStatus.EXPIRING;
		}
		if (daysRemaining.compareTo(new BigDecimal("5.0")) < 0) {
			return StockStatus.LOW;
		}
		return StockStatus.OK;
	}

	private static StockStatus evaluateBatchStatus(LocalDate expiryDate) {
		if (expiryDate == null) {
			return StockStatus.OK;
		}
		LocalDate today = LocalDate.now();
		if (expiryDate.isBefore(today)) {
			return StockStatus.EXPIRED;
		}
		if (!expiryDate.isAfter(today.plusDays(1))) {
			return StockStatus.EXPIRING;
		}
		return StockStatus.OK;
	}

}
