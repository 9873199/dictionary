package com.dictionary.service;

import com.dictionary.entity.History;
import com.dictionary.repository.HistoryRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class HistoryService {

    private final HistoryRepository historyRepository;
    private final int maxHistoryCount;

    public HistoryService(HistoryRepository historyRepository,
                          @Value("${history.max-count:20}") int maxHistoryCount) {
        this.historyRepository = historyRepository;
        this.maxHistoryCount = maxHistoryCount;
    }

    @Transactional
    public History addHistory(String wordText) {
        String trimmedWord = wordText.trim().toLowerCase();
        
        historyRepository.deleteByWordText(trimmedWord);
        
        History history = new History();
        history.setWordText(trimmedWord);
        history.setSearchTime(LocalDateTime.now());
        
        History saved = historyRepository.save(history);
        
        cleanupOldHistory();
        
        return saved;
    }

    @Transactional
    public void cleanupOldHistory() {
        List<History> allHistory = historyRepository.findAllByOrderBySearchTimeDesc();
        
        if (allHistory.size() > maxHistoryCount) {
            List<History> toDelete = allHistory.subList(maxHistoryCount, allHistory.size());
            historyRepository.deleteAll(toDelete);
        }
    }

    public List<History> getHistory() {
        return historyRepository.findAllByOrderBySearchTimeDesc();
    }

    @Transactional
    public void clearHistory() {
        historyRepository.deleteAll();
    }
}
