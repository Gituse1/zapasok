package com.zapasok.domain;

public enum Unit {
	KG("кг"),
	L("л"),
	PCS("шт");

	private final String labelUk;

	Unit(String labelUk) {
		this.labelUk = labelUk;
	}

	public String getLabelUk() {
		return labelUk;
	}
}
