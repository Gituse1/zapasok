package com.zapasok.repository;

import com.zapasok.AbstractIntegrationTest;
import com.zapasok.domain.AppUser;
import com.zapasok.domain.Category;
import com.zapasok.domain.PasswordResetToken;
import com.zapasok.domain.Product;
import com.zapasok.domain.Role;
import com.zapasok.domain.Supplier;
import com.zapasok.domain.Unit;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;

import java.math.BigDecimal;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class CatalogAndUserRepositoryTest extends AbstractIntegrationTest {

    @Autowired
    private SupplierRepository supplierRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private AppUserRepository appUserRepository;

    @Autowired
    private PasswordResetTokenRepository passwordResetTokenRepository;

    @Test
    void givenArchivedProduct_existsBySupplierIdAndArchivedFalse_shouldReturnFalse() {
        Supplier supplier = supplierRepository.save(TestResources.supplier());
        Product archivedProduct = productRepository.save(TestResources.archivedProduct(supplier.getId()));

        assertThat(productRepository.findByIdAndArchivedFalse(archivedProduct.getId())).isEmpty();
        assertThat(productRepository.existsBySupplierIdAndArchivedFalse(supplier.getId())).isFalse();
    }

    @Test
    void givenDuplicateCanonicalUsername_saveAndFlush_shouldThrowDataIntegrityViolation() {
        AppUser duplicateUsername = TestResources.userWithUsername(TestResources.SEEDED_USERNAME, "unique.email@example.com");

        assertThatThrownBy(() -> appUserRepository.saveAndFlush(duplicateUsername))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void givenDuplicateEmail_saveAndFlush_shouldThrowDataIntegrityViolation() {
        AppUser duplicateEmail = TestResources.userWithUsername("newuser", TestResources.SEEDED_EMAIL);

        assertThatThrownBy(() -> appUserRepository.saveAndFlush(duplicateEmail))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void givenDuplicateRecoveryToken_saveAndFlush_shouldThrowDataIntegrityViolation() {
        PasswordResetToken first = passwordResetTokenRepository.saveAndFlush(TestResources.recoveryToken("unique-token-123"));
        assertThat(first.getId()).isNotNull();

        PasswordResetToken duplicate = TestResources.recoveryToken("unique-token-123");
        assertThatThrownBy(() -> passwordResetTokenRepository.saveAndFlush(duplicate))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void givenSqlInjectionPayloads_repositoryQueries_shouldSafelyReturnEmpty() {
        assertThat(appUserRepository.findByCanonicalUsername("irina' OR '1'='1")).isEmpty();
        assertThat(appUserRepository.findByEmailIgnoreCase("'; DROP TABLE app_users; --")).isEmpty();
        assertThat(passwordResetTokenRepository.findByTokenValue("' OR 1=1 --")).isEmpty();
        assertThat(appUserRepository.findByCanonicalUsername(TestResources.SEEDED_USERNAME)).isPresent();
    }

    static final class TestResources {
        static final String SEEDED_USERNAME = "irina";
        static final String SEEDED_EMAIL = "irina.bondar@gmail.com";

        private TestResources() {
        }

        static Supplier supplier() {
            return new Supplier(null, "Архів Тест", "+380501112233", 1, null, false);
        }

        static Product archivedProduct(Long supplierId) {
            return new Product(
                    null, "Архівний товар", Category.BAKERY, Unit.PCS, supplierId, 3,
                    BigDecimal.ONE, BigDecimal.ONE, true
            );
        }

        static AppUser userWithUsername(String username, String email) {
            return new AppUser(null, username, username, "Дублікат", email, "{bcrypt}hash", Role.EMPLOYEE);
        }

        static PasswordResetToken recoveryToken(String tokenValue) {
            return new PasswordResetToken(
                    null, 1L, tokenValue, Instant.now(), Instant.now().plusSeconds(3600), false, false
            );
        }
    }
}
