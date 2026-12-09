package com.zapasok.repository;

import com.zapasok.AbstractIntegrationTest;
import com.zapasok.domain.Batch;
import com.zapasok.domain.Category;
import com.zapasok.domain.Product;
import com.zapasok.domain.Supplier;
import com.zapasok.domain.Unit;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class BatchRepositoryTest extends AbstractIntegrationTest {

    @Autowired
    private SupplierRepository supplierRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private BatchRepository batchRepository;

    @Test
    void givenBatchesWithDifferentExpiriesAndZeroRemaining_findFefo_shouldOrderExpiryAscWithNullLastAndFilterDepleted() {
        Supplier supplier = supplierRepository.save(TestResources.supplier());
        Product product = productRepository.save(TestResources.product(supplier.getId()));

        LocalDate today = LocalDate.now();
        Batch nullExpiry = batchRepository.save(TestResources.batch(product.getId(), today, null, "5.000"));
        Batch laterBatch = batchRepository.save(TestResources.batch(product.getId(), today, today.plusDays(10), "5.000"));
        Batch depletedBatch = batchRepository.save(TestResources.batch(product.getId(), today, today.minusDays(1), "0.000"));
        Batch earliestBatch = batchRepository.save(TestResources.batch(product.getId(), today, today.plusDays(1), "3.000"));

        List<Batch> fefo = batchRepository
                .findByProductIdAndRemainingQuantityGreaterThanOrderByExpiryDateAscIdAsc(
                        product.getId(),
                        BigDecimal.ZERO
                );

        assertThat(fefo)
                .extracting(Batch::getId)
                .containsExactly(earliestBatch.getId(), laterBatch.getId(), nullExpiry.getId())
                .doesNotContain(depletedBatch.getId());
    }

    static final class TestResources {
        private TestResources() {
        }

        static Supplier supplier() {
            return new Supplier(null, "FEFO Тест", "+380501112233", 1, null, false);
        }

        static Product product(Long supplierId) {
            return new Product(
                    null, "Товар FEFO", Category.DAIRY, Unit.L, supplierId, 5,
                    BigDecimal.ONE, BigDecimal.ONE, false
            );
        }

        static Batch batch(Long productId, LocalDate receivedDate, LocalDate expiryDate, String remaining) {
            return new Batch(
                    null, productId, receivedDate, expiryDate,
                    new BigDecimal("5.000"), new BigDecimal(remaining)
            );
        }
    }
}
