package com.zapasok.web.controller;

import com.zapasok.openapi.api.AuthApi;
import com.zapasok.openapi.model.CsrfTokenRsDto;
import com.zapasok.openapi.model.LoginRqDto;
import com.zapasok.openapi.model.PasswordResetRqDto;
import com.zapasok.openapi.model.RecoveryAcceptedRsDto;
import com.zapasok.openapi.model.RecoveryRqDto;
import com.zapasok.openapi.model.RecoveryVerifyRqDto;
import com.zapasok.openapi.model.RecoveryVerifyRsDto;
import com.zapasok.openapi.model.SessionInfoRsDto;
import com.zapasok.security.SessionAuthProvider;
import com.zapasok.service.PasswordResetService;
import com.zapasok.web.mapper.AuthDtoMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class AuthController implements AuthApi {

	private final SessionAuthProvider sessionAuthProvider;
	private final PasswordResetService passwordResetService;
	private final AuthDtoMapper mapper;

	@Override
	public CsrfTokenRsDto acquireCsrfToken() {
		return mapper.toCsrfDto(sessionAuthProvider.acquireCsrfToken());
	}

	@Override
	public SessionInfoRsDto signIn(LoginRqDto loginRqDto) {
		return mapper.map(sessionAuthProvider.signIn(loginRqDto.getUsername(), loginRqDto.getPassword()));
	}

	@Override
	public SessionInfoRsDto getCurrentSession() {
		return mapper.map(sessionAuthProvider.getCurrentSession());
	}

	@Override
	public void signOut() {
		sessionAuthProvider.signOut();
	}

	@Override
	public RecoveryAcceptedRsDto requestPasswordRecovery(RecoveryRqDto recoveryRqDto) {
		return mapper.map(passwordResetService.request(recoveryRqDto.getEmail()));
	}

	@Override
	public RecoveryVerifyRsDto verifyRecoveryLink(RecoveryVerifyRqDto recoveryVerifyRqDto) {
		return mapper.map(passwordResetService.verify(recoveryVerifyRqDto.getToken()));
	}

	@Override
	public void resetPassword(PasswordResetRqDto passwordResetRqDto) {
		String resetUsername = passwordResetService.confirm(mapper.map(passwordResetRqDto));
		sessionAuthProvider.clearSessionIfMatchesUser(resetUsername);
	}

}
