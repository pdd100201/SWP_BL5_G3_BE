package com.koreanlearning.api.features.contentmanagement.api;

import java.util.List;

public interface GameBoxVocabulary {
    record Word(String korean, String meaning) {}

    List<Word> publishedWords();
}
