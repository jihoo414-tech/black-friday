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
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.client.RestTestClient.ResponseSpec;

class ProductApiTest extends ApiTest {

	@Autowired
	ProductRepository productRepository;

	@Autowired
	ListPriceRepository listPriceRepository;

	String token;
	String brandName;
	Long brandId;

	@BeforeEach
	void setUp() {
		token = operatorToken();
		brandName = "브랜드-" + UUID.randomUUID();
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

	// 상품 목록. 테스트끼리 DB를 공유하므로, 다른 테스트의 상품과 섞이지 않게 방금 등록한 상품 ID 바로 위를 cursor로 준다.

	@Test
	void 비회원이_최신_상품부터_브랜드명_상품명_정가를_본다() {
		String olderName = uniqueName();
		String newerName = uniqueName();
		Long older = createdId(register(token, body(brandId, olderName, 139000L, List.of(option("Black", "260")))));
		Long newer = createdId(register(token, body(brandId, newerName, 99000L, List.of(option("White", "FREE")))));

		list("?cursor=" + (newer + 1) + "&size=2")
				.expectStatus().isOk()
				.expectBody()
				.jsonPath("$.data.items.length()").isEqualTo(2)
				.jsonPath("$.data.items[0].id").isEqualTo(newer)
				.jsonPath("$.data.items[0].brandName").isEqualTo(brandName)
				.jsonPath("$.data.items[0].name").isEqualTo(newerName)
				.jsonPath("$.data.items[0].listPrice").isEqualTo(99000)
				.jsonPath("$.data.items[0].options").doesNotExist()
				.jsonPath("$.data.items[1].id").isEqualTo(older)
				.jsonPath("$.data.items[1].listPrice").isEqualTo(139000);
	}

	@Test
	void cursor가_없으면_가장_최근_상품부터_본다() {
		Long newest = createdId(register(token, body(brandId, uniqueName(), 139000L, List.of(option("Black", "260")))));

		list("?size=1")
				.expectStatus().isOk()
				.expectBody()
				.jsonPath("$.data.items[0].id").isEqualTo(newest);
	}

	@Test
	void nextCursor로_다음_페이지를_이어서_본다() {
		Long first = createdId(register(token, body(brandId, uniqueName(), 139000L, List.of(option("Black", "260")))));
		Long second = createdId(register(token, body(brandId, uniqueName(), 139000L, List.of(option("Black", "260")))));
		Long third = createdId(register(token, body(brandId, uniqueName(), 139000L, List.of(option("Black", "260")))));

		list("?cursor=" + (third + 1) + "&size=2")
				.expectStatus().isOk()
				.expectBody()
				.jsonPath("$.data.items.length()").isEqualTo(2)
				.jsonPath("$.data.items[0].id").isEqualTo(third)
				.jsonPath("$.data.items[1].id").isEqualTo(second)
				.jsonPath("$.data.nextCursor").isEqualTo(String.valueOf(second));

		list("?cursor=" + second + "&size=2")
				.expectStatus().isOk()
				.expectBody()
				.jsonPath("$.data.items[0].id").isEqualTo(first);
	}

	@Test
	void 더_볼_상품이_없으면_빈_목록과_null_커서다() {
		list("?cursor=1")
				.expectStatus().isOk()
				.expectBody()
				.jsonPath("$.data.items.length()").isEqualTo(0)
				.jsonPath("$.data.nextCursor").isEmpty();
	}

	@ParameterizedTest
	@ValueSource(strings = {"abc", "0", "-5", "007", "", "10000000000000000000"})
	void cursor가_상품_ID_형식이_아니면_400이다(String cursor) {
		list("?cursor=" + cursor)
				.expectStatus().isBadRequest()
				.expectBody()
				.jsonPath("$.error.code").isEqualTo("INVALID_INPUT")
				.jsonPath("$.error.fields[0].field").isEqualTo("cursor");
	}

	@ParameterizedTest
	@ValueSource(ints = {0, 101})
	void size가_1에서_100_사이가_아니면_400이다(int size) {
		list("?size=" + size)
				.expectStatus().isBadRequest()
				.expectBody()
				.jsonPath("$.error.code").isEqualTo("INVALID_INPUT")
				.jsonPath("$.error.fields[0].field").isEqualTo("size");
	}

	// 상품 상세

	@Test
	void 비회원이_상세에서_브랜드명_상품명_정가_옵션을_등록_순으로_본다() {
		String name = uniqueName();
		Long id = createdId(register(token,
				body(brandId, name, 139000L, List.of(option("White", "260"), option("Black", "260"), option("Black", "270")))));

		detail(String.valueOf(id))
				.expectStatus().isOk()
				.expectBody()
				.jsonPath("$.data.id").isEqualTo(id)
				.jsonPath("$.data.brandName").isEqualTo(brandName)
				.jsonPath("$.data.name").isEqualTo(name)
				.jsonPath("$.data.listPrice").isEqualTo(139000)
				.jsonPath("$.data.options.length()").isEqualTo(3)
				.jsonPath("$.data.options[0].id").isNumber()
				.jsonPath("$.data.options[0].color").isEqualTo("White")
				.jsonPath("$.data.options[0].size").isEqualTo("260")
				.jsonPath("$.data.options[1].color").isEqualTo("Black")
				.jsonPath("$.data.options[2].size").isEqualTo("270");
	}

	@Test
	void 없는_상품이면_404다() {
		detail(String.valueOf(Long.MAX_VALUE))
				.expectStatus().isNotFound()
				.expectBody()
				.jsonPath("$.error.code").isEqualTo("CATALOG_PRODUCT_NOT_FOUND");
	}

	@Test
	void 상품_ID가_숫자가_아니면_400이다() {
		detail("abc")
				.expectStatus().isBadRequest()
				.expectBody()
				.jsonPath("$.error.code").isEqualTo("INVALID_INPUT");
	}

	/** 로그인 쿠키 없이 부른다. */
	private ResponseSpec list(String query) {
		return api.get().uri("/api/products" + query).exchange();
	}

	/** 로그인 쿠키 없이 부른다. */
	private ResponseSpec detail(String id) {
		return api.get().uri("/api/products/" + id).exchange();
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
				.body(Map.of("name", brandName))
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
