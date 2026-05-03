package com.dictionary.repository;

import com.dictionary.entity.History;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface HistoryRepository extends JpaRepository<History, Long> {
    
    List<History> findAllByOrderBySearchTimeDesc();
    
    @Query("SELECT h FROM History h ORDER BY h.searchTime DESC")
    List<History> findLatestHistory(int limit);
    
    void deleteByWordText(String wordText);
}
