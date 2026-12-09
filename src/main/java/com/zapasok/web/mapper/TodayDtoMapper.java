package com.zapasok.web.mapper;

import com.zapasok.openapi.model.TodayRsDto;
import com.zapasok.service.model.TodayModels.TodayResponse;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", uses = CommonDtoMapper.class)
public interface TodayDtoMapper {

	TodayRsDto map(TodayResponse model);

}
