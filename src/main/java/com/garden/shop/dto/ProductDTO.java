package com.garden.shop.dto;

import com.garden.shop.model.Product;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class ProductDTO {
    private Long productId;
    private String name;
    private Long categoryId;
    private String categoryName;
    private BigDecimal price;
    private Integer stock;
    private String specifications;
    private String careGuide;
    private String imageUrl;
    private LocalDateTime createTime;
    
    public static ProductDTO fromProduct(Product product) {
        ProductDTO dto = new ProductDTO();
        dto.setProductId(product.getProductId());
        dto.setName(product.getName());
        dto.setPrice(product.getPrice());
        dto.setStock(product.getStock());
        dto.setSpecifications(product.getSpecifications());
        dto.setCareGuide(product.getCareGuide());
        dto.setImageUrl(product.getImageUrl());
        dto.setCreateTime(product.getCreateTime());
        
        // 设置分类信息
        if (product.getCategory() != null) {
            dto.setCategoryId(product.getCategory().getCategoryId());
            dto.setCategoryName(product.getCategory().getCategoryName());
        }
        
        return dto;
    }
}