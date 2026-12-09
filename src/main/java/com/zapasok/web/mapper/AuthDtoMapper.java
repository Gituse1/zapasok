package com.zapasok.web.mapper;

import com.zapasok.openapi.model.CsrfTokenRsDto;
import com.zapasok.openapi.model.PasswordResetRqDto;
import com.zapasok.openapi.model.RecoveryAcceptedRsDto;
import com.zapasok.openapi.model.RecoveryVerifyRsDto;
import com.zapasok.openapi.model.SessionInfoRsDto;
import com.zapasok.service.model.AuthModels.PasswordResetRequest;
import com.zapasok.service.model.AuthModels.RecoveryAcceptedResponse;
import com.zapasok.service.model.AuthModels.RecoveryVerifyResponse;
import com.zapasok.service.model.AuthModels.SessionInfoModel;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring", uses = CommonDtoMapper.class)
public interface AuthDtoMapper {

	default CsrfTokenRsDto toCsrfDto(String token) {
		return new CsrfTokenRsDto(token);
	}

	SessionInfoRsDto map(SessionInfoModel model);

	RecoveryAcceptedRsDto map(RecoveryAcceptedResponse model);

	RecoveryVerifyRsDto map(RecoveryVerifyResponse model);

	PasswordResetRequest map(PasswordResetRqDto dto);

}
