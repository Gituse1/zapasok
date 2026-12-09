package com.zapasok.repository;

import java.util.List;
import java.util.Optional;

import com.zapasok.domain.PasswordResetToken;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken, Long> {

	Optional<PasswordResetToken> findByTokenValue(String tokenValue);

	List<PasswordResetToken> findByUserIdAndUsedFalseAndSupersededFalse(Long userId);

}
