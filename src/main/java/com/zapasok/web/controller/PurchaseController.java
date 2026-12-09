package com.zapasok.web.controller;

import java.nio.charset.StandardCharsets;

import com.zapasok.openapi.api.PurchaseApi;
import com.zapasok.openapi.model.PurchasePlanRsDto;
import com.zapasok.service.PurchaseService;
import com.zapasok.web.mapper.PurchaseDtoMapper;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@RestController
@RequiredArgsConstructor
public class PurchaseController implements PurchaseApi {

	private final PurchaseService purchaseService;
	private final PurchaseDtoMapper mapper;

	@Override
	public PurchasePlanRsDto getPurchasePlan() {
		return mapper.map(purchaseService.plan());
	}

	@Override
	public String exportPurchaseCsv() {
		if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attrs
				&& attrs.getResponse() != null) {
			HttpServletResponse response = attrs.getResponse();
			response.setCharacterEncoding(StandardCharsets.UTF_8.name());
			response.setHeader(
					HttpHeaders.CONTENT_DISPOSITION,
					ContentDisposition.attachment()
							.filename(purchaseService.csvFileName(), StandardCharsets.UTF_8)
							.build()
							.toString()
			);
		}
		return purchaseService.toCsv();
	}

}
