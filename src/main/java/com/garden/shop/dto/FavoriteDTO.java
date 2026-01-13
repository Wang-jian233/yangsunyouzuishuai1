package com.garden.shop.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class FavoriteDTO {
    private Long favoriteId;
    private Long userId;
    private Long itemId;
    private String itemType;
    private LocalDateTime createTime;
}