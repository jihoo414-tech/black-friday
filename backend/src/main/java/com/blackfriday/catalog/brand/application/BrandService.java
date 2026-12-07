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
	 * 이름 중복은 미리 조회하지 않고 brand_name_uk 위반으로 판단한다.
	 * 미리 조회하면 동시에 같은 이름이 들어올 때 둘 다 조회를 통과하고, 늦은 쪽이 키 위반으로 500이 된다.
	 */
	@Transactional
	public BrandResult register(String name) {
		Brand brand = Brand.register(name, clock.instant());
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
