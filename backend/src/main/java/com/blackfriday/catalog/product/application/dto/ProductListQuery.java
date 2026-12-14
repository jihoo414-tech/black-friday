package com.blackfriday.catalog.product.application.dto;

/**
 * 상품 목록 한 페이지를 조회할 조건. cursor는 이전 페이지 마지막 상품의 ID이고, null이면 첫 페이지다.
 * 커서 문자열을 푸는 일은 presentation이 하고, 응용 서비스는 풀린 값만 받는다.
 */
public record ProductListQuery(Long cursor, int size) {
}
