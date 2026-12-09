package com.zapasok.domain.exception;

public class InvalidCredentialsException extends RuntimeException {

	public InvalidCredentialsException() {
		super("The credentials were rejected.");
	}

}
