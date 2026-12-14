# 03: 카탈로그와 정가

**What to build:** 운영자가 브랜드를 등록하고, 그 브랜드에 상품과 옵션을 등록하며 정가를 정한다. 비회원과 고객은 상품 목록과 상세에서 정가를 본다.

**Blocked by:** 02 회원가입, 로그인, 역할

**Status:** ready-for-agent

- [x] 운영자가 브랜드를 등록하고, 등록한 브랜드에 상품을 연결할 수 있다 (ADM-1)
- [x] 운영자가 상품과 옵션(사이즈 등)을 등록하고 정가를 정할 수 있다 (ADM-2)
- [x] 상품 설명은 카탈로그 모듈에, 정가는 가격 모듈에 저장된다. 카탈로그는 가격을 가지지 않는다 (ADR-007)
- [x] 비회원과 고객이 상품 목록과 상세에서 정가를 본다
- [x] 고객은 브랜드·상품 등록을 할 수 없다
- [x] 화면: 운영자 브랜드·상품 등록, 고객 상품 목록·상세

## 세션 계획

이 티켓은 세 세션에 나눠 구현한다. 각 세션은 다음 세션이 테이블이나 API를 갈아엎지 않고 이어 붙일 수 있게 만든다.

1. **첫 번째 세션**: 등록과 조회. 브랜드 등록, 상품·옵션·정가 등록, 고객 상품 목록·상세. 목록의 커서 페이지네이션(최신순)은 이 세션에서 함께 만들었다.
2. **두 번째 세션**: 수정·삭제·정가 변경·옵션 추가·숨김.
3. **세 번째 세션**: 상품 목록의 정렬, 브랜드 필터.

## 정한 것 (첫 번째 세션)

- 스키마: `V3__catalog.sql`에 `brand(id, name UK, created_at)`, `product(id, brand_id FK, name, created_at)`, `product_option(id, product_id FK, color, size, UK(product_id, color, size))`. `V4__pricing.sql`에 `list_price(product_id PK, amount BIGINT > 0)`. 모듈 사이 외래 키 없음. ERD는 `docs/erd/catalog.md`, `docs/erd/pricing.md`.
- 정가는 상품당 하나, 이력 없음. 금액은 원 단위 `BIGINT`.
- 옵션은 색상 × 사이즈 조합 하나. 둘 다 필수, 자유 입력(공백 제거, 최대 50자). 사이즈가 하나뿐이면 "FREE".
- 운영자는 옵션 조합을 한 줄씩 입력한다.
- 브랜드 이름은 중복될 수 없다. 상품은 등록할 때 브랜드 하나를 지정한다.
- 상품 등록은 한 화면, 한 번 제출, API 하나(`POST /api/operator/products`)로 한다. 카탈로그 응용 서비스가 상품과 옵션을 저장하고, 같은 트랜잭션에서 가격 모듈의 공개 인터페이스를 불러 정가를 저장한다(카탈로그 → 가격). 정가 없는 상품은 생기지 않는다. 정가 변경(두 번째 세션)은 가격 모듈의 API로 한다.
- 카탈로그 애그리거트는 Brand와 Product 둘. `ProductOption`은 Product 안의 엔티티(리포지토리 없음). Product는 Brand를 ID로 가리킨다. 상품 등록 때 브랜드가 없으면 `BRAND_NOT_FOUND`(404). 브랜드 이름 중복은 미리 조회해 도메인 에러로 막고, 동시 요청으로 생기는 UNIQUE 키 위반도 같은 에러로 바꾼다.
- API: `POST·GET /api/operator/brands`, `POST /api/operator/products`, `GET /api/products`, `GET /api/products/{id}`. 고객·비회원용 두 경로는 `SecurityConfig`의 공개 경로에 추가한다.
- 고객 화면: 목록은 브랜드명·상품명·정가, 상세는 여기에 옵션(색상, 사이즈) 나열. 옵션을 고르는 UI는 06(장바구니)에서 만든다.
- 운영자 화면: 운영자로 로그인하면 상단에 "브랜드 등록", "상품 등록" 링크가 보인다. 실제 차단은 서버 역할 검사가 맡는다.
- 옵션: 상품마다 최소 1개, 같은 조합은 하나뿐, 등록 후 색상·사이즈는 바뀌지 않는다(잘못 등록하면 숨기고 새로 추가), 가격을 갖지 않는다.
- 엔티티: Brand, Product, ProductOption(재고·장바구니·주문이 옵션 ID로 가리키고 숨김 상태가 생기므로 엔티티), 가격 모듈의 ListPrice.
- 값 객체: 색상·사이즈 조합 `OptionSpec` 하나(`ProductOption`에 `@Embedded`, 컬럼은 `color`, `size`). 공백 제거·필수·50자 검사는 생성자에서, 같은 조합 검사는 `Product`가 `equals`로 한다. 금액은 `Money`(아래 "구현하며 정한 것"). 브랜드·상품 이름은 값 객체로 두지 않는다.

