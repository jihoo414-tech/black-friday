package com.blackfriday.catalog.product.application;

import com.blackfriday.catalog.product.application.dto.ProductResult;
import com.blackfriday.catalog.product.application.dto.RegisterProductCommand;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProductService {

	/** 상품·옵션을 저장하고, 같은 트랜잭션에서 PricingFacade로 정가를 저장한다. */
	@Transactional
	public ProductResult register(RegisterProductCommand command) {
		throw new UnsupportedOperationException("상품 등록은 아직 구현하지 않았다");
	}
}
