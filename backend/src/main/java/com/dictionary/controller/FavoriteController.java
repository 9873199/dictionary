package com.dictionary.controller;

import com.dictionary.entity.Favorite;
import com.dictionary.service.FavoriteService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/favorites")
@CrossOrigin(origins = "*")
public class FavoriteController {

    private final FavoriteService favoriteService;

    public FavoriteController(FavoriteService favoriteService) {
        this.favoriteService = favoriteService;
    }

    @GetMapping
    public ResponseEntity<List<Favorite>> getFavorites() {
        List<Favorite> favorites = favoriteService.getFavorites();
        return ResponseEntity.ok(favorites);
    }

    @GetMapping("/check/{word}")
    public ResponseEntity<?> isFavorite(@PathVariable String word) {
        boolean isFavorite = favoriteService.isFavorite(word);
        Map<String, Object> response = Map.of(
                "word", word.trim().toLowerCase(),
                "isFavorite", isFavorite
        );
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{word}")
    public ResponseEntity<Favorite> addFavorite(@PathVariable String word) {
        if (word == null || word.trim().isEmpty()) {
            return ResponseEntity.badRequest().build();
        }
        Favorite favorite = favoriteService.addFavorite(word.trim());
        return ResponseEntity.ok(favorite);
    }

    @DeleteMapping("/{word}")
    public ResponseEntity<?> removeFavorite(@PathVariable String word) {
        favoriteService.removeFavorite(word);
        return ResponseEntity.ok(Map.of(
                "message", "Word removed from favorites",
                "word", word.trim().toLowerCase()
        ));
    }

    @DeleteMapping
    public ResponseEntity<?> clearFavorites() {
        favoriteService.clearFavorites();
        return ResponseEntity.ok(Map.of("message", "Favorites cleared successfully"));
    }
}
