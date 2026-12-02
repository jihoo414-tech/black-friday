package com.blackfriday.catalog.brand.presentation.dto;

/** 이름 규칙(공백 제거, 1~100자)은 Brand가 검사한다. */
public record RegisterBrandRequest(String name) {
}
