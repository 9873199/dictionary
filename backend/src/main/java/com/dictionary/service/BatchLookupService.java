package com.dictionary.service;

import com.dictionary.dto.BatchLookupResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.stream.Collectors;

@Service
@Slf4j
public class BatchLookupService {

    private final WordService wordService;
    private final ThreadPoolTaskExecutor executor;
    private final int maxBatchSize;

    @Autowired
    public BatchLookupService(WordService wordService,
                               @Qualifier("dictionaryTaskExecutor") ThreadPoolTaskExecutor executor,
                               @Value("${batch.max-words:100}") int maxBatchSize) {
        this.wordService = wordService;
        this.executor = executor;
        this.maxBatchSize = maxBatchSize;
    }

    public List<BatchLookupResult> lookupBatch(List<String> words) {
        List<String> validWords = words.stream()
                .map(String::trim)
                .filter(w -> !w.isEmpty())
                .distinct()
                .limit(maxBatchSize)
                .collect(Collectors.toList());
        
        log.info("Starting batch lookup for {} words", validWords.size());
        
        List<CompletableFuture<BatchLookupResult>> futures = new ArrayList<>();
        
        for (String word : validWords) {
            CompletableFuture<BatchLookupResult> future = CompletableFuture.supplyAsync(
                    () -> lookupSingleWord(word),
                    executor
            );
            futures.add(future);
        }
        
        CompletableFuture<Void> allFutures = CompletableFuture.allOf(
                futures.toArray(new CompletableFuture[0])
        );
        
        try {
            allFutures.get();
            return futures.stream()
                    .map(this::getFutureResult)
                    .collect(Collectors.toList());
        } catch (InterruptedException | ExecutionException e) {
            log.error("Batch lookup failed", e);
            return validWords.stream()
                    .map(w -> BatchLookupResult.failure(w, "Batch lookup failed: " + e.getMessage()))
                    .collect(Collectors.toList());
        }
    }

    private BatchLookupResult lookupSingleWord(String word) {
        try {
            log.debug("Looking up word: {}", word);
            var result = wordService.lookupWord(word);
            
            if (result.isPresent()) {
                Map<String, Object> data = result.get();
                @SuppressWarnings("unchecked")
                List<Map<String, Object>> meanings = (List<Map<String, Object>>) data.get("meanings");
                return BatchLookupResult.success(
                        word,
                        (String) data.get("phonetic"),
                        (String) data.get("audioUrl"),
                        meanings
                );
            } else {
                return BatchLookupResult.failure(word, "Word not found");
            }
        } catch (Exception e) {
            log.error("Failed to lookup word: {}", word, e);
            return BatchLookupResult.failure(word, "Error: " + e.getMessage());
        }
    }

    private BatchLookupResult getFutureResult(CompletableFuture<BatchLookupResult> future) {
        try {
            return future.get();
        } catch (InterruptedException | ExecutionException e) {
            log.error("Future execution failed", e);
            return BatchLookupResult.failure("unknown", "Execution failed: " + e.getMessage());
        }
    }
}
