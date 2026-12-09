package com.zapasok.service.model;

import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public final class SupplierModels {

	private SupplierModels() {
	}

	public record SupplierResponse(
			long id,
			String name,
			String phone,
			int deliveryDays,
			String deliveryNote
	) {
	}

	public record SupplierListResponse(
			List<SupplierResponse> items
	) {
	}

	public record UpsertSupplierRequest(
			@NotBlank(message = "REQUIRED")
			@Size(max = 120, message = "TOO_LONG")
			String name,
			@NotBlank(message = "REQUIRED")
			@Size(max = 40, message = "TOO_LONG")
			String phone,
			@NotNull(message = "REQUIRED")
			@Positive(message = "INVALID_FORMAT")
			Integer deliveryDays,
			@Size(max = 255, message = "TOO_LONG")
			String deliveryNote
	) {
	}

}
