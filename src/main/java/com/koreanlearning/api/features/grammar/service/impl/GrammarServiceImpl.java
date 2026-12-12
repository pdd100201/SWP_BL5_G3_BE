package com.koreanlearning.api.features.grammar.service.impl;
import com.koreanlearning.api.features.grammar.service.GrammarService;
import com.koreanlearning.api.shared.api.ApiData;
import com.koreanlearning.api.features.grammar.repository.GrammarRepository;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.*;
import tools.jackson.databind.node.ObjectNode;
@Service
public class GrammarServiceImpl implements GrammarService {
 private final GrammarRepository store;private final ObjectMapper json;
 public GrammarServiceImpl(GrammarRepository store,ObjectMapper json){this.store=store;this.json=json;}
 public List<JsonNode> filter(String user,Integer level,String category,String q,String status){if((level!=null&&(level<1||level>6))||q.length()>200||(!status.isEmpty()&&!Set.of("LEARNING","MASTERED","REVIEW").contains(status)))throw new ResponseStatusException(HttpStatus.BAD_REQUEST);return store.resources("grammar").stream().filter(n->level==null||n.path("level").asInt()==level).filter(n->category.isEmpty()||category.equals(n.path("category").asString())).filter(n->n.toString().toLowerCase(Locale.ROOT).contains(q.toLowerCase(Locale.ROOT))).filter(n->status.isEmpty()||status.equals(store.find(user,"grammar-state",n.path("code").asString()).map(s->s.path("status").asString()).orElse("LEARNING"))).toList();}
 public JsonNode list(String user,Integer level,String category,String q,String status,int page,int size){return ApiData.page(json,filter(user,level,category,q,status),page,size);}
 public JsonNode get(String code){return store.resource("grammar",code);}
 public JsonNode state(String user,String code,JsonNode input){get(code);String status=ApiData.text(input,"status",20);if(!Set.of("LEARNING","MASTERED","REVIEW").contains(status))throw new ResponseStatusException(HttpStatus.BAD_REQUEST);ObjectNode out=json.createObjectNode().put("status",status);return store.save(user,"grammar-state",code,out);}
 public JsonNode summary(String user,Integer level){ObjectNode out=json.createObjectNode();out.put("total",filter(user,level,"","","").size());out.put("mastered",filter(user,level,"","","MASTERED").size());out.put("due",filter(user,level,"","","REVIEW").size());return out;}
}
