package com.garden.shop.model;

import lombok.Data;
import javax.persistence.*;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "tb_gardening_knowledge")
public class GardeningKnowledge {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long knowledgeId;
    
    @Column(nullable = false)
    private String title;
    
    @Column(length = 10000, nullable = false)
    private String content;
    
    private String category;
    
    private String author;
    
    private Long viewCount = 0L;
    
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