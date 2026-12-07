package com.blackfriday.pricing.domain;

import com.blackfriday.global.web.BusinessException;
import jakarta.persistence.Embeddable;

/** 원 단위 금액. 1원 이상만 만들 수 있다. 정가와 세일(04)이 함께 쓴다. */
@Embeddable
public record Money(long amount) {

	public Money {
		if (amount <= 0) {
			throw new BusinessException(PricingErrorCode.INVALID_MONEY);
		}
	}
}
