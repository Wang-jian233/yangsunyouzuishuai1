package com.garden.shop.controller;

import com.garden.shop.model.Cart;
import com.garden.shop.dto.CartDTO;
import com.garden.shop.service.CartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/cart")
public class CartController {
    @Autowired
    private CartService cartService;

    // 获取购物车列表
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<CartDTO>> getCartItems(@PathVariable Long userId) {
        List<Cart> cartItems = cartService.getCartItems(userId);
        if (cartItems != null) {
            List<CartDTO> cartDTOs = cartItems.stream().map(CartDTO::fromCart).collect(Collectors.toList());
            return ResponseEntity.ok(cartDTOs);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    // 添加商品到购物车
    @PostMapping("/add")
    public ResponseEntity<CartDTO> addToCart(@RequestBody AddToCartRequest request) {
        Cart cartItem = cartService.addToCart(request.getUserId(), request.getProductId(), request.getQuantity());
        if (cartItem != null) {
            return ResponseEntity.ok(CartDTO.fromCart(cartItem));
        } else {
            return ResponseEntity.badRequest().build();
        }
    }

    // 更新购物车商品数量
    @PutMapping("/update")
    public ResponseEntity<CartDTO> updateQuantity(@RequestBody UpdateCartRequest request) {
        Cart cartItem = cartService.updateQuantity(request.getUserId(), request.getProductId(), request.getQuantity());
        if (cartItem != null) {
            return ResponseEntity.ok(CartDTO.fromCart(cartItem));
        } else {
            return ResponseEntity.badRequest().build();
        }
    }

    // 从购物车删除商品
    @DeleteMapping("/remove")
    public ResponseEntity<Void> removeFromCart(@RequestBody RemoveFromCartRequest request) {
        cartService.removeFromCart(request.getUserId(), request.getProductId());
        return ResponseEntity.ok().build();
    }

    // 清空购物车
    @DeleteMapping("/clear/{userId}")
    public ResponseEntity<Void> clearCart(@PathVariable Long userId) {
        cartService.clearCart(userId);
        return ResponseEntity.ok().build();
    }
    
    // 添加商品到购物车的请求数据类
    static class AddToCartRequest {
        private Long userId;
        private Long productId;
        private Integer quantity;

        public Long getUserId() {
            return userId;
        }

        public void setUserId(Long userId) {
            this.userId = userId;
        }

        public Long getProductId() {
            return productId;
        }

        public void setProductId(Long productId) {
            this.productId = productId;
        }

        public Integer getQuantity() {
            return quantity;
        }

        public void setQuantity(Integer quantity) {
            this.quantity = quantity;
        }
    }
    
    // 更新购物车的请求数据类
    static class UpdateCartRequest {
        private Long userId;
        private Long productId;
        private Integer quantity;

        public Long getUserId() {
            return userId;
        }

        public void setUserId(Long userId) {
            this.userId = userId;
        }

        public Long getProductId() {
            return productId;
        }

        public void setProductId(Long productId) {
            this.productId = productId;
        }

        public Integer getQuantity() {
            return quantity;
        }

        public void setQuantity(Integer quantity) {
            this.quantity = quantity;
        }
    }
    
    // 从购物车删除商品的请求数据类
    static class RemoveFromCartRequest {
        private Long userId;
        private Long productId;

        public Long getUserId() {
            return userId;
        }

        public void setUserId(Long userId) {
            this.userId = userId;
        }

        public Long getProductId() {
            return productId;
        }

        public void setProductId(Long productId) {
            this.productId = productId;
        }
    }
}