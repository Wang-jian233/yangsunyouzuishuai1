package com.garden.shop.service;

import com.garden.shop.model.User;
import com.garden.shop.dto.UserDTO;
import java.util.Optional;

public interface UserService {
    User registerUser(User user);
    Optional<User> findByUsername(String username);
    Optional<User> findByUserId(Long userId);
    UserDTO getUserProfile(Long userId);
    User updateUserProfile(Long userId, User userDetails);
    boolean existsByUsername(String username);
    boolean existsByPhoneNumber(String phoneNumber);
    boolean existsByEmail(String email);
}