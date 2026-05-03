package com.dictionary.dto;

import java.util.List;
import java.util.Map;

public class BatchLookupResult {
    private String word;
    private boolean success;
    private String phonetic;
    private String audioUrl;
    private List<Map<String, Object>> meanings;
    private String errorMessage;

    public static BatchLookupResult success(String word, String phonetic, String audioUrl, 
                                            List<Map<String, Object>> meanings) {
        BatchLookupResult result = new BatchLookupResult();
        result.setWord(word);
        result.setSuccess(true);
        result.setPhonetic(phonetic);
        result.setAudioUrl(audioUrl);
        result.setMeanings(meanings);
        return result;
    }

    public static BatchLookupResult failure(String word, String errorMessage) {
        BatchLookupResult result = new BatchLookupResult();
        result.setWord(word);
        result.setSuccess(false);
        result.setErrorMessage(errorMessage);
        return result;
    }

    public String getWord() {
        return word;
    }

    public void setWord(String word) {
        this.word = word;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getPhonetic() {
        return phonetic;
    }

    public void setPhonetic(String phonetic) {
        this.phonetic = phonetic;
    }

    public String getAudioUrl() {
        return audioUrl;
    }

    public void setAudioUrl(String audioUrl) {
        this.audioUrl = audioUrl;
    }

    public List<Map<String, Object>> getMeanings() {
        return meanings;
    }

    public void setMeanings(List<Map<String, Object>> meanings) {
        this.meanings = meanings;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
}
