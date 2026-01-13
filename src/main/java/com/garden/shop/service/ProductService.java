package com.garden.shop.service;

import com.garden.shop.model.Product;
import com.garden.shop.dto.ProductDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface ProductService {
    Product saveProduct(Product product);
    Optional<Product> findById(Long id);
    Page<ProductDTO> findAllProducts(Pageable pageable);
    Page<ProductDTO> findProductsByCategory(Long categoryId, Pageable pageable);
    Page<ProductDTO> searchProducts(String keyword, Pageable pageable);
    Page<ProductDTO> findProductsByPriceRange(Double minPrice, Double maxPrice, Pageable pageable);
    void deleteProduct(Long id);
}