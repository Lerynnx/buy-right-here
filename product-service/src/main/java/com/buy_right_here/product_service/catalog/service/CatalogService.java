package com.buy_right_here.product_service.catalog.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.buy_right_here.product_service.catalog.dto.BrandDTO;
import com.buy_right_here.product_service.catalog.dto.CategoryDTO;
import com.buy_right_here.product_service.catalog.mapper.CatalogMapper;
import com.buy_right_here.product_service.catalog.repository.BrandRepository;
import com.buy_right_here.product_service.catalog.repository.CategoryRepository;

@Service
public class CatalogService {
    private final CategoryRepository categoryRepository;
    private final BrandRepository brandRepository;
    private final CatalogMapper catalogMapper;

    public CatalogService(
            CategoryRepository categoryRepository,
            BrandRepository brandRepository,
            CatalogMapper catalogMapper) {
        this.categoryRepository = categoryRepository;
        this.brandRepository = brandRepository;
        this.catalogMapper = catalogMapper;
    }

    public List<CategoryDTO> getCategories(Boolean active) {
        return catalogMapper.toCategoryDtoList(active == null
                ? categoryRepository.findAllByOrderByNameAsc()
                : categoryRepository.findAllByActiveOrderByNameAsc(active));
    }

    public List<BrandDTO> getBrands(Boolean active) {
        return catalogMapper.toBrandDtoList(active == null
                ? brandRepository.findAllByOrderByNameAsc()
                : brandRepository.findAllByActiveOrderByNameAsc(active));
    }
}
