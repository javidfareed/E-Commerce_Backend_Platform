package com.scaler.productcatalogservice.controller;

import com.scaler.productcatalogservice.dto.ProductDto;
import com.scaler.productcatalogservice.dto.SearchRequestDto;
import com.scaler.productcatalogservice.mapper.ProductMapper;
import com.scaler.productcatalogservice.service.SearchService;
import lombok.RequiredArgsConstructor;

import org.springframework.data.web.PagedModel;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("products/v1/search")
public class SearchController {

    private final SearchService searchService;
    private final ProductMapper productMapper;

    @PostMapping
    PagedModel<ProductDto> postSearch (@RequestBody SearchRequestDto searchRequestDto)
    {
        return new PagedModel<>(searchService.search(searchRequestDto)
                .map(productMapper::toDto));
    }

    @GetMapping
    public PagedModel<ProductDto> getSearch(SearchRequestDto searchRequestDto) {
        return new PagedModel<>(searchService.search(searchRequestDto)
                .map(productMapper::toDto));
    }
}
