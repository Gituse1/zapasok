package com.zapasok.service.model;

import java.time.Instant;

import com.zapasok.domain.Role;

/**
 * Внутрішні моделі сервісного шару автентифікації (не залежать від згенерованих OpenAPI DTO).
 */
public final class AuthModels {

	private AuthModels() {
	}

	public record AuthenticatedAccountModel(String username, Role role) {
	}

	public record SessionInfoModel(AuthenticatedAccountModel account, Instant expiresAt) {
	}

	public record PasswordResetRequest(String token, String password, String passwordConfirmation) {
	}

	public record RecoveryAcceptedResponse(long retryAfterSeconds) {
	}

	public record RecoveryVerifyResponse(String accountHint) {
	}

	public record RetryInfo(long retryAfterSeconds) {
	}

}
