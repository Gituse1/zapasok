package com.zapasok.repository;

import java.util.List;
import java.util.Optional;

import com.zapasok.domain.Supplier;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SupplierRepository extends JpaRepository<Supplier, Long> {

	List<Supplier> findAllByArchivedFalseOrderByIdAsc();

	Optional<Supplier> findByIdAndArchivedFalse(Long id);

}
