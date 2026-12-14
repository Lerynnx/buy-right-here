package com.buy_right_here.product_service.catalog.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.buy_right_here.product_service.catalog.dto.BrandDTO;
import com.buy_right_here.product_service.catalog.dto.CategoryDTO;
import com.buy_right_here.product_service.catalog.service.CatalogService;
import com.buy_right_here.product_service.config.ApplicationConstants;

@RestController
@RequestMapping(ApplicationConstants.PRODUCTS_PATH)
public class CatalogController {
    private final CatalogService catalogService;

    public CatalogController(CatalogService catalogService) {
        this.catalogService = catalogService;
    }

    @GetMapping(ApplicationConstants.CATEGORIES_PATH)
    public List<CategoryDTO> getCategories(@RequestParam(required = false) Boolean active) {
        return catalogService.getCategories(active);
    }

    @GetMapping(ApplicationConstants.BRANDS_PATH)
    public List<BrandDTO> getBrands(@RequestParam(required = false) Boolean active) {
        return catalogService.getBrands(active);
    }
}
