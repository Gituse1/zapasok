package com.zapasok.web.controller;

import com.zapasok.openapi.api.ProductsApi;
import com.zapasok.openapi.model.CategoryDto;
import com.zapasok.openapi.model.ProductDetailRsDto;
import com.zapasok.openapi.model.ProductListRsDto;
import com.zapasok.openapi.model.ProductSummaryRsDto;
import com.zapasok.openapi.model.UpsertProductRqDto;
import com.zapasok.service.CatalogService;
import com.zapasok.service.ForecastService;
import com.zapasok.web.mapper.CommonDtoMapper;
import com.zapasok.web.mapper.ProductDtoMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class ProductController implements ProductsApi {

	private final ForecastService forecastService;
	private final CatalogService catalogService;
	private final ProductDtoMapper mapper;
	private final CommonDtoMapper commonMapper;

	@Override
	public ProductListRsDto listProducts(String search, CategoryDto category) {
		return mapper.map(forecastService.stockOverview(search, commonMapper.map(category)));
	}

	@Override
	public ProductDetailRsDto getProduct(Long id) {
		return mapper.map(catalogService.getProductDetail(id));
	}

	@Override
	public ProductSummaryRsDto createProduct(UpsertProductRqDto upsertProductRqDto) {
		return mapper.map(catalogService.createProduct(mapper.map(upsertProductRqDto)));
	}

	@Override
	public ProductSummaryRsDto updateProduct(Long id, UpsertProductRqDto upsertProductRqDto) {
		return mapper.map(catalogService.updateProduct(id, mapper.map(upsertProductRqDto)));
	}

	@Override
	public void archiveProduct(Long id) {
		catalogService.archiveProduct(id);
	}

}
