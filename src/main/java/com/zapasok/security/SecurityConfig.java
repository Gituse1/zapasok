package com.zapasok.security;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.csrf.CsrfTokenRepository;
import org.springframework.security.web.csrf.HttpSessionCsrfTokenRepository;
import org.springframework.web.servlet.HandlerExceptionResolver;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

	public static final String SESSION_EXPIRES_AT_ATTR = "ZAPASOK_SESSION_EXPIRES_AT";

	@Bean
	public PasswordEncoder passwordEncoder() {
		return PasswordEncoderFactories.createDelegatingPasswordEncoder();
	}

	@Bean
	public AuthenticationManager authenticationManager(
			UserDetailsService userDetailsService,
			PasswordEncoder passwordEncoder
	) {
		DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);
		provider.setPasswordEncoder(passwordEncoder);
		return new ProviderManager(provider);
	}

	@Bean
	public SecurityContextRepository securityContextRepository() {
		return new HttpSessionSecurityContextRepository();
	}

	@Bean
	public CsrfTokenRepository csrfTokenRepository() {
		HttpSessionCsrfTokenRepository repository = new HttpSessionCsrfTokenRepository();
		repository.setHeaderName("X-XSRF-TOKEN");
		return repository;
	}

	@Bean
	public SecurityFilterChain securityFilterChain(
			HttpSecurity http,
			CsrfTokenRepository csrfTokenRepository,
			SecurityContextRepository securityContextRepository,
			@Qualifier("handlerExceptionResolver") HandlerExceptionResolver exceptionResolver
	) throws Exception {
		http
				.formLogin(AbstractHttpConfigurer::disable)
				.httpBasic(AbstractHttpConfigurer::disable)
				.logout(AbstractHttpConfigurer::disable)
				.headers(headers -> headers
						.cacheControl(HeadersConfigurer.CacheControlConfig::disable)
						.addHeaderWriter((req, res) -> {
							if (req.getRequestURI().startsWith("/api/")) {
								res.setHeader(HttpHeaders.CACHE_CONTROL, "no-store");
							}
						})
				)
				.securityContext(ctx -> ctx.securityContextRepository(securityContextRepository))
				.sessionManagement(session -> session
						.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)
						.sessionFixation(fixation -> fixation.changeSessionId())
				)
				.csrf(csrf -> csrf.csrfTokenRepository(csrfTokenRepository))
				.exceptionHandling(ex -> ex
						.authenticationEntryPoint((request, response, authException) ->
								exceptionResolver.resolveException(request, response, null, authException))
						.accessDeniedHandler((request, response, accessDeniedException) ->
								exceptionResolver.resolveException(request, response, null, accessDeniedException))
				)
				.authorizeHttpRequests(auth -> auth
						.requestMatchers(HttpMethod.GET, "/api/auth/csrf").permitAll()
						.requestMatchers(HttpMethod.POST,
								"/api/auth/login",
								"/api/auth/recovery/requests",
								"/api/auth/recovery/verify",
								"/api/auth/recovery/reset"
						).permitAll()
						.requestMatchers("/api/purchase/**", "/api/suppliers/**").hasRole("OWNER")
						.requestMatchers(HttpMethod.GET, "/api/products/**").hasAnyRole("EMPLOYEE", "OWNER")
						.requestMatchers(HttpMethod.POST, "/api/products/**").hasRole("OWNER")
						.requestMatchers(HttpMethod.PUT, "/api/products/**").hasRole("OWNER")
						.requestMatchers(HttpMethod.DELETE, "/api/products/**").hasRole("OWNER")
						.requestMatchers("/api/**").hasAnyRole("EMPLOYEE", "OWNER")
						.anyRequest().permitAll()
				);

		return http.build();
	}

}
