package com.koreanlearning.api.common.persistence;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.*;
import tools.jackson.databind.node.ObjectNode;
public final class ApiData{
 private ApiData(){}
 public static String owner(Authentication a){if(a==null||!a.isAuthenticated()||a.getAuthorities().stream().noneMatch(r->r.getAuthority().equals("ROLE_LEARNER")))throw new ResponseStatusException(HttpStatus.FORBIDDEN);return a.getName();}
 public static String text(JsonNode n,String key,int max){JsonNode v=n.path(key);if(!v.isString()||v.asString().isBlank()||v.asString().length()>max)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid "+key);return v.asString();}
 public static ObjectNode page(ObjectMapper j,List<JsonNode> items,int page,int size){if(page<0||size<1||size>100)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid pagination");long offset=(long)page*size;ObjectNode out=j.createObjectNode();out.set("items",j.valueToTree(items.stream().skip(offset).limit(size).toList()));out.put("page",page);out.put("size",size);out.put("hasNext",offset+size<items.size());return out;}
}
