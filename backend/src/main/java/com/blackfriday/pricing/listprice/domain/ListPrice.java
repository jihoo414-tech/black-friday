package com.blackfriday.pricing.listprice.domain;

import com.blackfriday.pricing.domain.Money;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** 상품의 정가. 상품마다 하나이고 이력은 없다. 세일이 있어도 정가는 바뀌지 않는다 (ADR-007). */
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ListPrice {

	/** 카탈로그의 상품 ID. 직접 넣는 값이라 생성 전략이 없다. */
	@Id
	private Long productId;

	/** 컬럼은 amount. */
	@Embedded
	private Money money;

	private ListPrice(Long productId, Money money) {
		this.productId = productId;
		this.money = money;
	}

	public static ListPrice register(Long productId, Money money) {
		return new ListPrice(productId, money);
	}
}
