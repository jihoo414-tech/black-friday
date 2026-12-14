package com.blackfriday.catalog.product.application.dto;

import com.blackfriday.catalog.product.domain.ProductSummary;
import java.util.List;

/**
 * 상품 목록 한 페이지. nextCursor는 이 페이지 마지막 상품의 ID이고, 다음 페이지가 없으면 null이다.
 * 커서를 문자열로 바꾸는 일은 presentation이 한다.
 */
public record ProductPageResult(List<Item> items, Long nextCursor) {

	/** 정가는 카탈로그가 갖지 않으므로(ADR-007) 가격 모듈에서 받아 붙인다. */
	public record Item(Long id, String brandName, String name, long listPrice) {

		public static Item of(ProductSummary summary, long listPrice) {
			return new Item(summary.id(), summary.brandName(), summary.name(), listPrice);
		}
	}
}
