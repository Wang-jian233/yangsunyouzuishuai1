package com.garden.shop.service.impl;

import com.garden.shop.model.Product;
import com.garden.shop.dto.ProductDTO;
import com.garden.shop.repository.ProductRepository;
import com.garden.shop.service.ProductService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class ProductServiceImpl implements ProductService {
    
    @Autowired
    private ProductRepository productRepository;
    
    @Override
    public Product saveProduct(Product product) {
        return productRepository.save(product);
    }
    
    @Override
    public Optional<Product> findById(Long id) {
        return productRepository.findById(id);
    }
    
    @Override
    public Page<ProductDTO> findAllProducts(Pageable pageable) {
        Page<Product> products = productRepository.findAll(pageable);
        return convertToDTOPage(products, pageable);
    }
    
    @Override
    public Page<ProductDTO> findProductsByCategory(Long categoryId, Pageable pageable) {
        Page<Product> products = productRepository.findByCategoryCategoryId(categoryId, pageable);
        return convertToDTOPage(products, pageable);
    }
    
    @Override
    public Page<ProductDTO> searchProducts(String keyword, Pageable pageable) {
        Page<Product> products = productRepository.findByNameContainingIgnoreCase(keyword, pageable);
        return convertToDTOPage(products, pageable);
    }
    
    @Override
    public Page<ProductDTO> findProductsByPriceRange(Double minPrice, Double maxPrice, Pageable pageable) {
        Page<Product> products = productRepository.findByPriceBetween(
            BigDecimal.valueOf(minPrice), 
            BigDecimal.valueOf(maxPrice), 
            pageable
        );
        return convertToDTOPage(products, pageable);
    }
    
    @Override
    public void deleteProduct(Long id) {
        productRepository.deleteById(id);
    }
    
    private Page<ProductDTO> convertToDTOPage(Page<Product> products, Pageable pageable) {
        List<ProductDTO> productDTOs = products.getContent().stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
        
        return new PageImpl<>(productDTOs, pageable, products.getTotalElements());
    }
    
    private ProductDTO convertToDTO(Product product) {
        ProductDTO productDTO = new ProductDTO();
        BeanUtils.copyProperties(product, productDTO);
        
        if (product.getCategory() != null) {
            productDTO.setCategoryId(product.getCategory().getCategoryId());
            productDTO.setCategoryName(product.getCategory().getCategoryName());
        }
        
        return productDTO;
    }
}