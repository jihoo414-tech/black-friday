package com.blackfriday.catalog.product.presentation.dto;

import com.blackfriday.catalog.product.application.dto.ProductListQuery;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;

/**
 * 상품 목록 쿼리 파라미터(GET /api/products?cursor=...&size=20).
 * cursor는 이전 응답의 nextCursor를 그대로 보내고, 없으면 첫 페이지다. size가 없으면 20개다.
 * cursor는 정렬이 늘어 형식이 바뀔 수 있게 문자열로 받는다. 지금은 상품 ID를 그대로 쓴다.
 */
public record ListParams(
		// 0으로 시작하지 않는 1~18자리 숫자. 19자리는 Long 범위를 넘을 수 있어 막는다. 빈 문자열도 400이다.
		@Pattern(regexp = "[1-9]\\d{0,17}", message = "이전 응답의 nextCursor를 그대로 보내 주세요.") String cursor,
		@Min(1) @Max(100) Integer size) {

	private static final int DEFAULT_SIZE = 20;

	public ListParams {
		if (size == null) {
			size = DEFAULT_SIZE;
		}
	}

	/** @Valid를 통과한 값만 들어오므로 parseLong은 실패하지 않는다. */
	public ProductListQuery toQuery() {
		Long cursorId = cursor == null ? null : Long.parseLong(cursor);
		return new ProductListQuery(cursorId, size);
	}
}
