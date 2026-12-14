package com.blackfriday.catalog.product.domain;

/**
 * 상품 목록 한 줄. 옵션은 상세에서만 보여 주므로 읽지 않는다.
 * 엔티티가 아니라 JPQL 프로젝션이라 options 지연 로딩이 일어나지 않는다.
 */
public record ProductSummary(Long id, String brandName, String name) {
}
