package com.koreanlearning.api.features.journal.service;
import java.util.List;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.node.ObjectNode;
public interface JournalService {
    void delete(String user, String id);
    ObjectNode entries(String user,String q,String month,String mood,int page,int size);
    JsonNode get(String user,String id);
    JsonNode save(String user,String id,JsonNode input,boolean create);
}
