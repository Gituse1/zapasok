package com.zapasok.web.mapper;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;

import com.zapasok.domain.Category;
import com.zapasok.domain.MovementType;
import com.zapasok.domain.Role;
import com.zapasok.domain.StockStatus;
import com.zapasok.domain.Unit;
import com.zapasok.openapi.model.CategoryDto;
import com.zapasok.openapi.model.MovementTypeDto;
import com.zapasok.openapi.model.StockStatusDto;
import com.zapasok.openapi.model.UnitDto;
import com.zapasok.openapi.model.UserRoleDto;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface CommonDtoMapper {

	default OffsetDateTime map(Instant value) {
		return value == null ? null : value.atOffset(ZoneOffset.UTC);
	}

	default UserRoleDto map(Role role) {
		if (role == null) {
			return null;
		}
		return switch (role) {
			case EMPLOYEE -> UserRoleDto.EMPLOYEE;
			case OWNER -> UserRoleDto.OWNER;
		};
	}

	default UnitDto map(Unit unit) {
		if (unit == null) {
			return null;
		}
		return switch (unit) {
			case KG -> UnitDto.KG;
			case L -> UnitDto.L;
			case PCS -> UnitDto.PCS;
		};
	}

	default Unit map(UnitDto unit) {
		if (unit == null) {
			return null;
		}
		return switch (unit) {
			case KG -> Unit.KG;
			case L -> Unit.L;
			case PCS -> Unit.PCS;
		};
	}

	default CategoryDto map(Category category) {
		if (category == null) {
			return null;
		}
		return switch (category) {
			case DAIRY -> CategoryDto.DAIRY;
			case COFFEE -> CategoryDto.COFFEE;
			case BAKERY -> CategoryDto.BAKERY;
			case SYRUPS -> CategoryDto.SYRUPS;
			case PACKAGING -> CategoryDto.PACKAGING;
			case GROCERY -> CategoryDto.GROCERY;
		};
	}

	default Category map(CategoryDto category) {
		if (category == null) {
			return null;
		}
		return switch (category) {
			case DAIRY -> Category.DAIRY;
			case COFFEE -> Category.COFFEE;
			case BAKERY -> Category.BAKERY;
			case SYRUPS -> Category.SYRUPS;
			case PACKAGING -> Category.PACKAGING;
			case GROCERY -> Category.GROCERY;
		};
	}

	default MovementTypeDto map(MovementType type) {
		if (type == null) {
			return null;
		}
		return switch (type) {
			case RECEIVED -> MovementTypeDto.RECEIVED;
			case USED -> MovementTypeDto.USED;
			case SPOILED -> MovementTypeDto.SPOILED;
		};
	}

	default StockStatusDto map(StockStatus status) {
		if (status == null) {
			return null;
		}
		return switch (status) {
			case OK -> StockStatusDto.OK;
			case LOW -> StockStatusDto.LOW;
			case EXPIRING -> StockStatusDto.EXPIRING;
			case CRITICAL -> StockStatusDto.CRITICAL;
			case EXPIRED -> StockStatusDto.EXPIRED;
		};
	}

}
