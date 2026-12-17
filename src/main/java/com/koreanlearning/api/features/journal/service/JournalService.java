package com.koreanlearning.api.features.journal.service;
import java.util.List;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.node.ObjectNode;
public interface JournalService {
    ObjectNode daily(String user, String date);
    ObjectNode week(String user, String start);
    void delete(String user, String id);
    ObjectNode entries(String user,String q,String month,String mood,int page,int size);
    JsonNode get(String user,String id);
    JsonNode save(String user,String id,JsonNode input,boolean create);
}
