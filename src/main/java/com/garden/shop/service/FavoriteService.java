package com.garden.shop.service;

import com.garden.shop.model.Favorite;
import com.garden.shop.model.User;

import java.util.List;

public interface FavoriteService {

    /**
     * 保存收藏
     */
    Favorite saveFavorite(Favorite favorite);

    /**
     * 根据用户获取收藏列表
     */
    List<Favorite> findByUser(User user);

    /**
     * 根据用户和类型获取收藏列表
     */
    List<Favorite> findByUserAndItemType(User user, String itemType);

    /**
     * 删除收藏
     */
    void removeFavorite(User user, Long itemId);

    /**
     * 检查是否已收藏
     */
    boolean isFavorite(User user, Long itemId, String itemType);

    /**
     * 根据用户和商品ID删除收藏
     */
    void removeByUserAndItemId(User user, Long itemId);
}