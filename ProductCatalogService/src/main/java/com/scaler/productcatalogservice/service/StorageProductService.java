package com.scaler.productcatalogservice.service;

import com.scaler.productcatalogservice.dto.ProductDto;
import com.scaler.productcatalogservice.mapper.ProductMapper;
import com.scaler.productcatalogservice.model.Category;
import com.scaler.productcatalogservice.model.Product;
import com.scaler.productcatalogservice.model.enums.State;
import com.scaler.productcatalogservice.repository.CategoryRepository;
import com.scaler.productcatalogservice.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.context.annotation.Primary;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Primary
@Slf4j
@RequiredArgsConstructor
public class StorageProductService implements IProductService{

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final ProductMapper productMapper;

//    public StorageProductService(ProductRepository productRepository, CategoryRepository categoryRepository, ProductMapper productMapper) {
//        this.productRepository = productRepository;
//        this.categoryRepository = categoryRepository;
//        this.productMapper = productMapper;
//    }

    @Override
    public Product getProductById(UUID id) {

        log.info("Reading from DB " + id);
        return productRepository.findByIdAndState(id,State.ACTIVE).orElse(null);
    }

    public List<Product> getAllProducts()
    {
        return productRepository.findAll();
    }

    @Override
    public Product createProduct(ProductDto productDto) {
        //Dto --> entity
        //Category check and save to repo

        Product product = productMapper.toEntity(productDto);
        product.setCategory(findOrCreateCategory(product.getCategory()));
        product.setCreatedAt(new Date());
        product.setLastUpdatedAt(new Date());
        product.setState(State.ACTIVE);

        return productRepository.save(product);

    }

    @CacheEvict(cacheNames = "product", key = "#id")
    @Override
    public boolean deleteProductById(UUID id) {

        Product product = productRepository.findById(id).orElse(null);
        if(product == null)
        {
            return false;
        }
        product.setState(State.INACTIVE);
        product.setLastUpdatedAt(new Date());
        productRepository.save(product);
        return true;

    }

    @CacheEvict(cacheNames = "product", key = "#id")
    @Override
    public Product updateProduct(ProductDto productDto, UUID id) {

        Product product = productRepository.findByIdAndState(id,State.ACTIVE).orElse(null);
        if(product == null)
        {
            return null;
        }

        product.setName(productDto.getName());
        product.setDescription(productDto.getDescription());
        product.setPrice(productDto.getPrice());
        product.setImageUrl(productDto.getImageUrl());
        product.setLastUpdatedAt(new Date());

        if(productDto.getCategory() == null)
        {
            product.setCategory(null);
        }
        else {
            Optional<Category> optionalCategory = categoryRepository.findById(productDto.getCategory().getId());
            if(optionalCategory.isEmpty())
            {
                throw new IllegalArgumentException("Invalid Category Id");
            }
            else {
                product.setCategory(optionalCategory.get());
            }
        }

        return productRepository.save(product);

    }

    @CacheEvict(cacheNames = "product", key = "#id")
    @Override
    public Product updateProductField(ProductDto productDto, UUID id) {
        Product product = productRepository.findByIdAndState(id,State.ACTIVE).orElse(null);
        if(product == null)
        {
            return null;
        }

        if(productDto.getName() != null)
        {
           product.setName(productDto.getName());
        }
        if(productDto.getDescription() != null)
        {
           product.setDescription(productDto.getDescription());
        }
        if(productDto.getPrice() != null)
        {
           product.setPrice(productDto.getPrice());
        }
        if(productDto.getImageUrl() != null)
        {
           product.setImageUrl(productDto.getImageUrl());
        }
        if(productDto.getCategory() != null)
        {
            Optional<Category> optionalCategory = categoryRepository.findById(productDto.getCategory().getId());
            if(optionalCategory.isEmpty())
            {
                throw new IllegalArgumentException("Invalid Category Id");
            }
            else {
                product.setCategory(optionalCategory.get());
            }
        }

        product.setLastUpdatedAt(new Date());
        return productRepository.save(product);

    }

    @Override
    public Page<Product> getProductsInPriceRange(BigDecimal minPrice, BigDecimal maxPrice, Pageable pageable) {

        return productRepository.findByPriceBetweenAndState(minPrice,maxPrice,State.ACTIVE,pageable);
    }

    private Category findOrCreateCategory(Category category) {
        if(category == null)
        {
            return null;
        }

        Optional<Category> existing = categoryRepository.findByName(category.getName());
        if(existing.isPresent())
        {
            return existing.get();
        }

        category.setCreatedAt(new Date());
        category.setLastUpdatedAt(new Date());
        category.setState(State.ACTIVE);

        return category;
    }

}
