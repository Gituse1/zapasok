package com.zapasok.domain.exception;

public class SessionRequiredException extends RuntimeException {

	public SessionRequiredException() {
		super("The session is missing, expired or revoked.");
	}

}
