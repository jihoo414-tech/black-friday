package com.blackfriday.pricing;

import com.blackfriday.pricing.domain.Money;
import com.blackfriday.pricing.listprice.domain.ListPrice;
import com.blackfriday.pricing.listprice.domain.ListPriceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 가격 모듈의 입구. 다른 모듈은 이 클래스로만 가격 모듈을 부른다. */
@Service
@RequiredArgsConstructor
public class PricingFacade {

	private final ListPriceRepository listPriceRepository;

	/**
	 * 상품의 정가를 저장한다. 카탈로그의 상품 등록 트랜잭션에 합류하므로, 여기서 실패하면 상품도 저장되지 않는다.
	 * 상품 ID가 이미 있으면 save가 덮어쓴다. 방금 만든 상품 ID만 들어오므로 그럴 일은 없다.
	 */
	@Transactional
	public void registerListPrice(Long productId, long amount) {
		listPriceRepository.save(ListPrice.register(productId, new Money(amount)));
	}
}
