package com.zapasok.web.mapper;

import com.zapasok.openapi.model.CreateReceiptRqDto;
import com.zapasok.openapi.model.ReceiptRsDto;
import com.zapasok.openapi.model.ShiftCloseRqDto;
import com.zapasok.openapi.model.ShiftCloseRsDto;
import com.zapasok.service.model.InventoryModels.CreateReceiptRequest;
import com.zapasok.service.model.InventoryModels.ReceiptResponse;
import com.zapasok.service.model.InventoryModels.ShiftCloseRequest;
import com.zapasok.service.model.InventoryModels.ShiftCloseResponse;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", uses = CommonDtoMapper.class)
public interface InventoryDtoMapper {

	CreateReceiptRequest map(CreateReceiptRqDto dto);

	ReceiptRsDto map(ReceiptResponse model);

	ShiftCloseRequest map(ShiftCloseRqDto dto);

	ShiftCloseRsDto map(ShiftCloseResponse model);

}
