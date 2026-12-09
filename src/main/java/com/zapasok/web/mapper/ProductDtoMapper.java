package com.zapasok.web.mapper;

import com.zapasok.openapi.model.ProductDetailRsDto;
import com.zapasok.openapi.model.ProductListRsDto;
import com.zapasok.openapi.model.ProductSummaryRsDto;
import com.zapasok.openapi.model.UpsertProductRqDto;
import com.zapasok.service.model.ProductModels.ProductDetailResponse;
import com.zapasok.service.model.ProductModels.ProductListResponse;
import com.zapasok.service.model.ProductModels.ProductSummaryResponse;
import com.zapasok.service.model.ProductModels.UpsertProductRequest;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", uses = CommonDtoMapper.class)
public interface ProductDtoMapper {

	ProductListRsDto map(ProductListResponse model);

	ProductDetailRsDto map(ProductDetailResponse model);

	ProductSummaryRsDto map(ProductSummaryResponse model);

	UpsertProductRequest map(UpsertProductRqDto dto);

}
