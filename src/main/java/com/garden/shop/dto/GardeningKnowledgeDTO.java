package com.garden.shop.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class GardeningKnowledgeDTO {
    private Long knowledgeId;
    private String title;
    private String content;
    private String category;
    private String author;
    private Long viewCount;
    private LocalDateTime createTime;
}