package com.koreanlearning.api.modules.learningcontent.service;

import com.koreanlearning.api.modules.learningcontent.dto.LearningContentDto.Mutation;
import com.koreanlearning.api.modules.learningcontent.dto.LearningContentDto.Result;
import com.koreanlearning.api.modules.learningcontent.dto.LearningContentDto.Snapshot;
import com.koreanlearning.api.modules.learningcontent.dto.LearningContentDto.Submission;
import java.util.List;
import java.util.Set;
import tools.jackson.databind.JsonNode;

public interface LearningContentService {
    Set<String> KINDS = Set.of("hangul", "shadowing", "topik");

    List<JsonNode> published(String kind);

    Snapshot read(String kind);

    Snapshot mutate(String kind, String id, Mutation mutation);

    Result grade(String id, Submission submission);
}
