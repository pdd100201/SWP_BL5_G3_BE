package com.koreanlearning.api.modules.studyroom.service.impl;
import com.koreanlearning.api.modules.studyroom.service.StudyRoomService;
import com.koreanlearning.api.common.persistence.*;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.*;
@Service
public class StudyRoomServiceImpl implements StudyRoomService{
 private final LearningStore store;private final ObjectMapper json;
 public StudyRoomServiceImpl(LearningStore store,ObjectMapper json){this.store=store;this.json=json;}
 public JsonNode collections(String user,String section,int page,int size){if(!section.isEmpty()&&!Set.of("PRONUNCIATION","TEXTBOOK","TOPIK","READING").contains(section))throw new ResponseStatusException(HttpStatus.BAD_REQUEST);return ApiData.page(json,store.resources("study-collection").stream().filter(n->section.isEmpty()||section.equals(n.path("section").asString())).toList(),page,size);}
 public JsonNode lessons(String user,String code,int page,int size){store.resource("study-collection",code);return ApiData.page(json,store.resources("study-lesson").stream().filter(n->code.equals(n.path("collectionCode").asString())).toList(),page,size);}
}
