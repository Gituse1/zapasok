package com.zapasok.web.controller;

import com.zapasok.openapi.api.ShiftApi;
import com.zapasok.openapi.model.ShiftCloseRqDto;
import com.zapasok.openapi.model.ShiftCloseRsDto;
import com.zapasok.service.InventoryService;
import com.zapasok.web.mapper.InventoryDtoMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class ShiftController implements ShiftApi {

	private final InventoryService inventoryService;
	private final InventoryDtoMapper mapper;

	@Override
	public ShiftCloseRsDto closeShift(ShiftCloseRqDto shiftCloseRqDto) {
		return mapper.map(inventoryService.closeShift(mapper.map(shiftCloseRqDto)));
	}

}
