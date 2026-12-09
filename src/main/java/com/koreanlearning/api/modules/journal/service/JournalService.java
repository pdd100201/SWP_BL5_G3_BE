package com.koreanlearning.api.modules.journal.service;
import java.util.List;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.node.ObjectNode;
public interface JournalService {
    void delete(String user, String id);
    ObjectNode entries(String user,String q,int page,int size);
    JsonNode get(String user,String id);
    JsonNode save(String user,String id,JsonNode input,boolean create);
    ObjectNode collectibles(String user,String type,int page,int size);
}
