package com.blackfriday.catalog.presentation.dto;

import com.blackfriday.catalog.application.dto.BrandResult;

public record BrandResponse(Long id, String name) {

	public static BrandResponse from(BrandResult result) {
		return new BrandResponse(result.id(), result.name());
	}
}
