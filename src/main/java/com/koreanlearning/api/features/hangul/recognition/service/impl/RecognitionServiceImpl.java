package com.koreanlearning.api.features.hangul.recognition.service.impl;
import com.koreanlearning.api.features.hangul.recognition.service.RecognitionService;
import com.koreanlearning.api.shared.api.ApiData;
import com.koreanlearning.api.features.hangul.recognition.repository.RecognitionRepository;
import com.koreanlearning.api.features.learningprogress.api.LearningAttemptAccess;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.*;
import tools.jackson.databind.node.ObjectNode;
@Service
public class RecognitionServiceImpl implements RecognitionService{
 private final LearningAttemptAccess store;private final RecognitionRepository repository;private final ObjectMapper json;
 public RecognitionServiceImpl(LearningAttemptAccess store,ObjectMapper json,RecognitionRepository repository){this.store=store;this.json=json;this.repository=repository;}
 public JsonNode config(){return json.readTree("{\"modes\":[\"MEANING\",\"LISTENING\"],\"questionCounts\":[5,10,20]}");}
 public JsonNode start(String user,JsonNode input){String mode=ApiData.text(input,"mode",20);int count=input.path("questionCount").asInt();if(!Set.of("MEANING","LISTENING").contains(mode)||!Set.of(5,10,20).contains(count))throw new ResponseStatusException(HttpStatus.BAD_REQUEST);List<JsonNode> questions=new ArrayList<>(repository.questions().stream().filter(n->mode.equals(n.path("mode").asString())).toList());Collections.shuffle(questions);if(questions.size()<count)throw new ResponseStatusException(HttpStatus.CONFLICT,"Insufficient published questions");ObjectNode out=json.createObjectNode().put("id",UUID.randomUUID().toString()).put("mode",mode).put("status","IN_PROGRESS");out.set("questions",json.valueToTree(questions.subList(0,count)));store.save(user,"recognition",out.path("id").asString(),out);return publicSession(out);}
 public JsonNode get(String user,String id){return publicSession(store.get(user,"recognition",id));}
 private JsonNode publicSession(JsonNode original){ObjectNode out=(ObjectNode)original.deepCopy();out.remove("result");out.remove("submission");for(JsonNode q:out.path("questions")){((ObjectNode)q).remove("correctChoiceId");((ObjectNode)q).remove("explanation");((ObjectNode)q).remove("mode");((ObjectNode)q).remove("code");}return out;}
 public JsonNode result(String user,String id){JsonNode session=store.get(user,"recognition",id);if(!"COMPLETED".equals(session.path("status").asString()))throw new ResponseStatusException(HttpStatus.CONFLICT);return session.path("result");}
 @Transactional public JsonNode submit(String user,String id,JsonNode input){ObjectNode session=(ObjectNode)store.lock(user,"recognition",id);if("COMPLETED".equals(session.path("status").asString())){if(!input.equals(session.path("submission")))throw new ResponseStatusException(HttpStatus.CONFLICT);return session.path("result");}JsonNode answers=input.path("answers");if(!answers.isArray())throw new ResponseStatusException(HttpStatus.BAD_REQUEST);Map<String,String> choices=new HashMap<>();for(JsonNode a:answers){String q=ApiData.text(a,"questionId",80),c=ApiData.text(a,"choiceId",80);if(choices.put(q,c)!=null)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Repeated question");}if(choices.size()!=session.path("questions").size())throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Answer every question");int correct=0;var feedback=json.createArrayNode();for(JsonNode q:session.path("questions")){String chosen=choices.remove(q.path("id").asString());boolean valid=false;for(JsonNode c:q.path("choices"))if(c.path("id").asString().equals(chosen))valid=true;if(!valid)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid choice");if(q.path("correctChoiceId").asString().equals(chosen))correct++;feedback.addObject().put("questionId",q.path("id").asString()).put("correctChoiceId",q.path("correctChoiceId").asString()).put("explanation",q.path("explanation").asString());}ObjectNode result=json.createObjectNode().put("sessionId",id).put("correct",correct).put("total",session.path("questions").size());result.set("feedback",feedback);session.put("status","COMPLETED");session.set("result",result);session.set("submission",input);store.save(user,"recognition",id,session);store.activity(user,"recognition",id,correct);return result;}
}
