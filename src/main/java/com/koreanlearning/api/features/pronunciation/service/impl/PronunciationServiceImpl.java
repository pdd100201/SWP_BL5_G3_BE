package com.koreanlearning.api.features.pronunciation.service.impl;
import com.koreanlearning.api.features.pronunciation.service.PronunciationService;
import com.koreanlearning.api.shared.api.ApiData;
import com.koreanlearning.api.features.pronunciation.repository.PronunciationRepository;
import com.koreanlearning.api.features.learningprogress.api.LearningAttemptAccess;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.*;
import tools.jackson.databind.node.ObjectNode;
@Service
public class PronunciationServiceImpl implements PronunciationService{
 private final PronunciationRepository store;private final LearningAttemptAccess attempts;private final ObjectMapper json;
 public PronunciationServiceImpl(PronunciationRepository store,ObjectMapper json,LearningAttemptAccess attempts){this.store=store;this.json=json;this.attempts=attempts;}
 public JsonNode stages(String user,int page,int size){return ApiData.page(json,store.resources("pronunciation-stage"),page,size);}
 public List<JsonNode> sounds(String group){return store.resources("pronunciation-sound").stream().filter(n->group.isEmpty()||group.equals(n.path("group").asString())).toList();}
 public JsonNode lessons(String code,int page,int size){store.resource("pronunciation-stage",code);return ApiData.page(json,store.resources("pronunciation-lesson").stream().filter(n->code.equals(n.path("stageCode").asString())).toList(),page,size);}
 public JsonNode lesson(String code){ObjectNode out=(ObjectNode)store.resource("pronunciation-lesson",code).deepCopy();out.remove("stageCode");out.remove("prerequisiteLessonCode");return out;}
 public JsonNode start(String user,JsonNode input){String code=ApiData.text(input,"lessonCode",80);JsonNode lesson=store.resource("pronunciation-lesson",code);String prerequisite=lesson.path("prerequisiteLessonCode").asString("");if(!prerequisite.isEmpty()&&!store.find(user,"pronunciation-complete",prerequisite).isPresent())throw new ResponseStatusException(HttpStatus.CONFLICT,"Complete prerequisite lesson");ObjectNode session=json.createObjectNode().put("id",UUID.randomUUID().toString()).put("lessonCode",code).put("status","IN_PROGRESS");session.set("sounds",lesson.path("sounds"));attempts.save(user,"pronunciation-session",session.path("id").asString(),session);return view(session);}
 private JsonNode view(JsonNode session){ObjectNode out=(ObjectNode)session.deepCopy();out.remove("sounds");return out;}
 public JsonNode get(String user,String id){return view(attempts.get(user,"pronunciation-session",id));}
 @Transactional public JsonNode submit(String user,String id,JsonNode input){ObjectNode session=(ObjectNode)attempts.lock(user,"pronunciation-session",id);JsonNode submitted=input.path("completedSoundCodes");if(!submitted.isArray())throw new ResponseStatusException(HttpStatus.BAD_REQUEST);Set<String> expected=new HashSet<>(),actual=new HashSet<>();for(JsonNode sound:session.path("sounds"))expected.add(sound.path("code").asString());for(JsonNode code:submitted){if(!code.isString()||!actual.add(code.asString()))throw new ResponseStatusException(HttpStatus.BAD_REQUEST);}if(!expected.equals(actual))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Complete required sounds");session.put("status","COMPLETED");attempts.save(user,"pronunciation-session",id,session);store.save(user,"pronunciation-complete",session.path("lessonCode").asString(),json.createObjectNode().put("completed",true));attempts.activity(user,"pronunciation",id,expected.size());return view(session);}
}
