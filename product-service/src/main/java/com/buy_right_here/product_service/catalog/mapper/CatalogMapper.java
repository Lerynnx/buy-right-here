package com.buy_right_here.product_service.catalog.mapper;

import java.util.List;

import org.mapstruct.Mapper;

import com.buy_right_here.product_service.catalog.dto.BrandDTO;
import com.buy_right_here.product_service.catalog.dto.CategoryDTO;
import com.buy_right_here.product_service.catalog.entity.Brand;
import com.buy_right_here.product_service.catalog.entity.Category;

@Mapper(componentModel = "spring")
public interface CatalogMapper {
    CategoryDTO toDto(Category category);

    BrandDTO toDto(Brand brand);

    List<CategoryDTO> toCategoryDtoList(List<Category> categories);

    List<BrandDTO> toBrandDtoList(List<Brand> brands);
}
