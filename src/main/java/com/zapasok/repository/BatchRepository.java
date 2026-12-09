package com.zapasok.repository;

import java.math.BigDecimal;
import java.util.List;

import com.zapasok.domain.Batch;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BatchRepository extends JpaRepository<Batch, Long> {

	/** Повертає активні партії продукту (remainingQuantity > threshold), відсортовані за FEFO (найближчий expiryDate першим). */
	List<Batch> findByProductIdAndRemainingQuantityGreaterThanOrderByExpiryDateAscIdAsc(
			Long productId,
			BigDecimal minQuantity
	);

}
