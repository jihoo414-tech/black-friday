package com.blackfriday.catalog.product.application.dto;

import java.util.List;

/**
 * 상품 목록 한 페이지. nextCursor는 이 페이지 마지막 상품의 ID이고, 다음 페이지가 없으면 null이다.
 * 커서를 문자열로 바꾸는 일은 presentation이 한다.
 */
public record ProductPageResult(List<Item> items, Long nextCursor) {

	public record Item(Long id, String brandName, String name) {
	}
}
