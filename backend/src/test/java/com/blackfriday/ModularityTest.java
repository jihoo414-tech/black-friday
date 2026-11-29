package com.blackfriday;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModule;
import org.springframework.modulith.core.ApplicationModules;

class ModularityTest {

	ApplicationModules modules = ApplicationModules.of(BlackFridayApplication.class);

	@Test
	void 명세의_모듈_10개와_공통_모듈이_있다() {
		assertThat(modules.stream().map(ApplicationModule::getDisplayName))
				.containsExactlyInAnyOrder("가격", "재고", "쿠폰", "주문", "장바구니",
						"결제", "판매 집계", "카탈로그", "대기열", "회원", "공통");
	}

	@Test
	void 모듈_경계를_지킨다() {
		modules.verify();
	}
}
