package com.scaler.productcatalogservice.controller;


import com.scaler.productcatalogservice.dto.ProductDto;
import com.scaler.productcatalogservice.dto.ProductPitchDto;
import com.scaler.productcatalogservice.mapper.ProductMapper;
import com.scaler.productcatalogservice.model.Product;
import com.scaler.productcatalogservice.service.IProductService;
import com.scaler.productcatalogservice.service.PitchService;
import com.scaler.productcatalogservice.service.ProductReader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/products")
public class ProductController {


    private final IProductService productService;
    private final PitchService pitchService;
    //private final IProductService supplierService;
    private final ProductMapper productMapper;
    private final ProductReader productReader;

    public ProductController(IProductService productService, PitchService pitchService,
                             //@Qualifier("dummyProductService") IProductService supplierService,
                             ProductMapper productMapper, ProductReader productReader) {
        this.productService = productService;
        this.pitchService = pitchService;
        //this.supplierService = supplierService;
        this.productMapper = productMapper;
        this.productReader = productReader;
    }

    private static final Logger logger =
            LoggerFactory.getLogger(ProductController.class);

    //Health check
    @GetMapping("/healthcheck")
    ResponseEntity<String> healthCheck()
    {
        return ResponseEntity.ok("OK");
    }

    //API to get all products
    @GetMapping
    ResponseEntity<List<ProductDto>> getAllProducts()
    {
        logger.info("Fetching all products");
        List<Product> products = productService.getAllProducts();
        List<ProductDto> productDtos = new ArrayList<>();
        for(Product product : products)
        {
            productDtos.add(productMapper.toDto(product));
        }

        return new ResponseEntity<>(productDtos,HttpStatus.OK);
    }

    @GetMapping("/{id}")
    ResponseEntity<ProductDto> getProductById(@PathVariable("id") UUID id)
    {
        ProductDto dto = productReader.read(id);

        if (dto == null) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }

        return new ResponseEntity<>(dto, HttpStatus.OK);
    }

    @GetMapping("/{id}/pitch")
    ResponseEntity<ProductPitchDto> generatePitch(@PathVariable("id") UUID id)
    {
       Product product = productService.getProductById(id);
       if(product == null)
       {
           return new ResponseEntity<>(HttpStatus.NOT_FOUND);
       }

       ProductPitchDto productPitchDto = new ProductPitchDto();
       productPitchDto.setId(product.getId());
       productPitchDto.setPitch(pitchService.generatePitch(product));

       return new ResponseEntity<>(productPitchDto,HttpStatus.OK);
    }

    @PostMapping
    ResponseEntity<ProductDto> createProduct(@RequestBody ProductDto productDto)
    {
       Product product = productService.createProduct(productDto);
       return new ResponseEntity<>(productMapper.toDto(product),HttpStatus.CREATED);

    }

    @DeleteMapping("/{id}")
    ResponseEntity<Void> deleteProductById(@PathVariable UUID id)
    {
        boolean isDeleted = productService.deleteProductById(id);

        if(isDeleted)
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);

        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

    @PutMapping("/{id}")
    ResponseEntity<ProductDto> updateProduct(@RequestBody ProductDto productDto, @PathVariable UUID id)
    {
        try {
            Product product = productService.updateProduct(productDto, id);
            if (product == null)
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            return new ResponseEntity<>(productMapper.toDto(product), HttpStatus.OK);
        }
        catch (IllegalArgumentException e)
        {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }

    }

    @PatchMapping("/{id}")
    ResponseEntity<ProductDto> updateProductField(@RequestBody ProductDto productDto,@PathVariable UUID id)
    {
        try {
            Product product = productService.updateProductField(productDto, id);
            if (product == null)
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            return new ResponseEntity<>(productMapper.toDto(product), HttpStatus.OK);
        }
        catch (IllegalArgumentException e)
        {
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }

    }

    @GetMapping("/search")
    PagedModel<ProductDto> getProductsInPriceRange(@RequestParam(required = false) BigDecimal minPrice,
                                                   @RequestParam(required = false) BigDecimal maxPrice, Pageable pageable)
    {
            Page<ProductDto> products = productService.getProductsInPriceRange(minPrice,maxPrice,pageable)
                    .map(x -> productMapper.toDto(x));

            return new PagedModel<>(products);
    }

}
