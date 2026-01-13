package com.garden.shop.service.impl;

import com.garden.shop.model.Favorite;
import com.garden.shop.model.User;
import com.garden.shop.repository.FavoriteRepository;
import com.garden.shop.service.FavoriteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FavoriteServiceImpl implements FavoriteService {

    @Autowired
    private FavoriteRepository favoriteRepository;

    @Override
    public Favorite saveFavorite(Favorite favorite) {
        return favoriteRepository.save(favorite);
    }

    @Override
    public List<Favorite> findByUser(User user) {
        return favoriteRepository.findByUser(user);
    }

    @Override
    public List<Favorite> findByUserAndItemType(User user, String itemType) {
        return favoriteRepository.findByUserAndItemType(user, itemType);
    }

    @Override
    public void removeFavorite(User user, Long itemId) {
        List<Favorite> favorites = favoriteRepository.findByUser(user);
        for (Favorite favorite : favorites) {
            if (favorite.getItemId().equals(itemId)) {
                favoriteRepository.delete(favorite);
                break;
            }
        }
    }

    @Override
    public boolean isFavorite(User user, Long itemId, String itemType) {
        List<Favorite> favorites = favoriteRepository.findByUser(user);
        for (Favorite favorite : favorites) {
            if (favorite.getItemId().equals(itemId) && favorite.getItemType().equals(itemType)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public void removeByUserAndItemId(User user, Long itemId) {
        List<Favorite> favorites = favoriteRepository.findByUser(user);
        for (Favorite favorite : favorites) {
            if (favorite.getItemId().equals(itemId)) {
                favoriteRepository.delete(favorite);
                return;
            }
        }
    }
}