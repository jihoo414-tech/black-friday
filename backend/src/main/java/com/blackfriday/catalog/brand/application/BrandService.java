package com.blackfriday.catalog.brand.application;

import com.blackfriday.catalog.brand.application.dto.BrandResult;
import com.blackfriday.catalog.brand.domain.Brand;
import com.blackfriday.catalog.brand.domain.BrandRepository;
import com.blackfriday.catalog.brand.domain.BrandErrorCode;
import com.blackfriday.global.web.BusinessException;
import java.time.Clock;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class BrandService {

	private final BrandRepository brandRepository;
	private final Clock clock;

	/**
	 * 이름 중복은 미리 조회해서 막는다.
	 * 동시에 같은 이름이 들어오면 둘 다 조회를 통과할 수 있다. 그때 늦은 쪽은 brand_name_uk 위반이 나는데,
	 * 이를 500이 아닌 409로 바꾸려고 키 위반도 잡는다.
	 */
	@Transactional
	public BrandResult register(String name) {
		Brand brand = Brand.register(name, clock.instant());
		if (brandRepository.existsByName(brand.getName())) {
			throw new BusinessException(BrandErrorCode.DUPLICATE_BRAND_NAME);
		}
		try {
			return BrandResult.from(brandRepository.saveAndFlush(brand));
		} catch (DataIntegrityViolationException e) {
			throw new BusinessException(BrandErrorCode.DUPLICATE_BRAND_NAME);
		}
	}

	@Transactional(readOnly = true)
	public List<BrandResult> getBrands() {
		return brandRepository.findAll(Sort.by("name")).stream()
				.map(BrandResult::from)
				.toList();
	}
}
