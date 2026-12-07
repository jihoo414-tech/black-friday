package com.blackfriday.catalog.product.presentation.dto;

import com.blackfriday.catalog.product.application.dto.ProductResult;
import java.util.List;

public record ProductResponse(Long id, Long brandId, String name, long listPrice, List<OptionResponse> options) {

	public static ProductResponse from(ProductResult result) {
		List<OptionResponse> options = result.options().stream()
				.map(option -> new OptionResponse(option.id(), option.color(), option.size()))
				.toList();
		return new ProductResponse(result.id(), result.brandId(), result.name(), result.listPrice(), options);
	}

	public record OptionResponse(Long id, String color, String size) {
	}
}
