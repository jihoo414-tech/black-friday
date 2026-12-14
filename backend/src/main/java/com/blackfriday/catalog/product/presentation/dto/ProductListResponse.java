package com.blackfriday.catalog.product.presentation.dto;

import com.blackfriday.catalog.product.application.dto.ProductPageResult;
import java.util.List;

/**
 * 상품 목록 한 페이지. nextCursor는 다음 요청의 cursor로 그대로 보내는 문자열이고, 다음 페이지가 없으면 null이다.
 * 커서를 문자열로 받으므로(ListParams) 내보낼 때도 문자열로 맞춘다.
 */
public record ProductListResponse(List<Item> items, String nextCursor) {

	public static ProductListResponse from(ProductPageResult result) {
		List<Item> items = result.items().stream()
				.map(item -> new Item(item.id(), item.brandName(), item.name(), item.listPrice()))
				.toList();
		String nextCursor = result.nextCursor() == null ? null : String.valueOf(result.nextCursor());
		return new ProductListResponse(items, nextCursor);
	}

	public record Item(Long id, String brandName, String name, long listPrice) {
	}
}
