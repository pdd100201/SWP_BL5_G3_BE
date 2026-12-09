package com.koreanlearning.api.modules.catalog.service;

import com.koreanlearning.api.modules.catalog.dto.LearningCatalogDto.Mutation;
import com.koreanlearning.api.modules.catalog.dto.LearningCatalogDto.Result;
import com.koreanlearning.api.modules.catalog.dto.LearningCatalogDto.Snapshot;
import com.koreanlearning.api.modules.catalog.dto.LearningCatalogDto.Submission;
import java.util.List;
import java.util.Set;
import tools.jackson.databind.JsonNode;

public interface LearningCatalogService {
    Set<String> KINDS = Set.of("hangul", "shadowing", "topik");

    List<JsonNode> published(String kind);

    Snapshot read(String kind);

    Snapshot mutate(String kind, String id, Mutation mutation);

    Result grade(String id, Submission submission);
}
