package com.zapasok.web.exception;

import java.net.URI;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.zapasok.domain.exception.ConflictException;
import com.zapasok.domain.exception.InvalidCredentialsException;
import com.zapasok.domain.exception.NotFoundException;
import com.zapasok.domain.exception.RateLimitedException;
import com.zapasok.domain.exception.RecoveryLinkUnusableException;
import com.zapasok.domain.exception.SessionRequiredException;
import com.zapasok.domain.exception.ValidationFailedException;
import com.zapasok.service.model.AuthModels.RetryInfo;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.csrf.CsrfException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import static org.springframework.http.HttpStatus.*;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

	private static final URI ABOUT_BLANK = URI.create("about:blank");
	private static final String WWW_AUTHENTICATE_CHALLENGE = "Session realm=\"zapasOk\"";

	@ExceptionHandler(NotFoundException.class)
	public ResponseEntity<ProblemDetail> handle(NotFoundException ex) {
		return buildResponse(NOT_FOUND, "BAD_REQUEST", ex.getMessage());
	}

	@ExceptionHandler(ConflictException.class)
	public ResponseEntity<ProblemDetail> handle(ConflictException ex) {
		return buildResponse(CONFLICT, ex.getCode(), ex.getMessage());
	}

	@ExceptionHandler(ValidationFailedException.class)
	public ResponseEntity<ProblemDetail> handle(ValidationFailedException ex) {
		return buildResponse(UNPROCESSABLE_CONTENT, "VALIDATION_FAILED", ex.getMessage(), ex.getFieldErrors());
	}

	@ExceptionHandler(InvalidCredentialsException.class)
	public ResponseEntity<ProblemDetail> handle(InvalidCredentialsException ex) {
		return buildUnauthorized("INVALID_CREDENTIALS", ex.getMessage());
	}

	@ExceptionHandler({SessionRequiredException.class, AuthenticationException.class})
	public ResponseEntity<ProblemDetail> handleUnauthorized(RuntimeException ex) {
		return buildUnauthorized("SESSION_REQUIRED", "The session is missing, expired or revoked.");
	}

	@ExceptionHandler(RecoveryLinkUnusableException.class)
	public ResponseEntity<ProblemDetail> handle(RecoveryLinkUnusableException ex) {
		return buildResponse(GONE, "RECOVERY_LINK_UNUSABLE", ex.getMessage());
	}

	@ExceptionHandler(RateLimitedException.class)
	public ResponseEntity<ProblemDetail> handle(RateLimitedException ex) {
		ProblemDetail problem = createProblem(TOO_MANY_REQUESTS, "RATE_LIMITED", ex.getMessage());
		problem.setProperty("retry", new RetryInfo(ex.getRetryAfterSeconds()));
		HttpHeaders headers = defaultHeaders();
		headers.set(HttpHeaders.RETRY_AFTER, String.valueOf(ex.getRetryAfterSeconds()));
		return ResponseEntity.status(TOO_MANY_REQUESTS).headers(headers).body(problem);
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ProblemDetail> handle(MethodArgumentNotValidException ex) {
		Map<String, List<String>> fieldErrors = ex.getBindingResult().getFieldErrors().stream()
				.collect(Collectors.groupingBy(
						FieldError::getField,
						Collectors.mapping(GlobalExceptionHandler::mapFieldCode, Collectors.toList())
				));
		return buildResponse(UNPROCESSABLE_CONTENT, "VALIDATION_FAILED", "Input failed validation.", fieldErrors);
	}

	@ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
	public ResponseEntity<ProblemDetail> handleBadRequest(Exception ex) {
		return buildResponse(BAD_REQUEST, "BAD_REQUEST", "Malformed JSON or incorrect request shape.");
	}

	@ExceptionHandler(HttpMediaTypeNotSupportedException.class)
	public ResponseEntity<ProblemDetail> handle(HttpMediaTypeNotSupportedException ex) {
		return buildResponse(UNSUPPORTED_MEDIA_TYPE, "UNSUPPORTED_MEDIA_TYPE", "Expected application/json.");
	}

	@ExceptionHandler(CsrfException.class)
	public ResponseEntity<ProblemDetail> handle(CsrfException ex) {
		return buildResponse(FORBIDDEN, "CSRF_REJECTED",
				"The CSRF token is missing, invalid or expired. No operation was applied.");
	}

	@ExceptionHandler(AccessDeniedException.class)
	public ResponseEntity<ProblemDetail> handle(AccessDeniedException ex) {
		return buildResponse(FORBIDDEN, "FORBIDDEN", "A valid session lacks permission.");
	}

	@ExceptionHandler(Exception.class)
	public ResponseEntity<ProblemDetail> handle(Exception ex) {
		log.error("Unexpected application error", ex);
		return buildResponse(INTERNAL_SERVER_ERROR, "INTERNAL_ERROR", "Unexpected service failure.");
	}

	private static ResponseEntity<ProblemDetail> buildResponse(HttpStatus status, String code, String detail) {
		return ResponseEntity.status(status).headers(defaultHeaders()).body(createProblem(status, code, detail));
	}

	private static ResponseEntity<ProblemDetail> buildResponse(
			HttpStatus status,
			String code,
			String detail,
			Map<String, List<String>> fieldErrors
	) {
		ProblemDetail problem = createProblem(status, code, detail);
		problem.setProperty("fieldErrors", fieldErrors);
		return ResponseEntity.status(status).headers(defaultHeaders()).body(problem);
	}

	private static ResponseEntity<ProblemDetail> buildUnauthorized(String code, String detail) {
		HttpHeaders headers = defaultHeaders();
		headers.set(HttpHeaders.WWW_AUTHENTICATE, WWW_AUTHENTICATE_CHALLENGE);
		return ResponseEntity.status(UNAUTHORIZED).headers(headers).body(createProblem(UNAUTHORIZED, code, detail));
	}

	private static ProblemDetail createProblem(HttpStatus status, String code, String detail) {
		ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
		problem.setType(ABOUT_BLANK);
		problem.setTitle(status.getReasonPhrase());
		problem.setProperty("code", code);
		return problem;
	}

	private static HttpHeaders defaultHeaders() {
		HttpHeaders headers = new HttpHeaders();
		headers.setCacheControl(CacheControl.noStore());
		headers.setContentType(MediaType.APPLICATION_PROBLEM_JSON);
		return headers;
	}

	private static String mapFieldCode(FieldError error) {
		String msg = error.getDefaultMessage();
		if (msg != null && msg.matches("[A-Z_]+")) {
			return msg;
		}
		return switch (error.getCode() != null ? error.getCode() : "") {
			case "NotBlank", "NotNull", "NotEmpty" -> "REQUIRED";
			case "Size" -> "TOO_LONG";
			default -> "INVALID_FORMAT";
		};
	}

}
