package com.zapasok.repository;

import com.zapasok.AbstractIntegrationTest;
import com.zapasok.domain.Category;
import com.zapasok.domain.MovementType;
import com.zapasok.domain.Product;
import com.zapasok.domain.StockMovement;
import com.zapasok.domain.Supplier;
import com.zapasok.domain.Unit;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class StockMovementRepositoryTest extends AbstractIntegrationTest {

    @Autowired
    private SupplierRepository supplierRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private StockMovementRepository stockMovementRepository;

    @Test
    void givenMoreThanTwentyMovements_findTop20ByProductIdOrderByCreatedAtDesc_shouldReturnLatestTwentyDescending() {
        Supplier supplier = supplierRepository.save(TestResources.supplier());
        Product product = productRepository.save(TestResources.product(supplier.getId()));

        for (int i = 1; i <= TestResources.TOTAL_MOVEMENTS; i++) {
            stockMovementRepository.save(TestResources.usedMovement(
                    product.getId(),
                    TestResources.BASE_TIME.plusSeconds(i * 60L)
            ));
        }

        List<StockMovement> recent = stockMovementRepository.findTop20ByProductIdOrderByCreatedAtDesc(product.getId());

        assertThat(recent).hasSize(20);
        assertThat(recent.getFirst().getCreatedAt()).isEqualTo(TestResources.BASE_TIME.plusSeconds(25 * 60L));
        assertThat(recent.getLast().getCreatedAt()).isEqualTo(TestResources.BASE_TIME.plusSeconds(6 * 60L));
    }

    static final class TestResources {
        static final int TOTAL_MOVEMENTS = 25;
        static final Instant BASE_TIME = Instant.parse("2026-12-01T10:00:00Z");

        private TestResources() {
        }

        static Supplier supplier() {
            return new Supplier(null, "Рухи Тест", "+380501112233", 1, null, false);
        }

        static Product product(Long supplierId) {
            return new Product(
                    null, "Товар Рухи", Category.GROCERY, Unit.PCS, supplierId, 30,
                    BigDecimal.TEN, BigDecimal.ONE, false
            );
        }

        static StockMovement usedMovement(Long productId, Instant createdAt) {
            return new StockMovement(null, productId, null, MovementType.USED, BigDecimal.ONE, createdAt, "Тест");
        }
    }
}
