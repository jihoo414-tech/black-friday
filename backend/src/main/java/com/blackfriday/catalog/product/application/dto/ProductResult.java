package com.blackfriday.catalog.product.application.dto;

import com.blackfriday.catalog.product.domain.Product;
import java.util.List;

/** 정가는 카탈로그가 갖지 않으므로(ADR-007) 상품과 따로 받아 합친다. */
public record ProductResult(Long id, Long brandId, String name, long listPrice, List<OptionResult> options) {

	public static ProductResult of(Product product, long listPrice) {
		List<OptionResult> options = product.getOptions().stream()
				.map(option -> new OptionResult(option.getId(), option.getSpec().color(), option.getSpec().size()))
				.toList();
		return new ProductResult(product.getId(), product.getBrandId(), product.getName(), listPrice, options);
	}

	public record OptionResult(Long id, String color, String size) {
	}
}
