package com.blackfriday.catalog.brand.presentation;

import com.blackfriday.catalog.brand.application.BrandService;
import com.blackfriday.catalog.brand.presentation.dto.BrandResponse;
import com.blackfriday.catalog.brand.presentation.dto.RegisterBrandRequest;
import com.blackfriday.global.web.ApiResponse;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** 운영자 역할 검사는 SecurityConfig의 /api/operator/** 규칙이 한다. */
@RestController
@RequestMapping("/api/operator/brands")
@RequiredArgsConstructor
class OperatorBrandController {

	private final BrandService brandService;

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	ApiResponse<BrandResponse> register(@RequestBody RegisterBrandRequest request) {
		return ApiResponse.ok(BrandResponse.from(brandService.register(request.name())));
	}

	@GetMapping
	ApiResponse<List<BrandResponse>> getBrands() {
		return ApiResponse.ok(brandService.getBrands().stream().map(BrandResponse::from).toList());
	}
}
