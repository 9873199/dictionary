package com.dictionary.service;

import com.dictionary.dto.DictionaryApiResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.Optional;

@Service
@Slf4j
public class DictionaryApiService {

    private final RestTemplate restTemplate;
    private final String apiUrl;

    public DictionaryApiService(RestTemplate restTemplate,
                                 @Value("${dictionary.api.url:https://api.dictionaryapi.dev/api/v2/entries/en/}") String apiUrl) {
        this.restTemplate = restTemplate;
        this.apiUrl = apiUrl;
    }

    public Optional<DictionaryApiResponse> lookupWord(String word) {
        String trimmedWord = word.trim().toLowerCase();
        String url = apiUrl + trimmedWord;
        
        log.debug("Calling Dictionary API: {}", url);
        
        try {
            DictionaryApiResponse[] responses = restTemplate.getForObject(url, DictionaryApiResponse[].class);
            if (responses != null && responses.length > 0) {
                log.debug("API returned {} definitions for word: {}", responses.length, trimmedWord);
                return Optional.of(responses[0]);
            }
        } catch (RestClientException e) {
            log.warn("Failed to look up word '{}': {}", trimmedWord, e.getMessage());
        }
        
        return Optional.empty();
    }
}
