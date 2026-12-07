package com.blackfriday.catalog.product.presentation.dto;

import com.blackfriday.catalog.product.application.dto.RegisterProductCommand;
import jakarta.validation.constraints.NotNull;
import java.util.List;

/**
 * 상품 등록 요청. 옵션은 색상·사이즈 조합을 한 줄에 하나씩 받는다.
 * null이면 도메인에 닿기 전에 500이 나는 값만 여기서 막고,
 * 이름·옵션·금액 규칙은 Product, OptionSpec, Money가 검사한다.
 */
public record RegisterProductRequest(
		@NotNull Long brandId,
		String name,
		@NotNull Long listPrice,
		List<@NotNull OptionRequest> options) {

	public RegisterProductCommand toCommand() {
		List<RegisterProductCommand.Option> commandOptions = options == null ? null : options.stream()
				.map(option -> new RegisterProductCommand.Option(option.color(), option.size()))
				.toList();
		return new RegisterProductCommand(brandId, name, listPrice, commandOptions);
	}

	public record OptionRequest(String color, String size) {
	}
}
