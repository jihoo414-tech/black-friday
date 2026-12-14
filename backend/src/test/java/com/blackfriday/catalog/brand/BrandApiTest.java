package com.blackfriday.catalog.brand;

import com.blackfriday.ApiTest;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.client.RestTestClient.ResponseSpec;

class BrandApiTest extends ApiTest {

	@Test
	void 운영자가_브랜드를_등록하면_201과_브랜드를_돌려준다() {
		String name = uniqueName();

		registerBrand(operatorToken(), "  " + name + "  ")
				.expectStatus().isCreated()
				.expectBody()
				.jsonPath("$.success").isEqualTo(true)
				.jsonPath("$.data.id").isNumber()
				.jsonPath("$.data.name").isEqualTo(name);
	}

	@Test
	void 등록한_브랜드는_목록에_보인다() {
		String token = operatorToken();
		String name = uniqueName();
		registerBrand(token, name);

		api.get().uri("/api/operator/brands")
				.cookie("access_token", token)
				.exchange()
				.expectStatus().isOk()
				.expectBody()
				.jsonPath("$.data[?(@.name == '" + name + "')]").exists();
	}

	@Test
	void 이미_등록된_이름이면_409다() {
		String token = operatorToken();
		String name = uniqueName();
		registerBrand(token, name);

		registerBrand(token, name)
				.expectStatus().isEqualTo(409)
				.expectBody()
				.jsonPath("$.error.code").isEqualTo("CATALOG_DUPLICATE_BRAND_NAME");
	}

	@Test
	void 대소문자만_다른_이름도_409다() {
		String token = operatorToken();
		String name = uniqueName().toLowerCase();
		registerBrand(token, name);

		registerBrand(token, name.toUpperCase())
				.expectStatus().isEqualTo(409)
				.expectBody()
				.jsonPath("$.error.code").isEqualTo("CATALOG_DUPLICATE_BRAND_NAME");
	}

	@Test
	void 이름이_비어_있으면_400이다() {
		registerBrand(operatorToken(), "   ")
				.expectStatus().isBadRequest()
				.expectBody()
				.jsonPath("$.error.code").isEqualTo("CATALOG_INVALID_BRAND_NAME");
	}

	@Test
	void 고객은_브랜드를_등록할_수_없다() {
		registerBrand(customerToken(), uniqueName())
				.expectStatus().isForbidden()
				.expectBody()
				.jsonPath("$.error.code").isEqualTo("FORBIDDEN");
	}

	@Test
	void 비회원은_브랜드를_등록할_수_없다() {
		api.post().uri("/api/operator/brands")
				.contentType(MediaType.APPLICATION_JSON)
				.body(Map.of("name", uniqueName()))
				.exchange()
				.expectStatus().isUnauthorized();
	}

	private ResponseSpec registerBrand(String accessToken, String name) {
		return api.post().uri("/api/operator/brands")
				.cookie("access_token", accessToken)
				.contentType(MediaType.APPLICATION_JSON)
				.body(Map.of("name", name))
				.exchange();
	}

	private static String uniqueName() {
		return "브랜드-" + UUID.randomUUID();
	}
}
