package com.koreanlearning.api.modules.journal.service.impl;
import com.koreanlearning.api.modules.journal.service.JournalService;
import com.koreanlearning.api.common.persistence.*;
import java.time.*;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.*;
import tools.jackson.databind.node.ObjectNode;
@Service
public class JournalServiceImpl implements JournalService {
 private final LearningStore store;private final ObjectMapper json;
 public JournalServiceImpl(LearningStore store,ObjectMapper json){this.store=store;this.json=json;}
 public ObjectNode entries(String user,String q,int page,int size){if(q.length()>200)throw new ResponseStatusException(HttpStatus.BAD_REQUEST);return ApiData.page(json,store.documents(user,"journal").stream().filter(n->(n.path("title").asString()+" "+n.path("content").asString()).toLowerCase(Locale.ROOT).contains(q.toLowerCase(Locale.ROOT))).toList(),page,size);}
 public JsonNode get(String user,String id){return store.get(user,"journal",id);}
 @Transactional public JsonNode save(String user,String id,JsonNode input,boolean create){if(!create)get(user,id);String title=ApiData.text(input,"title",150),content=ApiData.text(input,"content",10000),date=ApiData.text(input,"date",10);try{LocalDate.parse(date);}catch(DateTimeException e){throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid date");}ObjectNode out=json.createObjectNode();out.put("id",id);out.put("title",title);out.put("content",content);out.put("date",date);out.put("updatedAt",Instant.now().toString());return store.save(user,"journal",id,out);}
 public void delete(String user,String id){store.delete(user,"journal",id);}
 public ObjectNode collectibles(String user,String type,int page,int size){return ApiData.page(json,store.resources(type).stream().map(n->{ObjectNode out=(ObjectNode)n.deepCopy();out.put("unlocked",store.find(user,type,n.path("code").asString()).isPresent());out.put("current",0);return (JsonNode)out;}).toList(),page,size);}
}
