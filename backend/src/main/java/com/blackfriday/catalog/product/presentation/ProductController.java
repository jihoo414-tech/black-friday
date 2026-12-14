package com.blackfriday.catalog.product.presentation;

import com.blackfriday.catalog.product.application.dto.ProductListQuery;
import com.blackfriday.catalog.product.presentation.dto.ListParams;
import com.blackfriday.global.web.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** 비회원과 고객이 보는 상품 API. SecurityConfig의 공개 경로에 있다. */
@RestController
@RequestMapping("/api/products")
public class ProductController {

	/**
	 * GET 요청이라 본문이 아니라 쿼리 파라미터(?cursor=...&size=20)를 ListParams에 묶는다.
	 * size가 1~100을 벗어나면 @Valid가 막는다.
	 */
	@GetMapping
	ApiResponse<Void> getProducts(@Valid ListParams params) {
		ProductListQuery query = params.toQuery();
		// TODO: query로 ProductService의 커서 조회를 부르고 응답 형식을 만든다.
		throw new UnsupportedOperationException("상품 목록 조회는 아직 구현하지 않았습니다.");
	}
}
