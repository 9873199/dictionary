package com.dictionary.repository;

import com.dictionary.entity.Favorite;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FavoriteRepository extends JpaRepository<Favorite, Long> {
    
    List<Favorite> findAllByOrderByCreatedAtDesc();
    
    Optional<Favorite> findByWordText(String wordText);
    
    boolean existsByWordText(String wordText);
    
    void deleteByWordText(String wordText);
}
