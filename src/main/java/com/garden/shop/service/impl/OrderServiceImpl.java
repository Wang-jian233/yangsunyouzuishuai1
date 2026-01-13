package com.garden.shop.service.impl;

import com.garden.shop.dto.OrderDTO;
import com.garden.shop.dto.OrderDetailDTO;
import com.garden.shop.model.Cart;
import com.garden.shop.model.Order;
import com.garden.shop.model.OrderDetail;
import com.garden.shop.model.Product;
import com.garden.shop.model.User;
import com.garden.shop.repository.CartRepository;
import com.garden.shop.repository.OrderRepository;
import com.garden.shop.repository.ProductRepository;
import com.garden.shop.repository.UserRepository;
import com.garden.shop.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.transaction.Transactional;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class OrderServiceImpl implements OrderService {

    @Autowired
    private OrderRepository orderRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private ProductRepository productRepository;
    
    @Autowired
    private CartRepository cartRepository;

    @Override
    @Transactional
    public Order createOrder(OrderDTO orderDTO) {
        // 验证用户
        Optional<User> userOpt = userRepository.findById(orderDTO.getUserId());
        if (!userOpt.isPresent()) {
            throw new RuntimeException("用户不存在");
        }
        
        User user = userOpt.get();
        
        // 创建订单
        Order order = new Order();
        order.setUser(user);
        order.setStatus("PENDING"); // 初始状态为待付款
        order.setShippingAddress(orderDTO.getShippingAddress());
        order.setReceiverName(orderDTO.getReceiverName());
        order.setReceiverPhone(orderDTO.getReceiverPhone());
        
        // 计算订单总金额并创建订单详情
        BigDecimal totalAmount = BigDecimal.ZERO;
        List<OrderDetail> orderDetails = new ArrayList<>();
        
        // 使用前端传递的订单详情
        if (orderDTO.getOrderDetails() != null && !orderDTO.getOrderDetails().isEmpty()) {
            // 使用前端传递的订单详情
            for (OrderDetailDTO detailDTO : orderDTO.getOrderDetails()) {
                // 获取商品信息
                Optional<Product> productOpt = productRepository.findById(detailDTO.getProductId());
                if (!productOpt.isPresent()) {
                    throw new RuntimeException("商品不存在: " + detailDTO.getProductId());
                }
                
                Product product = productOpt.get();
                
                // 检查库存是否充足
                if (product.getStock() < detailDTO.getQuantity()) {
                    throw new RuntimeException("商品 " + product.getName() + " 库存不足");
                }
                
                // 创建订单详情
                OrderDetail orderDetail = new OrderDetail();
                orderDetail.setProduct(product);
                orderDetail.setQuantity(detailDTO.getQuantity());
                orderDetail.setUnitPrice(detailDTO.getUnitPrice());
                
                orderDetails.add(orderDetail);
                
                // 累计订单金额
                totalAmount = totalAmount.add(detailDTO.getUnitPrice().multiply(BigDecimal.valueOf(detailDTO.getQuantity())));
            }
        } else {
            // 如果前端没有传递订单详情，则从购物车获取
            List<Cart> cartItems = cartRepository.findByUserId(orderDTO.getUserId());
            
            if (cartItems.isEmpty()) {
                throw new RuntimeException("购物车为空");
            }
            
            for (Cart cartItem : cartItems) {
                // 检查库存
                Product product = cartItem.getProduct(); // 直接访问product对象
                
                if (product == null) {
                    continue; // 跳过没有商品信息的购物车项
                }
                
                // 检查库存是否充足
                if (product.getStock() < cartItem.getQuantity()) {
                    throw new RuntimeException("商品 " + product.getName() + " 库存不足");
                }
                
                // 创建订单详情
                OrderDetail orderDetail = new OrderDetail();
                orderDetail.setProduct(product);
                orderDetail.setQuantity(cartItem.getQuantity());
                orderDetail.setUnitPrice(cartItem.getPrice()); // 使用购物车中的价格
                
                orderDetails.add(orderDetail);
                
                // 累计订单金额
                totalAmount = totalAmount.add(cartItem.getPrice().multiply(BigDecimal.valueOf(cartItem.getQuantity())));
            }
            
            // 清空购物车（仅在使用购物车数据时）
            cartRepository.deleteByUserId(orderDTO.getUserId());
        }
        
        // 设置订单金额
        order.setOrderAmount(totalAmount);
        
        // 保存订单
        Order savedOrder = orderRepository.save(order);
        
        // 设置订单详情的订单引用并保存
        for (OrderDetail detail : orderDetails) {
            detail.setOrder(savedOrder);
        }
        
        // 保存订单详情
        savedOrder.setOrderDetails(orderDetails);
        Order finalOrder = orderRepository.save(savedOrder);
        
        // 更新库存
        for (OrderDetail detail : orderDetails) {
            Product product = detail.getProduct();
            product.setStock(product.getStock() - detail.getQuantity());
            productRepository.save(product);
        }
        
        return finalOrder;
    }

    @Override
    public Optional<Order> findById(Long id) {
        return orderRepository.findById(id);
    }
}