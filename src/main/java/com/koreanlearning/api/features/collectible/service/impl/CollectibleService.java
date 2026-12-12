package com.koreanlearning.api.features.collectible.service.impl;
import com.koreanlearning.api.features.collectible.api.CollectibleAccess;
import com.koreanlearning.api.features.collectible.repository.CollectibleRepository;
import com.koreanlearning.api.shared.api.ApiData;
import org.springframework.stereotype.Service;
import tools.jackson.databind.*;
import tools.jackson.databind.node.ObjectNode;
@Service
public class CollectibleService implements CollectibleAccess {
 private final CollectibleRepository store;
 private final ObjectMapper json;
 public CollectibleService(CollectibleRepository store, ObjectMapper json) { this.store=store; this.json=json; }
 public ObjectNode collectibles(String user,String type,int page,int size){return ApiData.page(json,store.resources(type).stream().map(n->{ObjectNode out=(ObjectNode)n.deepCopy();out.put("unlocked",store.find(user,type.equals("achievement-badge") ? "earned-badge" : type,n.path("code").asString()).isPresent());out.put("current",0);return (JsonNode)out;}).toList(),page,size);}
}
