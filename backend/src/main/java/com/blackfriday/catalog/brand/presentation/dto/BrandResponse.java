package com.blackfriday.catalog.brand.presentation.dto;

import com.blackfriday.catalog.brand.application.dto.BrandResult;

public record BrandResponse(Long id, String name) {

	public static BrandResponse from(BrandResult result) {
		return new BrandResponse(result.id(), result.name());
	}
}
