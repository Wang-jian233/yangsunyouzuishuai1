package com.garden.shop.service;

import com.garden.shop.dto.OrderDTO;
import com.garden.shop.model.Order;
import java.util.Optional;

public interface OrderService {
    Order createOrder(OrderDTO orderDTO);
    Optional<Order> findById(Long id);
}