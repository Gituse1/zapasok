package com.zapasok.security;

import com.zapasok.domain.exception.SessionRequiredException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class DefaultUserContext implements UserContext {

	@Override
	public AppUserPrincipal getCurrentUser() {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		if (auth != null && auth.getPrincipal() instanceof AppUserPrincipal principal) {
			return principal;
		}
		throw new SessionRequiredException();
	}

	@Override
	public String getCurrentDisplayName() {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		if (auth != null && auth.getPrincipal() instanceof AppUserPrincipal principal) {
			return principal.getDisplayName();
		}
		return "Система";
	}

	@Override
	public String findCurrentUsernameOrNull() {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		if (auth != null && auth.getPrincipal() instanceof AppUserPrincipal principal) {
			return principal.getUsername();
		}
		return null;
	}

}
