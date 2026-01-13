package com.garden.shop.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class CategoryDTO {
    private Long categoryId;
    private String categoryName;
    private Long parentId;
    private String iconUrl;
    private String sceneTags;
    private LocalDateTime createTime;
}