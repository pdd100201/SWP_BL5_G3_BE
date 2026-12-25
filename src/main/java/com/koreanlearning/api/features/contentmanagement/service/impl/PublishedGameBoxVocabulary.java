package com.koreanlearning.api.features.contentmanagement.service.impl;

import com.koreanlearning.api.features.contentmanagement.api.GameBoxVocabulary;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

@Service
public class PublishedGameBoxVocabulary implements GameBoxVocabulary {
    private final JdbcTemplate jdbc;

    public PublishedGameBoxVocabulary(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    @Override
    // Game Box > Tu vung: Chi lay ban cong bo moi nhat cua moi ma tu co nghia tieng Viet, toi da 100 tu.
    public List<Word> publishedWords() {
        return jdbc.query("""
            SELECT i.korean_text, i.meaning_vi FROM learning_items i
            WHERE i.item_type='VOCABULARY' AND i.status='PUBLISHED'
              AND NULLIF(TRIM(i.meaning_vi),'') IS NOT NULL
              AND i.revision=(SELECT MAX(x.revision) FROM learning_items x
                WHERE x.code=i.code AND x.item_type='VOCABULARY' AND x.status='PUBLISHED')
            ORDER BY i.code LIMIT 100
            """, (row, index) -> new Word(row.getString(1), row.getString(2)));
    }
}
