package com.zapasok.security;

import java.time.Duration;
import java.time.Instant;

import com.zapasok.domain.exception.InvalidCredentialsException;
import com.zapasok.service.model.AuthModels.AuthenticatedAccountModel;
import com.zapasok.service.model.AuthModels.SessionInfoModel;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.security.web.csrf.CsrfTokenRepository;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

/**
 * Інкапсулює роботу з HttpSession, Cookie та CSRF (за аналогією з AuthenticationProvider у gridvex-be),
 * щоб AuthController залишався максимально тонким і не залежав від Servlet API.
 */
@Component
public class SessionAuthProvider {

	private final AuthenticationManager authenticationManager;
	private final SecurityContextRepository securityContextRepository;
	private final CsrfTokenRepository csrfTokenRepository;
	private final UserContext userContext;
	private final Duration sessionMaxAge;
	private final String cookieName;

	public SessionAuthProvider(
			AuthenticationManager authenticationManager,
			SecurityContextRepository securityContextRepository,
			CsrfTokenRepository csrfTokenRepository,
			UserContext userContext,
			@Value("${app.session.absolute-lifetime:12h}") Duration sessionMaxAge,
			@Value("${server.servlet.session.cookie.name:zapasok-session}") String cookieName
	) {
		this.authenticationManager = authenticationManager;
		this.securityContextRepository = securityContextRepository;
		this.csrfTokenRepository = csrfTokenRepository;
		this.userContext = userContext;
		this.sessionMaxAge = sessionMaxAge;
		this.cookieName = cookieName;
	}

	public String acquireCsrfToken() {
		HttpServletRequest req = currentRequest();
		Object attr = req.getAttribute(CsrfToken.class.getName());
		if (attr instanceof CsrfToken csrfToken) {
			return csrfToken.getToken();
		}
		CsrfToken generated = csrfTokenRepository.generateToken(req);
		csrfTokenRepository.saveToken(generated, req, currentResponse());
		return generated.getToken();
	}

	public SessionInfoModel signIn(String username, String password) {
		Authentication authResult;
		try {
			var token = new UsernamePasswordAuthenticationToken(username, password);
			authResult = authenticationManager.authenticate(token);
		} catch (AuthenticationException ex) {
			throw new InvalidCredentialsException();
		}

		HttpServletRequest req = currentRequest();
		HttpServletResponse res = currentResponse();

		if (req.getSession(false) != null) {
			req.changeSessionId();
		}
		HttpSession httpSession = req.getSession(true);
		Instant absoluteExpiry = Instant.now().plus(sessionMaxAge);
		httpSession.setAttribute(SecurityConfig.SESSION_EXPIRES_AT_ATTR, absoluteExpiry);

		csrfTokenRepository.saveToken(null, req, res);

		SecurityContext secCtx = SecurityContextHolder.createEmptyContext();
		secCtx.setAuthentication(authResult);
		SecurityContextHolder.setContext(secCtx);
		securityContextRepository.saveContext(secCtx, req, res);

		AppUserPrincipal principal = (AppUserPrincipal) authResult.getPrincipal();
		return new SessionInfoModel(
				new AuthenticatedAccountModel(principal.getUsername(), principal.getRole()),
				absoluteExpiry
		);
	}

	public SessionInfoModel getCurrentSession() {
		AppUserPrincipal user = userContext.getCurrentUser();
		HttpSession httpSession = currentRequest().getSession(false);
		Instant expiry = (httpSession != null
				&& httpSession.getAttribute(SecurityConfig.SESSION_EXPIRES_AT_ATTR) instanceof Instant ts)
				? ts
				: Instant.now().plus(sessionMaxAge);

		return new SessionInfoModel(
				new AuthenticatedAccountModel(user.getUsername(), user.getRole()),
				expiry
		);
	}

	public void signOut() {
		clearBrowserSession(currentRequest(), currentResponse());
	}

	public void clearSessionIfMatchesUser(String resetUsername) {
		HttpServletRequest req = currentRequest();
		HttpServletResponse res = currentResponse();
		csrfTokenRepository.saveToken(null, req, res);

		String activeUsername = userContext.findCurrentUsernameOrNull();
		if (activeUsername != null && activeUsername.equalsIgnoreCase(resetUsername)) {
			clearBrowserSession(req, res);
		}
	}

	private void clearBrowserSession(HttpServletRequest req, HttpServletResponse res) {
		csrfTokenRepository.saveToken(null, req, res);
		HttpSession httpSession = req.getSession(false);
		if (httpSession != null) {
			httpSession.invalidate();
		}
		SecurityContextHolder.clearContext();

		Cookie cleared = new Cookie(cookieName, "");
		cleared.setPath("/");
		cleared.setHttpOnly(true);
		cleared.setSecure(req.isSecure());
		cleared.setMaxAge(0);
		res.addCookie(cleared);
	}

	private static HttpServletRequest currentRequest() {
		return ((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes()).getRequest();
	}

	private static HttpServletResponse currentResponse() {
		HttpServletResponse response = ((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes())
				.getResponse();
		if (response == null) {
			throw new IllegalStateException("No active HttpServletResponse bound to current thread");
		}
		return response;
	}

}
