package com.garden.shop.service;

import com.garden.shop.model.Cart;
import com.garden.shop.model.Product;
import com.garden.shop.model.User;
import com.garden.shop.repository.CartRepository;
import com.garden.shop.repository.ProductRepository;
import com.garden.shop.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
public class CartService {
    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private UserRepository userRepository;

    public List<Cart> getCartItems(Long userId) {
        User user = userRepository.findById(userId).orElse(null);
        if (user != null) {
            return cartRepository.findByUser(user);
        }
        return null;
    }

    public Cart addToCart(Long userId, Long productId, Integer quantity) {
        User user = userRepository.findById(userId).orElse(null);
        Product product = productRepository.findById(productId).orElse(null);

        if (user != null && product != null) {
            // 检查商品是否已经在购物车中
            Cart existingCartItem = cartRepository.findByUserAndProduct_ProductId(user, productId);
            if (existingCartItem != null) {
                // 如果已存在，更新数量
                existingCartItem.setQuantity(existingCartItem.getQuantity() + quantity);
                existingCartItem.setPrice(new BigDecimal(product.getPrice().toString())); // 更新价格
                return cartRepository.save(existingCartItem);
            } else {
                // 如果不存在，创建新的购物车项
                Cart cartItem = new Cart();
                cartItem.setUser(user);
                cartItem.setProduct(product);
                cartItem.setQuantity(quantity);
                cartItem.setPrice(new BigDecimal(product.getPrice().toString()));
                return cartRepository.save(cartItem);
            }
        }
        return null;
    }

    public Cart updateQuantity(Long userId, Long productId, Integer quantity) {
        User user = userRepository.findById(userId).orElse(null);
        if (user != null && quantity > 0) {
            Cart cartItem = cartRepository.findByUserAndProduct_ProductId(user, productId);
            if (cartItem != null) {
                // 确保更新的数量不超过库存
                Product product = cartItem.getProduct();
                if (product != null && quantity > product.getStock()) {
                    quantity = product.getStock(); // 限制数量不超过库存
                }
                cartItem.setQuantity(quantity);
                return cartRepository.save(cartItem);
            }
        }
        return null;
    }

    public void removeFromCart(Long userId, Long productId) {
        User user = userRepository.findById(userId).orElse(null);
        if (user != null) {
            cartRepository.deleteByUserAndProduct_ProductId(user, productId);
        }
    }

    public void clearCart(Long userId) {
        User user = userRepository.findById(userId).orElse(null);
        if (user != null) {
            List<Cart> cartItems = cartRepository.findByUser(user);
            cartRepository.deleteAll(cartItems);
        }
    }
}