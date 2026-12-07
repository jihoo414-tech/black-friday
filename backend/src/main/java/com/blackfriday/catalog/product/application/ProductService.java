package com.blackfriday.catalog.product.application;

import com.blackfriday.catalog.brand.domain.BrandErrorCode;
import com.blackfriday.catalog.brand.domain.BrandRepository;
import com.blackfriday.catalog.product.application.dto.ProductResult;
import com.blackfriday.catalog.product.application.dto.RegisterProductCommand;
import com.blackfriday.catalog.product.domain.OptionSpec;
import com.blackfriday.catalog.product.domain.Product;
import com.blackfriday.catalog.product.domain.ProductRepository;
import com.blackfriday.global.web.BusinessException;
import com.blackfriday.pricing.PricingFacade;
import java.time.Clock;
import java.util.List;
import lombok.RequiredArgsConstructor;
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

	/** null은 그대로 넘겨 Product가 OPTION_REQUIRED로 거절하게 한다. */
	private static List<OptionSpec> toSpecs(List<RegisterProductCommand.Option> options) {
		return options == null ? null : options.stream()
				.map(option -> new OptionSpec(option.color(), option.size()))
				.toList();
	}
}
