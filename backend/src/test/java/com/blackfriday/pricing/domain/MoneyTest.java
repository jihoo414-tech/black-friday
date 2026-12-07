package com.blackfriday.pricing.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.blackfriday.global.web.BusinessException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class MoneyTest {

	@Test
	void 금액은_1원부터_만들_수_있다() {
		assertThat(new Money(1).amount()).isEqualTo(1);
	}

	@ParameterizedTest
	@ValueSource(longs = {0, -1, Long.MIN_VALUE})
	void 금액이_0원_이하면_만들_수_없다(long amount) {
		assertThatThrownBy(() -> new Money(amount))
				.isInstanceOf(BusinessException.class)
				.extracting(e -> ((BusinessException) e).errorCode())
				.isEqualTo(PricingErrorCode.INVALID_MONEY);
	}

	@Test
	void 같은_금액이면_같은_값이다() {
		assertThat(new Money(1000)).isEqualTo(new Money(1000));
	}
}
