package com.dictionary.controller;

import com.dictionary.dto.BatchLookupResult;
import com.dictionary.service.BatchLookupService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/batch")
@CrossOrigin(origins = "*")
public class BatchController {

    private final BatchLookupService batchLookupService;

    public BatchController(BatchLookupService batchLookupService) {
        this.batchLookupService = batchLookupService;
    }

    @PostMapping("/lookup")
    public ResponseEntity<?> batchLookup(@RequestBody Map<String, List<String>> request) {
        List<String> words = request.get("words");
        if (words == null || words.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Words list cannot be empty"));
        }

        List<BatchLookupResult> results = batchLookupService.lookupBatch(words);
        return ResponseEntity.ok(results);
    }

    @PostMapping("/upload")
    public ResponseEntity<?> uploadAndLookup(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "File cannot be empty"));
        }

        try {
            List<String> words = new ArrayList<>();
            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    String trimmed = line.trim();
                    if (!trimmed.isEmpty()) {
                        words.add(trimmed);
                    }
                }
            }

            if (words.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "File contains no valid words"));
            }

            List<BatchLookupResult> results = batchLookupService.lookupBatch(words);
            return ResponseEntity.ok(results);
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(Map.of("error", "Failed to process file: " + e.getMessage()));
        }
    }

    @PostMapping("/export")
    public ResponseEntity<byte[]> exportResults(@RequestBody List<BatchLookupResult> results) {
        StringBuilder csvBuilder = new StringBuilder();
        csvBuilder.append("Word,Phonetic,PartOfSpeech,Definition,Example,AudioUrl\n");

        for (BatchLookupResult result : results) {
            if (!result.isSuccess()) {
                csvBuilder.append(escapeCsv(result.getWord())).append(",")
                        .append("NOT FOUND,,").append(escapeCsv(result.getErrorMessage())).append(",\n");
                continue;
            }

            if (result.getMeanings() == null || result.getMeanings().isEmpty()) {
                csvBuilder.append(escapeCsv(result.getWord())).append(",")
                        .append(escapeCsv(result.getPhonetic() != null ? result.getPhonetic() : "")).append(",,,\n");
                continue;
            }

            for (Map<String, Object> meaning : result.getMeanings()) {
                String partOfSpeech = (String) meaning.get("partOfSpeech");
                @SuppressWarnings("unchecked")
                List<Map<String, Object>> definitions = (List<Map<String, Object>>) meaning.get("definitions");

                if (definitions != null) {
                    for (Map<String, Object> def : definitions) {
                        String definition = (String) def.get("definition");
                        String example = (String) def.get("example");

                        csvBuilder.append(escapeCsv(result.getWord())).append(",")
                                .append(escapeCsv(result.getPhonetic() != null ? result.getPhonetic() : "")).append(",")
                                .append(escapeCsv(partOfSpeech != null ? partOfSpeech : "")).append(",")
                                .append(escapeCsv(definition != null ? definition : "")).append(",")
                                .append(escapeCsv(example != null ? example : "")).append(",")
                                .append(escapeCsv(result.getAudioUrl() != null ? result.getAudioUrl() : "")).append("\n");
                    }
                }
            }
        }

        byte[] csvBytes = csvBuilder.toString().getBytes(StandardCharsets.UTF_8);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=dictionary_results.csv")
                .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
                .body(csvBytes);
    }

    private String escapeCsv(String value) {
        if (value == null) {
            return "";
        }
        if (value.contains(",") || value.contains("\"") || value.contains("\n") || value.contains("\r")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}
