package com.zapasok.web.controller;

import com.zapasok.openapi.api.SuppliersApi;
import com.zapasok.openapi.model.SupplierListRsDto;
import com.zapasok.openapi.model.SupplierRsDto;
import com.zapasok.openapi.model.UpsertSupplierRqDto;
import com.zapasok.service.CatalogService;
import com.zapasok.web.mapper.SupplierDtoMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class SupplierController implements SuppliersApi {

	private final CatalogService catalogService;
	private final SupplierDtoMapper mapper;

	@Override
	public SupplierListRsDto listSuppliers() {
		return mapper.map(catalogService.listSuppliers());
	}

	@Override
	public SupplierRsDto createSupplier(UpsertSupplierRqDto upsertSupplierRqDto) {
		return mapper.map(catalogService.createSupplier(mapper.map(upsertSupplierRqDto)));
	}

	@Override
	public SupplierRsDto updateSupplier(Long id, UpsertSupplierRqDto upsertSupplierRqDto) {
		return mapper.map(catalogService.updateSupplier(id, mapper.map(upsertSupplierRqDto)));
	}

	@Override
	public void archiveSupplier(Long id) {
		catalogService.archiveSupplier(id);
	}

}
