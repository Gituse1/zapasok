package com.zapasok.repository;

import java.util.List;

import com.zapasok.domain.StockMovement;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StockMovementRepository extends JpaRepository<StockMovement, Long> {

	List<StockMovement> findTop20ByProductIdOrderByCreatedAtDesc(Long productId);

}
