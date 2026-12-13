package com.koreanlearning.api.features.studycollection.service;
import java.util.List;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.node.ObjectNode;
public interface StudyRoomService {
    JsonNode collections(String user,String section,int page,int size);
    JsonNode lessons(String user,String code,int page,int size);
    JsonNode collection(String user,String code);
}
