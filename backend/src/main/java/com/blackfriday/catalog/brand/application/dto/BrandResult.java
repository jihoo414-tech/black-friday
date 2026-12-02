package com.blackfriday.catalog.brand.application.dto;

import com.blackfriday.catalog.brand.domain.Brand;

public record BrandResult(Long id, String name) {

	public static BrandResult from(Brand brand) {
		return new BrandResult(brand.getId(), brand.getName());
	}
}
