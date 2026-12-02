package com.blackfriday.catalog.brand.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.blackfriday.global.web.BusinessException;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class BrandTest {

	Instant now = Instant.parse("2026-12-02T00:00:00Z");

	@Test
	void 이름의_앞뒤_공백을_지우고_등록한다() {
		Brand brand = Brand.register("  나이키 ", now);

		assertThat(brand.getName()).isEqualTo("나이키");
		assertThat(brand.getCreatedAt()).isEqualTo(now);
	}

	@ParameterizedTest
	@NullAndEmptySource
	@ValueSource(strings = {"   ", "\t\n"})
	void 이름이_비어_있으면_등록할_수_없다(String name) {
		assertThatThrownBy(() -> Brand.register(name, now))
				.isInstanceOf(BusinessException.class)
				.extracting(e -> ((BusinessException) e).errorCode())
				.isEqualTo(BrandErrorCode.INVALID_BRAND_NAME);
	}

	@Test
	void 이름은_100자까지_등록할_수_있다() {
		assertThat(Brand.register("가".repeat(100), now).getName()).hasSize(100);
	}

	@Test
	void 이름이_101자면_등록할_수_없다() {
		assertThatThrownBy(() -> Brand.register("가".repeat(101), now))
				.isInstanceOf(BusinessException.class);
	}
}
