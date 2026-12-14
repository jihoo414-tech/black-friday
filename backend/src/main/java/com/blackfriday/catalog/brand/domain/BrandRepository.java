package com.blackfriday.catalog.brand.domain;

import org.springframework.data.jpa.repository.JpaRepository;

public interface BrandRepository extends JpaRepository<Brand, Long> {

	/** name 컬럼의 정렬 규칙을 따르므로 대소문자만 다른 이름도 있다고 본다. brand_name_uk와 같은 기준이다. */
	boolean existsByName(String name);
}
