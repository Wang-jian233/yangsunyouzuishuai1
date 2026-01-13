package com.garden.shop.model;

import lombok.Data;
import javax.persistence.*;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Entity
@Table(name = "tb_user")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long userId;
    
    @Column(nullable = false, unique = true)
    private String username;
    
    @Column(nullable = false)
    private String password;
    
    @Column(unique = true)
    private String phoneNumber;
    
    @Column(unique = true)
    private String email;
    
    @Column(length = 10000) // 增加长度以支持更大的Base64图片数据
    private String avatar;
    
    @Column(length = 100) // 会员等级字段长度
    private String memberLevel;
    
    @Column(length = 50) // 经验级别字段长度
    private String experience;
    
    @Column(length = 500) // 经验标签字段长度，支持多个标签
    private String experienceTags;
    

    
    @Column(updatable = false)
    private LocalDateTime createTime;
    
    private LocalDateTime updateTime;
    
    @PrePersist
    protected void onCreate() {
        createTime = LocalDateTime.now();
        updateTime = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updateTime = LocalDateTime.now();
    }
}