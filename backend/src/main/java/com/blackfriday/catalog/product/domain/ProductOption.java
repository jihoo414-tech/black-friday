package com.blackfriday.catalog.product.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** 상품을 실제로 고르는 단위. 재고·장바구니·주문이 이 ID로 가리킨다. Product를 통해서만 만든다. */
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ProductOption {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Embedded
	private OptionSpec spec;

	ProductOption(OptionSpec spec) {
		this.spec = spec;
	}
}
