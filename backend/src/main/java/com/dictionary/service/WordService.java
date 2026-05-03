package com.dictionary.service;

import com.dictionary.dto.DictionaryApiResponse;
import com.dictionary.entity.Word;
import com.dictionary.repository.WordRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@Slf4j
public class WordService {

    private final WordRepository wordRepository;
    private final DictionaryApiService dictionaryApiService;
    private final ObjectMapper objectMapper;

    @Autowired
    public WordService(WordRepository wordRepository,
                        DictionaryApiService dictionaryApiService,
                        ObjectMapper objectMapper) {
        this.wordRepository = wordRepository;
        this.dictionaryApiService = dictionaryApiService;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public Optional<Map<String, Object>> lookupWord(String wordText) {
        String trimmedWord = wordText.trim().toLowerCase();
        
        Optional<Word> cachedWord = wordRepository.findByWordText(trimmedWord);
        if (cachedWord.isPresent()) {
            log.info("Word '{}' found in cache", trimmedWord);
            return Optional.of(convertToMap(cachedWord.get()));
        }
        
        log.info("Word '{}' not in cache, calling API", trimmedWord);
        Optional<DictionaryApiResponse> apiResponse = dictionaryApiService.lookupWord(trimmedWord);
        
        if (apiResponse.isPresent()) {
            Word wordEntity = saveToCache(trimmedWord, apiResponse.get());
            return Optional.of(convertToMap(wordEntity));
        }
        
        return Optional.empty();
    }

    @Transactional
    public Word saveToCache(String wordText, DictionaryApiResponse apiResponse) {
        Word word = new Word();
        word.setWordText(wordText);
        
        String phonetic = extractPhonetic(apiResponse);
        word.setPhonetic(phonetic);
        
        String audioUrl = extractAudioUrl(apiResponse);
        word.setAudioUrl(audioUrl);
        
        try {
            String meaningsJson = objectMapper.writeValueAsString(extractMeanings(apiResponse));
            word.setMeanings(meaningsJson);
        } catch (JsonProcessingException e) {
            log.error("Failed to serialize meanings for word: {}", wordText, e);
            word.setMeanings("[]");
        }
        
        return wordRepository.save(word);
    }

    private String extractPhonetic(DictionaryApiResponse response) {
        if (response.getPhonetics() != null) {
            for (DictionaryApiResponse.Phonetic phonetic : response.getPhonetics()) {
                if (phonetic.getText() != null && !phonetic.getText().isEmpty()) {
                    return phonetic.getText();
                }
            }
        }
        return "";
    }

    private String extractAudioUrl(DictionaryApiResponse response) {
        if (response.getPhonetics() != null) {
            for (DictionaryApiResponse.Phonetic phonetic : response.getPhonetics()) {
                if (phonetic.getAudio() != null && !phonetic.getAudio().isEmpty()) {
                    return phonetic.getAudio();
                }
            }
        }
        return "";
    }

    private List<Map<String, Object>> extractMeanings(DictionaryApiResponse response) {
        List<Map<String, Object>> meaningsList = new ArrayList<>();
        
        if (response.getMeanings() == null) {
            return meaningsList;
        }
        
        for (DictionaryApiResponse.Meaning meaning : response.getMeanings()) {
            Map<String, Object> meaningMap = new LinkedHashMap<>();
            meaningMap.put("partOfSpeech", meaning.getPartOfSpeech());
            
            List<Map<String, Object>> definitionsList = new ArrayList<>();
            if (meaning.getDefinitions() != null) {
                for (DictionaryApiResponse.Definition definition : meaning.getDefinitions()) {
                    Map<String, Object> defMap = new LinkedHashMap<>();
                    defMap.put("definition", definition.getDefinition());
                    defMap.put("example", definition.getExample());
                    defMap.put("synonyms", definition.getSynonyms());
                    defMap.put("antonyms", definition.getAntonyms());
                    definitionsList.add(defMap);
                }
            }
            meaningMap.put("definitions", definitionsList);
            meaningMap.put("synonyms", meaning.getSynonyms());
            meaningMap.put("antonyms", meaning.getAntonyms());
            
            meaningsList.add(meaningMap);
        }
        
        return meaningsList;
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> convertToMap(Word word) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("word", word.getWordText());
        result.put("phonetic", word.getPhonetic());
        result.put("audioUrl", word.getAudioUrl());
        
        try {
            List<Map<String, Object>> meanings = objectMapper.readValue(
                word.getMeanings(), List.class);
            result.put("meanings", meanings);
        } catch (JsonProcessingException e) {
            log.error("Failed to deserialize meanings for word: {}", word.getWordText(), e);
            result.put("meanings", new ArrayList<>());
        }
        
        return result;
    }

    public Optional<Word> findCachedWord(String wordText) {
        return wordRepository.findByWordText(wordText.toLowerCase().trim());
    }

    public boolean isWordCached(String wordText) {
        return wordRepository.existsByWordText(wordText.toLowerCase().trim());
    }
}
