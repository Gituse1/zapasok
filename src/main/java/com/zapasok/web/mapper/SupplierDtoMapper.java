package com.zapasok.web.mapper;

import com.zapasok.openapi.model.SupplierListRsDto;
import com.zapasok.openapi.model.SupplierRsDto;
import com.zapasok.openapi.model.UpsertSupplierRqDto;
import com.zapasok.service.model.SupplierModels.SupplierListResponse;
import com.zapasok.service.model.SupplierModels.SupplierResponse;
import com.zapasok.service.model.SupplierModels.UpsertSupplierRequest;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface SupplierDtoMapper {

	SupplierListRsDto map(SupplierListResponse model);

	SupplierRsDto map(SupplierResponse model);

	UpsertSupplierRequest map(UpsertSupplierRqDto dto);

}
