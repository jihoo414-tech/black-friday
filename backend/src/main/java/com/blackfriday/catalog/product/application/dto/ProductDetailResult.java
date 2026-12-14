package com.blackfriday.catalog.product.application.dto;

import com.blackfriday.catalog.product.domain.Product;
import java.util.List;

/** 고객이 보는 상품 상세. 브랜드 이름과 정가는 상품 밖에서 읽어 합친다. */
public record ProductDetailResult(Long id, String brandName, String name, long listPrice,
		List<ProductResult.OptionResult> options) {

	public static ProductDetailResult of(Product product, String brandName, long listPrice) {
		List<ProductResult.OptionResult> options = product.getOptions().stream()
				.map(option -> new ProductResult.OptionResult(
						option.getId(), option.getSpec().color(), option.getSpec().size()))
				.toList();
		return new ProductDetailResult(product.getId(), brandName, product.getName(), listPrice, options);
	}
}
