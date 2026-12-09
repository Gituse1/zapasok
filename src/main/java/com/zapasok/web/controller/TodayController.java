package com.zapasok.web.controller;

import com.zapasok.openapi.api.TodayApi;
import com.zapasok.openapi.model.TodayRsDto;
import com.zapasok.service.ForecastService;
import com.zapasok.web.mapper.TodayDtoMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class TodayController implements TodayApi {

	private final ForecastService forecastService;
	private final TodayDtoMapper mapper;

	@Override
	public TodayRsDto getToday() {
		return mapper.map(forecastService.today());
	}

}
