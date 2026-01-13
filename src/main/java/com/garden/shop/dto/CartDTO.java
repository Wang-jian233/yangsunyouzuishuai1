package com.garden.shop.dto;

import com.garden.shop.model.Cart;
import com.garden.shop.model.Product;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class CartDTO {
    private Long id;
    private Long userId;
    private Long productId;
    private String productName;
    private String productImage;
    private Integer quantity;
    private BigDecimal price;

    public static CartDTO fromCart(Cart cart) {
        CartDTO dto = new CartDTO();
        dto.setId(cart.getId());
        dto.setUserId(cart.getUser().getUserId());
        dto.setProductId(cart.getProduct().getProductId());
        dto.setProductName(cart.getProduct().getName());
        dto.setProductImage(cart.getProduct().getImageUrl());
        dto.setQuantity(cart.getQuantity());
        dto.setPrice(cart.getPrice());
        return dto;
    }
}