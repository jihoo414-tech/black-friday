package com.blackfriday.catalog.product;

import static org.assertj.core.api.Assertions.assertThat;

import com.blackfriday.ApiTest;
import com.blackfriday.catalog.product.domain.ProductRepository;
import com.blackfriday.pricing.listprice.domain.ListPriceRepository;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.client.RestTestClient.ResponseSpec;

class ProductApiTest extends ApiTest {

	@Autowired
	ProductRepository productRepository;

	@Autowired
	ListPriceRepository listPriceRepository;

	String token;
	Long brandId;

	@BeforeEach
	void setUp() {
		token = operatorToken();
		brandId = registerBrand();
	}

	@Test
	void 운영자가_상품을_등록하면_201과_상품_정가_옵션을_돌려준다() {
		String name = uniqueName();

		register(token, body(brandId, "  " + name + " ", 139000L, List.of(option("Black", "260"), option("White", "260"))))
				.expectStatus().isCreated()
				.expectBody()
				.jsonPath("$.data.id").isNumber()
				.jsonPath("$.data.brandId").isEqualTo(brandId)
				.jsonPath("$.data.name").isEqualTo(name)
				.jsonPath("$.data.listPrice").isEqualTo(139000)
				.jsonPath("$.data.options.length()").isEqualTo(2)
				.jsonPath("$.data.options[0].id").isNumber()
				.jsonPath("$.data.options[0].color").isEqualTo("Black")
				.jsonPath("$.data.options[0].size").isEqualTo("260");
	}

	@Test
	void 등록한_상품의_정가는_가격_모듈에_저장된다() {
		Long productId = createdId(register(token, body(brandId, uniqueName(), 139000L, List.of(option("Black", "260")))));

		assertThat(listPriceRepository.findById(productId))
				.hasValueSatisfying(listPrice -> assertThat(listPrice.getMoney().amount()).isEqualTo(139000));
	}

	@Test
	void 정가_저장이_실패하면_상품도_저장되지_않는다() {
		String name = uniqueName();

		register(token, body(brandId, name, 0L, List.of(option("Black", "260"))))
				.expectStatus().isBadRequest()
				.expectBody()
				.jsonPath("$.error.code").isEqualTo("PRICING_INVALID_MONEY");

		assertThat(productRepository.findAll()).noneMatch(product -> product.getName().equals(name));
	}

	@Test
	void 없는_브랜드면_404다() {
		register(token, body(Long.MAX_VALUE, uniqueName(), 139000L, List.of(option("Black", "260"))))
				.expectStatus().isNotFound()
				.expectBody()
				.jsonPath("$.error.code").isEqualTo("CATALOG_BRAND_NOT_FOUND");
	}

	@Test
	void 같은_옵션_조합이_있으면_400이다() {
		register(token, body(brandId, uniqueName(), 139000L, List.of(option("Black", "260"), option(" Black", "260 "))))
				.expectStatus().isBadRequest()
				.expectBody()
				.jsonPath("$.error.code").isEqualTo("CATALOG_DUPLICATE_OPTION");
	}

	@Test
	void 옵션이_없으면_400이다() {
		register(token, body(brandId, uniqueName(), 139000L, null))
				.expectStatus().isBadRequest()
				.expectBody()
				.jsonPath("$.error.code").isEqualTo("CATALOG_OPTION_REQUIRED");
	}

	@Test
	void 정가가_없으면_400이다() {
		register(token, body(brandId, uniqueName(), null, List.of(option("Black", "260"))))
				.expectStatus().isBadRequest()
				.expectBody()
				.jsonPath("$.error.code").isEqualTo("INVALID_INPUT");
	}

	@Test
	void 고객은_상품을_등록할_수_없다() {
		register(customerToken(), body(brandId, uniqueName(), 139000L, List.of(option("Black", "260"))))
				.expectStatus().isForbidden();
	}

	private ResponseSpec register(String accessToken, Map<String, Object> body) {
		return api.post().uri("/api/operator/products")
				.cookie("access_token", accessToken)
				.contentType(MediaType.APPLICATION_JSON)
				.body(body)
				.exchange();
	}

	/** null 값은 키째 빼서 보낸다. */
	private static Map<String, Object> body(Long brandId, String name, Long listPrice, List<Map<String, String>> options) {
		Map<String, Object> body = new HashMap<>();
		body.put("brandId", brandId);
		body.put("name", name);
		if (listPrice != null) {
			body.put("listPrice", listPrice);
		}
		if (options != null) {
			body.put("options", options);
		}
		return body;
	}

	private static Map<String, String> option(String color, String size) {
		return Map.of("color", color, "size", size);
	}

	private Long registerBrand() {
		return createdId(api.post().uri("/api/operator/brands")
				.cookie("access_token", token)
				.contentType(MediaType.APPLICATION_JSON)
				.body(Map.of("name", "브랜드-" + UUID.randomUUID()))
				.exchange());
	}

	/** 201 응답의 data.id. */
	private static Long createdId(ResponseSpec response) {
		Map<?, ?> body = response.expectStatus().isCreated().returnResult(Map.class).getResponseBody();
		return ((Number) ((Map<?, ?>) body.get("data")).get("id")).longValue();
	}

	private static String uniqueName() {
		return "상품-" + UUID.randomUUID();
	}
}
