package com.zapasok.domain;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum Role {
	EMPLOYEE("Employee"),
	OWNER("Owner");

	private final String wireValue;

	Role(String wireValue) {
		this.wireValue = wireValue;
	}

	@JsonValue
	public String getWireValue() {
		return wireValue;
	}

	public String authority() {
		return "ROLE_" + name();
	}

	@JsonCreator
	public static Role fromWireValue(String value) {
		for (Role role : values()) {
			if (role.wireValue.equals(value) || role.name().equalsIgnoreCase(value)) {
				return role;
			}
		}
		throw new IllegalArgumentException("Unknown role: " + value);
	}
}
