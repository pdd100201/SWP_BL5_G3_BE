package com.koreanlearning.api.features.contentmanagement.service;

import com.koreanlearning.api.features.contentmanagement.dto.LearningContentDto.Mutation;
import com.koreanlearning.api.features.contentmanagement.dto.LearningContentDto.Result;
import com.koreanlearning.api.features.contentmanagement.dto.LearningContentDto.Snapshot;
import com.koreanlearning.api.features.contentmanagement.dto.LearningContentDto.Submission;
import java.util.List;
import java.util.Set;
import tools.jackson.databind.JsonNode;

public interface LearningContentService {
    Set<String> KINDS = com.koreanlearning.api.features.administration.service.ModuleGrantService.CATALOG_MODULES;

    List<JsonNode> published(String kind);
    JsonNode publishedItem(String kind, String id);
    JsonNode publishedPage(String kind, int page, int size);

    Snapshot read(String kind);

    Snapshot mutate(String kind, String id, Mutation mutation);

    Result grade(String id, Submission submission);
}
