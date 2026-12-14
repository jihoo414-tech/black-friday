package com.blackfriday.catalog.product.presentation.dto;

import com.blackfriday.catalog.product.application.dto.ProductDetailResult;
import java.util.List;

public record ProductDetailResponse(Long id, String brandName, String name, long listPrice,
		List<OptionResponse> options) {

	public static ProductDetailResponse from(ProductDetailResult result) {
		List<OptionResponse> options = result.options().stream()
				.map(option -> new OptionResponse(option.id(), option.color(), option.size()))
				.toList();
		return new ProductDetailResponse(result.id(), result.brandName(), result.name(), result.listPrice(), options);
	}

	public record OptionResponse(Long id, String color, String size) {
	}
}
