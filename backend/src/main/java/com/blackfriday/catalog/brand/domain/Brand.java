package com.blackfriday.catalog.brand.domain;

import com.blackfriday.global.web.BusinessException;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;

/** 상품을 파는 입점 브랜드. 이름 중복은 BrandService가 미리 조회해 막고, 동시 요청은 brand_name_uk가 막는다. */
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Brand {

	static final int NAME_MAX_LENGTH = 100;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private String name;

	private Instant createdAt;

	private Brand(String name, Instant createdAt) {
		this.name = name;
		this.createdAt = createdAt;
	}

	public static Brand register(String name, Instant now) {
		return new Brand(normalize(name), now);
	}

	private static String normalize(String name) {
		String stripped = name == null ? "" : name.strip();
		if (stripped.isEmpty() || stripped.length() > NAME_MAX_LENGTH) {
			throw new BusinessException(BrandErrorCode.INVALID_BRAND_NAME);
		}
		return stripped;
	}
}
