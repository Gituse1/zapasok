package com.zapasok.security;

public interface UserContext {

	AppUserPrincipal getCurrentUser();

	String getCurrentDisplayName();

	String findCurrentUsernameOrNull();

}
