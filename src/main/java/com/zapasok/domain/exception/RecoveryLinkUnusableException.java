package com.zapasok.domain.exception;

public class RecoveryLinkUnusableException extends RuntimeException {

	public RecoveryLinkUnusableException() {
		super("The token is invalid, expired, used or superseded.");
	}

}