## 구현하며 정한 것 (첫 번째 세션)

- 길이: 브랜드 이름 1~100자, 상품 이름 1~200자, 색상·사이즈 각 1~50자. 앞뒤 공백을 지운 뒤 `String.length()`로 센다(코드 포인트로 세지 않는다).
- 옵션의 `color`, `size` 컬럼은 `utf8mb4_bin`(대소문자 구분). 자바의 `OptionSpec.equals`와 DB의 UNIQUE 키가 같은 기준으로 중복을 판단하게 한다. 그래서 "Black"과 "black"은 다른 옵션이다.
- 브랜드 이름 중복은 서비스에서 `existsByName`으로 미리 조회해 409로 막는다. 규칙이 서비스에 드러나게 하려는 것이고, 등록은 드물어서 조회 한 번은 부담이 아니다. 동시에 같은 이름이 들어오면 둘 다 조회를 통과할 수 있으므로 `saveAndFlush`의 키 위반도 잡아 409로 바꾼다(빼면 늦은 쪽이 500이 된다). 운영자 행에 락을 거는 안은 운영자가 다르면 막지 못하고 모듈 경계를 넘어서 제외했다. 브랜드 이름은 MySQL 기본 정렬 규칙이라 대소문자만 다르면 같은 이름이다.
- 브랜드 이름 검사는 요청 DTO가 아니라 `Brand`가 한다. 그래서 응답은 `INVALID_INPUT`이 아니라 `CATALOG_INVALID_BRAND_NAME`이다.
- 패키지: `catalog.brand`, `catalog.product` 아래에 각각 `domain`, `application`, `presentation`을 둔다. 에러 코드는 `BrandErrorCode`, `ProductErrorCode`로 나누되 응답 코드는 둘 다 `CATALOG_` 접두어다.
- `Product` → `ProductOption`은 단방향 `@OneToMany` + `@JoinColumn(product_id, nullable = false)`. 옵션은 Product를 통해서만 저장·조회하고(리포지토리 없음), 옵션 규칙(최소 1개, 같은 조합 없음)은 목록 전체를 보는 Product가 지킨다. 옵션 ID로 상품을 찾아야 하면 `select p from Product p join p.options o where o.id = :id`로 찾는다.
- 정가 테이블 이름은 `list_price`(정가 = list price). `price`는 판매가와 헷갈리고, `base_price`·`original_price`·`regular_price`는 용어집이 피하는 기본가·원가·정상가다. 컬럼은 `product_id`(PK, 상품당 하나를 DB가 지킨다)와 `amount`(`CHECK > 0`)뿐이고, 이력이 없어 `created_at`·`updated_at`은 두지 않는다.
- 브랜드 세일(04)에 필요한 상품의 브랜드는 가격을 묻는 쪽이 넘긴다(`PriceQuery(productId, brandId)`). `list_price`에 `brand_id`를 저장하지 않는다. 정가와 상관없는 카탈로그 값을 복사하는 것이고, 세일이 없을 때는 쓰이지 않으며, 브랜드가 바뀌면 두 곳이 어긋날 수 있다. 묻는 쪽(카탈로그 목록·상세, 장바구니, 주문)은 상품을 조회하며 이미 브랜드를 안다. 가격이 카탈로그를 부르는 방법은 순환 의존이라 제외했다.
- 금액은 값 객체 `Money(long amount)`로 둔다(원 단위, `@Embeddable` record). 1원 이상 검사는 `Money` 생성자가 하고, 어기면 `PRICING_INVALID_MONEY`(400)다. 정가와 세일(04)이 함께 쓰므로 `Money`와 `PricingErrorCode`는 가격 모듈 공통 도메인 패키지 `pricing.domain`에 둔다(에러 코드는 다른 모듈처럼 `domain`에). 다른 모듈에는 내보내지 않는다. `ListPrice`는 `@Embedded Money money`로 갖고, 컬럼은 그대로 `amount`다.
- 다른 모듈이 가격 모듈을 부르는 입구는 `pricing.PricingFacade` 하나다(모듈 루트 패키지, 인터페이스 없이 클래스). 내부 응용 서비스(`XxxService`)와 이름으로 구분한다. 로직이 단순한 동안은 리포지토리를 직접 부르고, 판매가 계산(04)처럼 커지면 내부 클래스로 빼고 넘기기만 한다. 주고받는 값은 원시 타입이나 루트 패키지의 record이고 엔티티는 넘기지 않는다. 지금은 `registerListPrice(productId, amount)` 하나이고, 상품 등록 트랜잭션에 합류한다.

