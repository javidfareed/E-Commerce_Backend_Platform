package com.scaler.productcatalogservice.service;

import com.scaler.productcatalogservice.dto.ProductDto;
import com.scaler.productcatalogservice.mapper.ProductMapper;
import com.scaler.productcatalogservice.model.Product;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.UUID;

// If a method calls another cached method within the same class, that internal call can bypass the proxy.
// By keeping ProductReader separate and calling it from the controller, we avoid that problem.
// Proxy(Security guard) responsible for checking the request in Redis before moving to mysql
@Service
public class ProductReader {

    private final IProductService productService;
    private final ProductMapper productMapper;

    public ProductReader(IProductService productService,
                         ProductMapper productMapper) {
        this.productService = productService;
        this.productMapper = productMapper;
    }


    @Cacheable(cacheNames = "product", key = "#id")
    public ProductDto read(UUID id) {
        Product product = productService.getProductById(id);

        if (product == null) {
            return null;
        }

        return productMapper.toDto(product);
    }

}