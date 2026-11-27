package com.scaler.productcatalogservice.repository;

import com.scaler.productcatalogservice.model.Category;
import com.scaler.productcatalogservice.model.Product;
import com.scaler.productcatalogservice.model.enums.State;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ProductRepository extends JpaRepository<Product,UUID> {

    Optional<Product> findByIdAndState(UUID id, State state);

    Page<Product> findByPriceBetweenAndState(BigDecimal minPrice, BigDecimal maxPrice, State state, Pageable pageable);

    //@Query("SELECT p from Product p LEFT JOIN FETCH p.category c")
    @EntityGraph(attributePaths = {"category"})
    List<Product> findAll();

    List<Product> findAllByState(State state);

    //@EntityGraph(attributePaths = "category")
    @Query(value = """
        SELECT p.*
        FROM product p
        WHERE p.state = 'ACTIVE'
        AND (:word IS NULL OR MATCH(p.name, p.description)
             AGAINST(:word IN NATURAL LANGUAGE MODE))
        AND (:maxPrice IS NULL OR p.price <= :maxPrice)
        """,
            countQuery = """
        SELECT COUNT(*)
        FROM product p
        WHERE p.state = 'ACTIVE'
        AND (:word IS NULL OR MATCH(p.name, p.description)
             AGAINST(:word IN NATURAL LANGUAGE MODE))
        AND (:maxPrice IS NULL OR p.price <= :maxPrice)
        """,
            nativeQuery = true)
    Page<Product> search(State state, String word, BigDecimal maxPrice, Pageable pageable);
}
