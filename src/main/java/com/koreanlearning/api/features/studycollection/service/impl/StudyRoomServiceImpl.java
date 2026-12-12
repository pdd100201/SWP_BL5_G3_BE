package com.koreanlearning.api.features.studycollection.service.impl;
import com.koreanlearning.api.features.studycollection.service.StudyRoomService;
import com.koreanlearning.api.shared.api.ApiData;
import com.koreanlearning.api.features.studycollection.repository.StudyCollectionRepository;
import com.koreanlearning.api.features.studycollection.api.StudyCollectionAccess;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.*;
@Service
public class StudyRoomServiceImpl implements StudyRoomService, StudyCollectionAccess{
 private final StudyCollectionRepository store;private final ObjectMapper json;
 public StudyRoomServiceImpl(StudyCollectionRepository store,ObjectMapper json){this.store=store;this.json=json;}
 public JsonNode collections(String user,String section,int page,int size){if(!section.isEmpty()&&!Set.of("PRONUNCIATION","TEXTBOOK","TOPIK","READING").contains(section))throw new ResponseStatusException(HttpStatus.BAD_REQUEST);return ApiData.page(json,store.resources("study-collection").stream().filter(n->section.isEmpty()||section.equals(n.path("section").asString())).toList(),page,size);}
 public JsonNode lessons(String user,String code,int page,int size){resource("study-collection",code);return ApiData.page(json,store.resources("study-lesson").stream().filter(n->code.equals(n.path("collectionCode").asString())).toList(),page,size);}
 public List<JsonNode> resources(String type) { return store.resources(type); }
 public JsonNode resource(String type, String code) {
  return resources(type).stream().filter(n -> code.equals(n.path("code").asString())).findFirst()
   .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
 }
}
