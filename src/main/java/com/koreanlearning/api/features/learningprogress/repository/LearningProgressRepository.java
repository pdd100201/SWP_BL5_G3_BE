package com.koreanlearning.api.features.learningprogress.repository;

import com.koreanlearning.api.features.account.api.AccountAccess;
import com.koreanlearning.api.platform.persistence.JsonJdbc;
import java.util.List;
import org.springframework.stereotype.Repository;
import tools.jackson.databind.JsonNode;

@Repository
public class LearningProgressRepository {
    private final AccountAccess accounts;
    private final JsonJdbc queries;
    public LearningProgressRepository(AccountAccess accounts, JsonJdbc queries) { this.accounts = accounts; this.queries = queries; }

    public List<JsonNode> attempts(String user) {
        return queries.query("""
            SELECT JSON_OBJECT('type',attempt_type,'total',COUNT(*),
              'completed',SUM(status='COMPLETED'),'inProgress',SUM(status='IN_PROGRESS'),
              'abandoned',SUM(status='ABANDONED'))
            FROM learning_attempts WHERE user_id=? GROUP BY attempt_type ORDER BY attempt_type
            """, accounts.userId(user));
    }
}
