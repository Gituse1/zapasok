package com.zapasok.service;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import com.zapasok.domain.AppUser;
import com.zapasok.domain.PasswordResetToken;
import com.zapasok.domain.exception.RateLimitedException;
import com.zapasok.domain.exception.RecoveryLinkUnusableException;
import com.zapasok.domain.exception.ValidationFailedException;
import com.zapasok.mail.MailClient;
import com.zapasok.repository.AppUserRepository;
import com.zapasok.repository.PasswordResetTokenRepository;
import com.zapasok.service.model.AuthModels.PasswordResetRequest;
import com.zapasok.service.model.AuthModels.RecoveryAcceptedResponse;
import com.zapasok.service.model.AuthModels.RecoveryVerifyResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class PasswordResetService {

	private final AppUserRepository appUserRepository;
	private final PasswordResetTokenRepository tokenRepository;
	private final PasswordEncoder passwordEncoder;
	private final MailClient mailClient;
	private final String frontendOrigin;
	private final long cooldownSeconds;
	private final Duration tokenLifetime;
	private final SecureRandom secureRandom = new SecureRandom();
	private final Map<String, Instant> cooldownDeadlinesByEmail = new ConcurrentHashMap<>();

	public PasswordResetService(
			AppUserRepository appUserRepository,
			PasswordResetTokenRepository tokenRepository,
			PasswordEncoder passwordEncoder,
			MailClient mailClient,
			@Value("${app.frontend-origin:http://localhost:5173}") String frontendOrigin,
			@Value("${app.recovery.cooldown-seconds:60}") long cooldownSeconds,
			@Value("${app.recovery.token-lifetime:60m}") Duration tokenLifetime
	) {
		this.appUserRepository = appUserRepository;
		this.tokenRepository = tokenRepository;
		this.passwordEncoder = passwordEncoder;
		this.mailClient = mailClient;
		this.frontendOrigin = frontendOrigin;
		this.cooldownSeconds = cooldownSeconds;
		this.tokenLifetime = tokenLifetime;
	}

	public synchronized RecoveryAcceptedResponse request(String rawEmail) {
		String canonicalEmail = rawEmail.strip().toLowerCase(Locale.ROOT);
		Instant now = Instant.now();
		Instant cooldownUntil = cooldownDeadlinesByEmail.get(canonicalEmail);
		if (cooldownUntil != null && now.isBefore(cooldownUntil)) {
			long remaining = Math.max(1L, Duration.between(now, cooldownUntil).toSeconds() + 1L);
			throw new RateLimitedException(remaining);
		}

		cooldownDeadlinesByEmail.put(canonicalEmail, now.plusSeconds(cooldownSeconds));

		Optional<AppUser> accountOpt = appUserRepository.findByEmailIgnoreCase(canonicalEmail);
		if (accountOpt.isPresent()) {
			AppUser account = accountOpt.get();
			for (PasswordResetToken oldToken : tokenRepository.findByUserIdAndUsedFalseAndSupersededFalse(account.getId())) {
				oldToken.setSuperseded(true);
				tokenRepository.save(oldToken);
			}

			String tokenValue = generateUrlSafeToken();
			tokenRepository.save(new PasswordResetToken(
					null,
					account.getId(),
					tokenValue,
					now,
					now.plus(tokenLifetime),
					false,
					false
			));

			String resetLink = frontendOrigin + "/reset-password?token=" + tokenValue;
			mailClient.sendPasswordRecoveryEmail(account.getEmail(), account.getDisplayName(), resetLink);
		}

		return new RecoveryAcceptedResponse(cooldownSeconds);
	}

	public RecoveryVerifyResponse verify(String tokenValue) {
		PasswordResetToken token = requireUsableToken(tokenValue);
		AppUser user = appUserRepository.findById(token.getUserId()).orElseThrow(PasswordResetService::unusableLink);
		return new RecoveryVerifyResponse(maskEmail(user.getEmail()));
	}

	public synchronized String confirm(PasswordResetRequest request) {
		PasswordResetToken token = requireUsableToken(request.token());
		AppUser user = appUserRepository.findById(token.getUserId()).orElseThrow(PasswordResetService::unusableLink);

		validateNewPassword(request.password(), request.passwordConfirmation());

		token.setUsed(true);
		tokenRepository.save(token);

		user.setPasswordHash(passwordEncoder.encode(request.password()));
		appUserRepository.save(user);
		return user.getUsername();
	}

	private PasswordResetToken requireUsableToken(String tokenValue) {
		if (tokenValue == null || tokenValue.isBlank()) {
			throw unusableLink();
		}
		PasswordResetToken entry = tokenRepository.findByTokenValue(tokenValue)
				.orElseThrow(PasswordResetService::unusableLink);
		if (entry.isUsed() || entry.isSuperseded() || Instant.now().isAfter(entry.getExpiresAt())) {
			throw unusableLink();
		}
		return entry;
	}

	private void validateNewPassword(String password, String confirmation) {
		Map<String, List<String>> errors = new LinkedHashMap<>();
		List<String> passwordCodes = new ArrayList<>();

		int codePointCount = password.codePointCount(0, password.length());
		if (codePointCount < 8) {
			passwordCodes.add("TOO_SHORT");
		} else if (codePointCount > 128) {
			passwordCodes.add("TOO_LONG");
		}

		boolean allDigits = password.codePoints().allMatch(cp -> Character.getType(cp) == Character.DECIMAL_DIGIT_NUMBER);
		if (allDigits) {
			passwordCodes.add("ALL_DECIMAL_DIGITS");
		}

		boolean allWhitespace = password.codePoints().allMatch(PasswordResetService::isUnicodeWhiteSpace);
		if (allWhitespace) {
			passwordCodes.add("ALL_WHITESPACE");
		}

		if (!passwordCodes.isEmpty()) {
			errors.put("password", passwordCodes);
		}
		if (!password.equals(confirmation)) {
			errors.put("passwordConfirmation", List.of("MISMATCH"));
		}

		if (!errors.isEmpty()) {
			throw new ValidationFailedException("Input failed validation.", errors);
		}
	}

	private static boolean isUnicodeWhiteSpace(int cp) {
		return (cp >= 0x0009 && cp <= 0x000D)
				|| cp == 0x0020
				|| cp == 0x0085
				|| cp == 0x00A0
				|| cp == 0x1680
				|| (cp >= 0x2000 && cp <= 0x200A)
				|| cp == 0x2028
				|| cp == 0x2029
				|| cp == 0x202F
				|| cp == 0x205F
				|| cp == 0x3000;
	}

	private String generateUrlSafeToken() {
		byte[] bytes = new byte[32];
		secureRandom.nextBytes(bytes);
		return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
	}

	private static String maskEmail(String email) {
		int atIndex = email.indexOf('@');
		if (atIndex <= 1) {
			return "•••" + (atIndex >= 0 ? email.substring(atIndex) : "");
		}
		String local = email.substring(0, atIndex);
		String domain = email.substring(atIndex);
		if (local.length() == 2) {
			return local.charAt(0) + "•" + domain;
		}
		return local.charAt(0) + "••••" + local.charAt(local.length() - 1) + domain;
	}

	private static RecoveryLinkUnusableException unusableLink() {
		return new RecoveryLinkUnusableException();
	}

}
