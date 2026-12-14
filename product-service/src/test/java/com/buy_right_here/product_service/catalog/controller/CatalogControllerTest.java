package com.buy_right_here.product_service.catalog.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import com.buy_right_here.product_service.catalog.dto.BrandDTO;
import com.buy_right_here.product_service.catalog.dto.CategoryDTO;
import com.buy_right_here.product_service.catalog.service.CatalogService;

class CatalogControllerTest {

    @Test
    void returnsCategoriesAndForwardsOptionalActiveFilter() throws Exception {
        CatalogService catalogService = mock(CatalogService.class);
        when(catalogService.getCategories(false))
                .thenReturn(List.of(new CategoryDTO(
                        4L, "Books & Arts", "Books, stationery and art supplies.", false)));
        var mvc = MockMvcBuilders.standaloneSetup(new CatalogController(catalogService)).build();

        var response = mvc.perform(
                org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                        .get("/products/categories?active=false"))
                .andReturn()
                .getResponse();

        assertEquals(200, response.getStatus());
        assertEquals("[{\"id\":4,\"name\":\"Books & Arts\","
                + "\"description\":\"Books, stationery and art supplies.\",\"active\":false}]",
                response.getContentAsString());
        verify(catalogService).getCategories(false);
    }

    @Test
    void returnsBrandsWithoutRestrictingActiveStatusWhenFilterIsAbsent() throws Exception {
        CatalogService catalogService = mock(CatalogService.class);
        when(catalogService.getBrands(null))
                .thenReturn(List.of(new BrandDTO(7L, "Example", "Example brand.", true)));
        var mvc = MockMvcBuilders.standaloneSetup(new CatalogController(catalogService)).build();

        var response = mvc.perform(
                org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                        .get("/products/brands"))
                .andReturn()
                .getResponse();

        assertEquals(200, response.getStatus());
        assertEquals("[{\"id\":7,\"name\":\"Example\",\"description\":\"Example brand.\",\"active\":true}]",
                response.getContentAsString());
        verify(catalogService).getBrands(null);
    }
}
