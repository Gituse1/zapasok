package com.zapasok.web.controller;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Перенаправляє клієнтські маршрути React Router (поза /api/** та статичними файлами) на static/index.html.
 */
@Controller
public class SpaForwardController {

	@GetMapping("/reset-password")
	public String forwardResetPasswordRoute(HttpServletResponse response) {
		response.setHeader("Referrer-Policy", "no-referrer");
		response.setHeader(HttpHeaders.CACHE_CONTROL, CacheControl.noStore().getHeaderValue());
		return "forward:/index.html";
	}

	@GetMapping({
			"/login",
			"/forgot-password",
			"/forgot-password/sent",
			"/reset-password/done",
			"/stock",
			"/stock/{id}",
			"/receive",
			"/shift",
			"/purchase",
			"/products",
			"/suppliers"
	})
	public String forwardZapasokClientRoutes() {
		return "forward:/index.html";
	}

}
