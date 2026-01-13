package com.garden.shop.dto;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class OrderDetailDTO {
    private Long productId;
    private Integer quantity;
    private BigDecimal unitPrice;
}