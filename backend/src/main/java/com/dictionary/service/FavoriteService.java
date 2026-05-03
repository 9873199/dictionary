package com.dictionary.service;

import com.dictionary.entity.Favorite;
import com.dictionary.repository.FavoriteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class FavoriteService {

    private final FavoriteRepository favoriteRepository;

    public FavoriteService(FavoriteRepository favoriteRepository) {
        this.favoriteRepository = favoriteRepository;
    }

    @Transactional
    public Favorite addFavorite(String wordText) {
        String trimmedWord = wordText.trim().toLowerCase();
        
        if (favoriteRepository.existsByWordText(trimmedWord)) {
            return favoriteRepository.findByWordText(trimmedWord).orElse(null);
        }
        
        Favorite favorite = new Favorite();
        favorite.setWordText(trimmedWord);
        
        return favoriteRepository.save(favorite);
    }

    @Transactional
    public void removeFavorite(String wordText) {
        String trimmedWord = wordText.trim().toLowerCase();
        favoriteRepository.deleteByWordText(trimmedWord);
    }

    public boolean isFavorite(String wordText) {
        String trimmedWord = wordText.trim().toLowerCase();
        return favoriteRepository.existsByWordText(trimmedWord);
    }

    public List<Favorite> getFavorites() {
        return favoriteRepository.findAllByOrderByCreatedAtDesc();
    }

    @Transactional
    public void clearFavorites() {
        favoriteRepository.deleteAll();
    }
}
