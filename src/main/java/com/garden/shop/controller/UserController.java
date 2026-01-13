package com.garden.shop.controller;

import com.garden.shop.model.User;
import com.garden.shop.dto.UserDTO;
import com.garden.shop.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UserController {
    
    @Autowired
    private UserService userService;

    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@Valid @RequestBody User user) {
        Map<String, Object> response = new HashMap<>();
        
        if (userService.existsByUsername(user.getUsername())) {
            response.put("success", false);
            response.put("message", "Username is already taken!");
            return ResponseEntity.badRequest().body(response);
        }
        
        if (user.getPhoneNumber() != null && userService.existsByPhoneNumber(user.getPhoneNumber())) {
            Map<String, Object> response2 = new HashMap<>();
            response2.put("success", false);
            response2.put("message", "Phone number is already registered!");
            return ResponseEntity.badRequest().body(response2);
        }
        
        if (user.getEmail() != null && userService.existsByEmail(user.getEmail())) {
            Map<String, Object> response3 = new HashMap<>();
            response3.put("success", false);
            response3.put("message", "Email is already registered!");
            return ResponseEntity.badRequest().body(response3);
        }
        
        User newUser = userService.registerUser(user);
        Map<String, Object> response3 = new HashMap<>();
        response3.put("success", true);
        response3.put("message", "User registered successfully!");
        response3.put("data", newUser);
        return ResponseEntity.ok(response3);
    }
    
    @GetMapping("/{userId}")
    public ResponseEntity<UserDTO> getUserProfile(@PathVariable Long userId) {
        UserDTO userDTO = userService.getUserProfile(userId);
        return ResponseEntity.ok(userDTO);
    }
    
    @PutMapping("/{userId}")
    public ResponseEntity<?> updateUserProfile(@PathVariable Long userId, @Valid @RequestBody User userDetails) {
        try {
            User updatedUser = userService.updateUserProfile(userId, userDetails);
            if (updatedUser != null) {
                // 将User实体转换为UserDTO以确保字段一致性
                return ResponseEntity.ok(UserDTO.fromUser(updatedUser));
            } else {
                // 用户不存在
                Map<String, Object> response = new HashMap<>();
                response.put("success", false);
                response.put("message", "用户不存在");
                return ResponseEntity.status(404).body(response);
            }
        } catch (RuntimeException e) {
            // 处理唯一性约束违反等异常
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(response);
        }
    }
}