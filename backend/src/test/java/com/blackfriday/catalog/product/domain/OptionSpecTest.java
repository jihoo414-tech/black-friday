package com.blackfriday.catalog.product.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.blackfriday.global.web.BusinessException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class OptionSpecTest {

	@Test
	void 색상과_사이즈의_앞뒤_공백을_지운다() {
		OptionSpec spec = new OptionSpec(" 블랙 ", " M ");

		assertThat(spec).isEqualTo(new OptionSpec("블랙", "M"));
	}

	@ParameterizedTest
	@NullAndEmptySource
	@ValueSource(strings = {"   "})
	void 색상이_비어_있으면_만들_수_없다(String color) {
		assertThatThrownBy(() -> new OptionSpec(color, "M"))
				.isInstanceOf(BusinessException.class)
				.extracting(e -> ((BusinessException) e).errorCode())
				.isEqualTo(ProductErrorCode.INVALID_OPTION);
	}

	@ParameterizedTest
	@NullAndEmptySource
	@ValueSource(strings = {"   "})
	void 사이즈가_비어_있으면_만들_수_없다(String size) {
		assertThatThrownBy(() -> new OptionSpec("블랙", size))
				.isInstanceOf(BusinessException.class)
				.extracting(e -> ((BusinessException) e).errorCode())
				.isEqualTo(ProductErrorCode.INVALID_OPTION);
	}

	@Test
	void 색상과_사이즈는_50자까지_쓸_수_있다() {
		OptionSpec spec = new OptionSpec("가".repeat(50), "나".repeat(50));

		assertThat(spec.color()).hasSize(50);
		assertThat(spec.size()).hasSize(50);
	}

	@Test
	void 색상이_51자면_만들_수_없다() {
		assertThatThrownBy(() -> new OptionSpec("가".repeat(51), "M"))
				.isInstanceOf(BusinessException.class);
	}

	@Test
	void 사이즈가_51자면_만들_수_없다() {
		assertThatThrownBy(() -> new OptionSpec("블랙", "가".repeat(51)))
				.isInstanceOf(BusinessException.class);
	}

	@Test
	void 대소문자가_다르면_다른_조합이다() {
		assertThat(new OptionSpec("Black", "M")).isNotEqualTo(new OptionSpec("black", "M"));
	}
}
