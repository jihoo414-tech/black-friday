package com.blackfriday.catalog.product.domain;

import com.blackfriday.global.web.BusinessException;
import jakarta.persistence.Embeddable;

/** 옵션을 가르는 색상과 사이즈의 조합. 같은 값이면 같은 조합이다(대소문자 구분). */
@Embeddable
public record OptionSpec(String color, String size) {

	static final int MAX_LENGTH = 50;

	public OptionSpec {
		color = normalize(color);
		size = normalize(size);
	}

	private static String normalize(String value) {
		String stripped = value == null ? "" : value.strip();
		if (stripped.isEmpty() || stripped.length() > MAX_LENGTH) {
			throw new BusinessException(ProductErrorCode.INVALID_OPTION);
		}
		return stripped;
	}
}
