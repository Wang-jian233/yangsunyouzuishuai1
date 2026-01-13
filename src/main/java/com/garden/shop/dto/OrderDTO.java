package com.garden.shop.dto;

import com.garden.shop.model.OrderDetail;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class OrderDTO {
    private Long orderId;
    private Long userId;
    private BigDecimal orderAmount;
    private String status;
    private String shippingAddress;
    private String receiverName;
    private String receiverPhone;
    private LocalDateTime createTime;
    private LocalDateTime paymentTime;
    private LocalDateTime shipTime;
    private LocalDateTime completeTime;
    private List<OrderDetailDTO> orderDetails;
}