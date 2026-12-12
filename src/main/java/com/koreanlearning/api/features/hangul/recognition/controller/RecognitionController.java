package com.koreanlearning.api.features.hangul.recognition.controller;
import com.koreanlearning.api.features.hangul.recognition.service.RecognitionService;
import static com.koreanlearning.api.shared.api.ApiData.owner;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import tools.jackson.databind.JsonNode;
@RestController
@RequestMapping("/api/v1/writing/recognition")
public class RecognitionController{
 private final RecognitionService service;
 public RecognitionController(RecognitionService service){this.service=service;}
 @GetMapping("/config") public JsonNode config(Authentication a){owner(a);return service.config();}
 @PostMapping("/sessions") @ResponseStatus(org.springframework.http.HttpStatus.CREATED) public JsonNode start(Authentication a,@RequestBody JsonNode body){return service.start(owner(a),body);}
 @GetMapping("/sessions/{sessionId}") public JsonNode get(Authentication a,@PathVariable String sessionId){return service.get(owner(a),sessionId);}
 @PutMapping("/sessions/{sessionId}/submission") public JsonNode submit(Authentication a,@PathVariable String sessionId,@RequestBody JsonNode body){return service.submit(owner(a),sessionId,body);}
 @GetMapping("/sessions/{sessionId}/result") public JsonNode result(Authentication a,@PathVariable String sessionId){return service.result(owner(a),sessionId);}
}
