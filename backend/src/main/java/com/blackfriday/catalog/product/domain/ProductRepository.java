package com.blackfriday.catalog.product.domain;

import java.util.List;
import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProductRepository extends JpaRepository<Product, Long> {

	/**
	 * 최신 상품부터(id 내림차순) cursor보다 작은 ID의 상품을 limit개까지 읽는다. cursor가 null이면 첫 페이지다.
	 * Product는 브랜드를 ID로만 가리키므로 Brand와 명시적으로 조인해 브랜드 이름을 함께 읽는다.
	 */
	@Query("""
			select new com.blackfriday.catalog.product.domain.ProductS	ummary(p.id, b.name, p.name)
			from Product p
			join Brand b on b.id = p.brandId
			where :cursor is null or p.id < :cursor
			order by p.id desc
			""")
	List<ProductSummary> findPage(@Param("cursor") Long cursor, Limit limit);
}
