package com.blackfriday.pricing;

import com.blackfriday.pricing.domain.Money;
import com.blackfriday.pricing.listprice.domain.ListPrice;
import com.blackfriday.pricing.listprice.domain.ListPriceRepository;
import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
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
	 * shortcut: ID를 직접 넣어 save가 merge로 동작해 저장 전 SELECT가 한 번 나가고, 같은 ID면 에러 없이 덮어쓴다.
	 * 부르는 곳이 늘어 새 상품 ID가 아닌 값이 들어올 수 있거나 대량 등록에서 SELECT가 문제가 되면 ListPrice에 Persistable을 구현한다.
	 */
	@Transactional
	public void registerListPrice(Long productId, long amount) {
		listPriceRepository.save(ListPrice.register(productId, new Money(amount)));
	}

	/**
	 * 상품 하나의 정가를 원 단위 금액으로 돌려준다. 가격 모듈은 상품이 있는지 모르므로,
	 * 정가가 없을 때 그것이 잘못인지는 부르는 쪽이 판단한다.
	 */
	@Transactional(readOnly = true)
	public Optional<Long> getListPrice(Long productId) {
		return listPriceRepository.findById(productId).map(listPrice -> listPrice.getMoney().amount());
	}

	/**
	 * 상품들의 정가를 쿼리 한 번으로 읽어 상품 ID → 원 단위 금액으로 돌려준다.
	 * Money는 가격 모듈 밖으로 내보내지 않으므로 여기서 long으로 푼다. 정가가 없는 ID는 결과에 없다.
	 */
	@Transactional(readOnly = true)
	public Map<Long, Long> getListPrices(Collection<Long> productIds) {
		return listPriceRepository.findAllById(productIds).stream()
				.collect(Collectors.toMap(ListPrice::getProductId, listPrice -> listPrice.getMoney().amount()));
	}
}
