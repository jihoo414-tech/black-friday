package com.blackfriday.catalog.product.presentation;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** 비회원과 고객이 보는 상품 API. SecurityConfig의 공개 경로에 있다. */
@RestController
@RequestMapping("/api/products")
public class ProductController {
}
