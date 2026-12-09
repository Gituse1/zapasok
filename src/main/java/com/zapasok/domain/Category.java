package com.zapasok.domain;

public enum Category {
	DAIRY("Молочка"),
	COFFEE("Кава"),
	BAKERY("Випічка"),
	SYRUPS("Сиропи"),
	PACKAGING("Упаковка"),
	GROCERY("Бакалія");

	private final String labelUk;

	Category(String labelUk) {
		this.labelUk = labelUk;
	}

	public String getLabelUk() {
		return labelUk;
	}
}
