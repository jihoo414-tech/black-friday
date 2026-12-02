package com.blackfriday.catalog.product.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.blackfriday.global.web.BusinessException;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class ProductTest {

	Instant now = Instant.parse("2026-12-02T00:00:00Z");
	List<OptionSpec> specs = List.of(new OptionSpec("블랙", "M"), new OptionSpec("블랙", "L"));

	@Test
	void 브랜드와_이름과_옵션으로_등록한다() {
		Product product = Product.register(1L, "  후드 집업 ", specs, now);

		assertThat(product.getBrandId()).isEqualTo(1L);
		assertThat(product.getName()).isEqualTo("후드 집업");
		assertThat(product.getCreatedAt()).isEqualTo(now);
		assertThat(product.getOptions()).extracting(ProductOption::getSpec).containsExactlyElementsOf(specs);
	}

	@ParameterizedTest
	@NullAndEmptySource
	@ValueSource(strings = {"   "})
	void 이름이_비어_있으면_등록할_수_없다(String name) {
		assertThatThrownBy(() -> Product.register(1L, name, specs, now))
				.isInstanceOf(BusinessException.class)
				.extracting(e -> ((BusinessException) e).errorCode())
				.isEqualTo(ProductErrorCode.INVALID_PRODUCT_NAME);
	}

	@Test
	void 이름은_200자까지_등록할_수_있다() {
		assertThat(Product.register(1L, "가".repeat(200), specs, now).getName()).hasSize(200);
	}

	@Test
	void 이름이_201자면_등록할_수_없다() {
		assertThatThrownBy(() -> Product.register(1L, "가".repeat(201), specs, now))
				.isInstanceOf(BusinessException.class);
	}

	@Test
	void 옵션이_없으면_등록할_수_없다() {
		assertThatThrownBy(() -> Product.register(1L, "후드 집업", List.of(), now))
				.isInstanceOf(BusinessException.class)
				.extracting(e -> ((BusinessException) e).errorCode())
				.isEqualTo(ProductErrorCode.OPTION_REQUIRED);
	}

	@Test
	void 같은_색상과_사이즈의_옵션이_두_번_있으면_등록할_수_없다() {
		List<OptionSpec> duplicated = List.of(new OptionSpec("블랙", "M"), new OptionSpec(" 블랙", "M "));

		assertThatThrownBy(() -> Product.register(1L, "후드 집업", duplicated, now))
				.isInstanceOf(BusinessException.class)
				.extracting(e -> ((BusinessException) e).errorCode())
				.isEqualTo(ProductErrorCode.DUPLICATE_OPTION);
	}

	@Test
	void 옵션_목록은_밖에서_바꿀_수_없다() {
		Product product = Product.register(1L, "후드 집업", specs, now);

		assertThatThrownBy(() -> product.getOptions().clear())
				.isInstanceOf(UnsupportedOperationException.class);
	}
}
