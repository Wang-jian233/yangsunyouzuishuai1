package com.garden.shop.controller;

import com.garden.shop.model.User;
import com.garden.shop.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest loginRequest) {
        Map<String, Object> response = new HashMap<>();

        Optional<User> userOptional = userService.findByUsername(loginRequest.getUsername());

        if (userOptional.isPresent()) {
            User user = userOptional.get();
            if (passwordEncoder.matches(loginRequest.getPassword(), user.getPassword())) {
                // 登录成功，返回用户信息
                response.put("success", true);
                response.put("message", "登录成功");
                Map<String, Object> userData = new HashMap<>();
                userData.put("id", user.getUserId());
                userData.put("username", user.getUsername());
                userData.put("phone", user.getPhoneNumber());
                userData.put("email", user.getEmail());  // 添加邮箱
                userData.put("avatar", user.getAvatar());  // 添加头像
                userData.put("memberLevel", user.getMemberLevel());  // 添加会员等级
                userData.put("experienceTags", user.getExperienceTags());  // 添加兴趣标签
                response.put("user", userData);
                return ResponseEntity.ok(response);
            } else {
                // 密码错误
                response.put("success", false);
                response.put("message", "用户名或密码错误");
                return ResponseEntity.badRequest().body(response);
            }
        } else {
            // 用户不存在
            response.put("success", false);
            response.put("message", "用户名或密码错误");
            return ResponseEntity.badRequest().body(response);
        }
    }
}

// 登录请求数据类
class LoginRequest {
    private String username;
    private String password;

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}