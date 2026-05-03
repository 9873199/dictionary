package com.dictionary.controller;

import com.dictionary.entity.History;
import com.dictionary.service.HistoryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/history")
@CrossOrigin(origins = "*")
public class HistoryController {

    private final HistoryService historyService;

    public HistoryController(HistoryService historyService) {
        this.historyService = historyService;
    }

    @GetMapping
    public ResponseEntity<List<History>> getHistory() {
        List<History> history = historyService.getHistory();
        return ResponseEntity.ok(history);
    }

    @PostMapping("/{word}")
    public ResponseEntity<History> addHistory(@PathVariable String word) {
        if (word == null || word.trim().isEmpty()) {
            return ResponseEntity.badRequest().build();
        }
        History history = historyService.addHistory(word.trim());
        return ResponseEntity.ok(history);
    }

    @DeleteMapping
    public ResponseEntity<?> clearHistory() {
        historyService.clearHistory();
        return ResponseEntity.ok(Map.of("message", "History cleared successfully"));
    }
}
