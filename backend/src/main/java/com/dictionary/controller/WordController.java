package com.dictionary.controller;

import com.dictionary.service.HistoryService;
import com.dictionary.service.WordService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/words")
@CrossOrigin(origins = "*")
public class WordController {

    private final WordService wordService;
    private final HistoryService historyService;

    public WordController(WordService wordService, HistoryService historyService) {
        this.wordService = wordService;
        this.historyService = historyService;
    }

    @GetMapping("/lookup/{word}")
    public ResponseEntity<?> lookupWord(@PathVariable String word) {
        if (word == null || word.trim().isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Word cannot be empty"));
        }

        var result = wordService.lookupWord(word.trim());
        
        if (result.isPresent()) {
            historyService.addHistory(word.trim());
            return ResponseEntity.ok(result.get());
        } else {
            return ResponseEntity.status(404).body(Map.of(
                "error", "Word not found",
                "message", "Sorry, we couldn't find definitions for the word you were looking for."
            ));
        }
    }

    @GetMapping("/check/{word}")
    public ResponseEntity<?> checkWord(@PathVariable String word) {
        boolean cached = wordService.isWordCached(word);
        Map<String, Object> response = new HashMap<>();
        response.put("word", word.trim().toLowerCase());
        response.put("cached", cached);
        return ResponseEntity.ok(response);
    }
}
