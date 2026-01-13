package com.garden.shop.model;

import lombok.Data;
import javax.persistence.*;
import java.math.BigDecimal;

@Data
@Entity
@Table(name = "tb_order_detail")
public class OrderDetail {
    @Id
@GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long detailId;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id")
    private Order order;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id")
    private Product product;
    
    private Integer quantity;
    
    @Column(nullable = false)
    private BigDecimal unitPrice;
}