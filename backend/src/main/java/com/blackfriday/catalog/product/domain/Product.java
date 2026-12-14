package com.blackfriday.catalog.product.domain;

import com.blackfriday.global.web.BusinessException;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

/** 브랜드가 파는 판매 대상의 설명. 가격은 가지지 않는다(정가는 가격 모듈, ADR-007). */
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Product {

	static final int NAME_MAX_LENGTH = 200;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private Long brandId;

	private String name;

	private Instant createdAt;

	@OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
	@OrderBy("id")
	@JoinColumn(name = "product_id", nullable = false, updatable = false)
	private List<ProductOption> options = new ArrayList<>();

	private Product(Long brandId, String name, Instant createdAt) {
		this.brandId = brandId;
		this.name = name;
		this.createdAt = createdAt;
	}

	/** 옵션은 하나 이상이고, 같은 색상·사이즈 조합은 하나뿐이다. */
	public static Product register(Long brandId, String name, List<OptionSpec> specs, Instant now) {
		if (specs == null || specs.isEmpty()) {
			throw new BusinessException(ProductErrorCode.OPTION_REQUIRED);
		}
		if (new HashSet<>(specs).size() != specs.size()) {
			throw new BusinessException(ProductErrorCode.DUPLICATE_OPTION);
		}
		Product product = new Product(brandId, normalize(name), now);
		specs.forEach(spec -> product.options.add(new ProductOption(spec)));
		return product;
	}

	public List<ProductOption> getOptions() {
		return List.copyOf(options);
	}

	private static String normalize(String name) {
		String stripped = name == null ? "" : name.strip();
		if (stripped.isEmpty() || stripped.length() > NAME_MAX_LENGTH) {
			throw new BusinessException(ProductErrorCode.INVALID_PRODUCT_NAME);
		}
		return stripped;
	}
}
