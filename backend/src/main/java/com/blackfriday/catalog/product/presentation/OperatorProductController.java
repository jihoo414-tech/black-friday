package com.blackfriday.catalog.product.presentation;

import com.blackfriday.catalog.product.application.ProductService;
import com.blackfriday.catalog.product.presentation.dto.ProductResponse;
import com.blackfriday.catalog.product.presentation.dto.RegisterProductRequest;
import com.blackfriday.global.web.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** 운영자 역할 검사는 SecurityConfig의 /api/operator/** 규칙이 한다. */
@RestController
@RequestMapping("/api/operator/products")
@RequiredArgsConstructor
class OperatorProductController {

	private final ProductService productService;

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	ApiResponse<ProductResponse> register(@Valid @RequestBody RegisterProductRequest request) {
		return ApiResponse.ok(ProductResponse.from(productService.register(request.toCommand())));
	}
}
