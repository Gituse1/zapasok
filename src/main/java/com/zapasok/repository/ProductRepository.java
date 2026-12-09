package com.zapasok.repository;

import java.util.List;
import java.util.Optional;

import com.zapasok.domain.Product;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductRepository extends JpaRepository<Product, Long> {

	List<Product> findAllByArchivedFalseOrderByIdAsc();

	Optional<Product> findByIdAndArchivedFalse(Long id);

	boolean existsBySupplierIdAndArchivedFalse(Long supplierId);

}
