package com.zapasok.web.mapper;

import com.zapasok.openapi.model.PurchasePlanRsDto;
import com.zapasok.service.model.PurchaseModels.PurchasePlanResponse;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", uses = CommonDtoMapper.class)
public interface PurchaseDtoMapper {

	PurchasePlanRsDto map(PurchasePlanResponse model);

}
