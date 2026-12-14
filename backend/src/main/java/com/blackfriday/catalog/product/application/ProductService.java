package com.blackfriday.catalog.product.application;

import com.blackfriday.catalog.brand.domain.BrandErrorCode;
import com.blackfriday.catalog.brand.domain.BrandRepository;
import com.blackfriday.catalog.product.application.dto.ProductDetailResult;
import com.blackfriday.catalog.product.application.dto.ProductListQuery;
import com.blackfriday.catalog.product.application.dto.ProductPageResult;
import com.blackfriday.catalog.product.application.dto.ProductResult;
import com.blackfriday.catalog.product.application.dto.RegisterProductCommand;
import com.blackfriday.catalog.product.domain.OptionSpec;
import com.blackfriday.catalog.product.domain.Product;
import com.blackfriday.catalog.product.domain.ProductErrorCode;
import com.blackfriday.catalog.product.domain.ProductRepository;
import com.blackfriday.catalog.product.domain.ProductSummary;
import com.blackfriday.global.web.BusinessException;
import com.blackfriday.pricing.PricingFacade;
import java.time.Clock;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProductService {

	private final ProductRepository productRepository;
	private final BrandRepository brandRepository;
	private final PricingFacade pricingFacade;
	private final Clock clock;

	/**
	 * 상품·옵션을 저장하고, 같은 트랜잭션에서 PricingFacade로 정가를 저장한다.
	 * 정가 저장이 실패하면 상품·옵션도 롤백되므로 정가 없는 상품은 생기지 않는다.
	 */
	@Transactional
	public ProductResult register(RegisterProductCommand command) {
		if (!brandRepository.existsById(command.brandId())) {
			throw new BusinessException(BrandErrorCode.BRAND_NOT_FOUND);
		}
		Product product = productRepository.save(
				Product.register(command.brandId(), command.name(), toSpecs(command.options()), clock.instant()));
		pricingFacade.registerListPrice(product.getId(), command.listPrice());
		return ProductResult.of(product, command.listPrice());
	}

	/**
	 * 최신 상품부터 한 페이지를 읽는다. size보다 하나 더 읽어서, 남는 하나가 있으면 다음 페이지가 있다고 본다.
	 * 정가는 이 페이지 상품 ID만 모아 PricingFacade로 한 번에 읽어 붙인다.
	 */
	@Transactional(readOnly = true)
	public ProductPageResult getProducts(ProductListQuery query) {
		List<ProductSummary> rows = productRepository.findPage(query.cursor(), Limit.of(query.size() + 1));
		boolean hasNext = rows.size() > query.size();
		List<ProductSummary> page = hasNext ? rows.subList(0, query.size()) : rows;
		Long nextCursor = hasNext ? page.getLast().id() : null;
		Map<Long, Long> listPrices = pricingFacade.getListPrices(page.stream().map(ProductSummary::id).toList());
		List<ProductPageResult.Item> items = page.stream()
				.map(row -> ProductPageResult.Item.of(row, listPriceOf(listPrices, row.id())))
				.toList();
		return new ProductPageResult(items, nextCursor);
	}

	/**
	 * 상품 하나와 옵션(등록 순)을 읽는다. 상품·옵션은 Product로, 브랜드 이름은 BrandRepository로,
	 * 정가는 PricingFacade로 따로 읽어 합친다. 옵션은 지연 로딩이라 DTO로 바꿀 때 한 번 더 조회한다.
	 */
	@Transactional(readOnly = true)
	public ProductDetailResult getProduct(Long id) {
		Product product = productRepository.findById(id)
				.orElseThrow(() -> new BusinessException(ProductErrorCode.PRODUCT_NOT_FOUND));
		String brandName = brandRepository.findById(product.getBrandId())
				.orElseThrow(() -> new IllegalStateException("브랜드가 없는 상품입니다. productId=" + id))
				.getName();
		long listPrice = pricingFacade.getListPrice(id)
				.orElseThrow(() -> new IllegalStateException("정가가 없는 상품입니다. productId=" + id));
		return ProductDetailResult.of(product, brandName, listPrice);
	}

	/** 상품 등록이 정가를 같은 트랜잭션에서 저장하므로, 정가가 없으면 데이터가 깨진 것이다. 숨기지 않고 500으로 드러낸다. */
	private static long listPriceOf(Map<Long, Long> listPrices, Long productId) {
		Long amount = listPrices.get(productId);
		if (amount == null) {
			throw new IllegalStateException("정가가 없는 상품입니다. productId=" + productId);
		}
		return amount;
	}

	/** null은 그대로 넘겨 Product가 OPTION_REQUIRED로 거절하게 한다. */
	private static List<OptionSpec> toSpecs(List<RegisterProductCommand.Option> options) {
		return options == null ? null : options.stream()
				.map(option -> new OptionSpec(option.color(), option.size()))
				.toList();
	}
}
