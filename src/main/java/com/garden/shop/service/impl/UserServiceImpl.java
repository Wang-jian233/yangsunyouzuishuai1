package com.garden.shop.service.impl;

import com.garden.shop.model.User;
import com.garden.shop.dto.UserDTO;
import com.garden.shop.repository.UserRepository;
import com.garden.shop.service.UserService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UserServiceImpl implements UserService {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Override
    public User registerUser(User user) {
        // Encode password before saving
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return userRepository.save(user);
    }
    
    @Override
    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }
    
    @Override
    public Optional<User> findByUserId(Long userId) {
        return userRepository.findById(userId);
    }
    
    @Override
    public UserDTO getUserProfile(Long userId) {
        Optional<User> userOptional = userRepository.findById(userId);
        if (userOptional.isPresent()) {
            User user = userOptional.get();
            UserDTO userDTO = new UserDTO();
            BeanUtils.copyProperties(user, userDTO);
            return userDTO;
        }
        return null;
    }
    
    @Override
    public User updateUserProfile(Long userId, User userDetails) {
        Optional<User> userOptional = userRepository.findById(userId);
        if (userOptional.isPresent()) {
            User user = userOptional.get();
            
            // 检查手机号是否被其他用户使用
            if (userDetails.getPhoneNumber() != null && !userDetails.getPhoneNumber().equals(user.getPhoneNumber())) {
                if (userRepository.findByPhoneNumber(userDetails.getPhoneNumber()).isPresent()) {
                    throw new RuntimeException("手机号已被其他用户使用");
                }
            }
            
            // 检查邮箱是否被其他用户使用
            if (userDetails.getEmail() != null && !userDetails.getEmail().equals(user.getEmail())) {
                if (userRepository.findByEmail(userDetails.getEmail()).isPresent()) {
                    throw new RuntimeException("邮箱已被其他用户使用");
                }
            }
            
            // 检查用户名是否被其他用户使用
            if (userDetails.getUsername() != null && !userDetails.getUsername().equals(user.getUsername())) {
                if (userRepository.findByUsername(userDetails.getUsername()).isPresent()) {
                    throw new RuntimeException("用户名已被其他用户使用");
                }
            }
            
            // 只更新允许的非空字段（不包括密码）
            if (userDetails.getPhoneNumber() != null && !userDetails.getPhoneNumber().trim().isEmpty()) {
                user.setPhoneNumber(userDetails.getPhoneNumber());
            }
            if (userDetails.getEmail() != null && !userDetails.getEmail().trim().isEmpty()) {
                user.setEmail(userDetails.getEmail());
            }
            if (userDetails.getUsername() != null && !userDetails.getUsername().trim().isEmpty()) {
                user.setUsername(userDetails.getUsername());
            }
            if (userDetails.getAvatar() != null && !userDetails.getAvatar().trim().isEmpty()) {
                user.setAvatar(userDetails.getAvatar());
            }
            if (userDetails.getMemberLevel() != null && !userDetails.getMemberLevel().trim().isEmpty()) {
                user.setMemberLevel(userDetails.getMemberLevel());
            }
            if (userDetails.getExperienceTags() != null) {
                user.setExperienceTags(userDetails.getExperienceTags());
            }
            if (userDetails.getExperience() != null && !userDetails.getExperience().trim().isEmpty()) {
                user.setExperience(userDetails.getExperience());
            }
            // 注意：不更新password字段
            
            return userRepository.save(user);
        }
        // 用户不存在，返回null
        return null;
    }
    
    @Override
    public boolean existsByUsername(String username) {
        return userRepository.existsByUsername(username);
    }
    
    @Override
    public boolean existsByPhoneNumber(String phoneNumber) {
        return userRepository.existsByPhoneNumber(phoneNumber);
    }
    
    @Override
    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }
}