- 상품과 정가는 카탈로그 응용 서비스(`ProductService`)가 합친다. 목록은 이번 페이지 상품 ID만 모아 `PricingFacade.getListPrices`로 한 번에 읽고(ID → 금액 Map), 상세는 `getListPrice`(`Optional`)로 하나를 읽는다. 가격 모듈은 상품이 있는지 모르므로 정가가 없다는 사실만 알려 주고, 그것을 잘못으로 볼지는 카탈로그가 정한다. 등록이 상품과 정가를 같은 트랜잭션에서 저장하므로 정가가 없으면 데이터가 깨진 것이라 `IllegalStateException`(500, 로그)으로 드러낸다. 목록은 위치(순서)로 맞추는 List 대신 Map으로 받는다. 순서가 어긋나면 다른 상품의 가격이 조용히 붙기 때문이다.
- 목록 페이지네이션은 커서 방식이다. 상품 ID 내림차순(최신순), 기본 20개·최대 100개, `size + 1`개를 읽어 다음 페이지가 있는지 본다. 커서는 마지막 상품 ID지만 응답·요청에서는 문자열로 둔다. 세 번째 세션에서 정렬이 생기면 커서 형식이 바뀌어도 API 타입은 그대로 두려는 것이다. 형식 검사는 `@Pattern("[1-9]\\d{0,17}")`(Long 범위 안)으로 하고, 어기면 `INVALID_INPUT`(400)이다.
- 목록은 옵션 없이 JPQL 생성자 프로젝션(`ProductSummary`)으로 상품과 브랜드를 `join Brand b on b.id = p.brandId`로 한 번에 읽는다. Product가 Brand를 ID로만 가리켜 연관관계 join은 쓸 수 없다.
- 상세는 상품(`findById`), 옵션(지연 로딩), 브랜드(`BrandRepository`), 정가를 따로 읽는다(쿼리 4번). 상품 하나라 N+1이 아니고, 옵션 fetch join은 DB가 병목이 될 때 다시 본다. 옵션은 `@OrderBy("id")`로 등록 순이다. 없는 상품은 `CATALOG_PRODUCT_NOT_FOUND`(404), 숫자가 아닌 ID는 `INVALID_INPUT`(400)이다.
- 고객 화면은 라우터 없이 주소의 `#` 뒤로 고른다(`#/` 목록, `#/products/{id}` 상세, `#/login`). 비회원도 첫 화면에서 상품을 보고, "상품 더 보기"로 `nextCursor`를 따라 이어 붙인다.
