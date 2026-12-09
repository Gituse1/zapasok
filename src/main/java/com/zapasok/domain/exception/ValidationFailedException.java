package com.zapasok.domain.exception;

import java.util.List;
import java.util.Map;

public class ValidationFailedException extends RuntimeException {

	private final Map<String, List<String>> fieldErrors;

	public ValidationFailedException(String message, Map<String, List<String>> fieldErrors) {
		super(message);
		this.fieldErrors = fieldErrors;
	}

	public Map<String, List<String>> getFieldErrors() {
		return fieldErrors;
	}

}
