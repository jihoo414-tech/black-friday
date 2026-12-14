package com.blackfriday.catalog.product.presentation;

import com.blackfriday.catalog.product.application.ProductService;
import com.blackfriday.catalog.product.presentation.dto.ListParams;
import com.blackfriday.catalog.product.presentation.dto.ProductDetailResponse;
import com.blackfriday.catalog.product.presentation.dto.ProductListResponse;
import com.blackfriday.global.web.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** 비회원과 고객이 보는 상품 API. SecurityConfig의 공개 경로에 있다. */
@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

	private final ProductService productService;

	/**
	 * GET 요청이라 본문이 아니라 쿼리 파라미터(?cursor=...&size=20)를 ListParams에 묶는다.
	 * cursor 형식과 size 범위는 @Valid가 막는다.
	 */
	@GetMapping
	ApiResponse<ProductListResponse> getProducts(@Valid ListParams params) {
		return ApiResponse.ok(ProductListResponse.from(productService.getProducts(params.toQuery())));
	}

	/** id가 숫자가 아니면 타입 변환 실패로 400, 없는 상품이면 404다. */
	@GetMapping("/{id}")
	ApiResponse<ProductDetailResponse> getProduct(@PathVariable Long id) {
		return ApiResponse.ok(ProductDetailResponse.from(productService.getProduct(id)));
	}
}
