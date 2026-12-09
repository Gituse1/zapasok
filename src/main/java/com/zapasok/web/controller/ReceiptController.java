package com.zapasok.web.controller;

import com.zapasok.openapi.api.ReceiptsApi;
import com.zapasok.openapi.model.CreateReceiptRqDto;
import com.zapasok.openapi.model.ReceiptRsDto;
import com.zapasok.service.InventoryService;
import com.zapasok.web.mapper.InventoryDtoMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class ReceiptController implements ReceiptsApi {

	private final InventoryService inventoryService;
	private final InventoryDtoMapper mapper;

	@Override
	public ReceiptRsDto receiveStock(CreateReceiptRqDto createReceiptRqDto) {
		return mapper.map(inventoryService.receive(mapper.map(createReceiptRqDto)));
	}

}
