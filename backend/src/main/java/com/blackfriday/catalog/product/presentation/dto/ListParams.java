package com.blackfriday.catalog.product.presentation.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

/**
 * 상품 목록 쿼리 파라미터(GET /api/products?cursor=...&size=20).
 * cursor는 이전 응답의 nextCursor를 그대로 보내고, 없으면 첫 페이지다. size가 없으면 20개다.
 */
public record ListParams(
		String cursor,
		@Min(1) @Max(100) Integer size) {

	private static final int DEFAULT_SIZE = 20;

	public ListParams {
		if (size == null) {
			size = DEFAULT_SIZE;
		}
	}
}
