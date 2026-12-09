package com.koreanlearning.api.modules.pronunciation.controller;
import com.koreanlearning.api.modules.pronunciation.service.PronunciationService;
import static com.koreanlearning.api.common.persistence.ApiData.owner;
import java.util.List;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import tools.jackson.databind.JsonNode;
@RestController @RequestMapping("/api/v1/pronunciation")
public class PronunciationController{
 private final PronunciationService service;
 public PronunciationController(PronunciationService service){this.service=service;}
 @GetMapping("/stages") public JsonNode stages(Authentication a,@RequestParam(defaultValue="0")int page,@RequestParam(defaultValue="20")int size){return service.stages(owner(a),page,size);}
 @GetMapping("/sounds") public List<JsonNode> sounds(Authentication a,@RequestParam(defaultValue="")String group){owner(a);return service.sounds(group);}
 @GetMapping("/stages/{code}/lessons") public JsonNode lessons(Authentication a,@PathVariable String code,@RequestParam(defaultValue="0")int page,@RequestParam(defaultValue="20")int size){owner(a);return service.lessons(code,page,size);}
 @GetMapping("/lessons/{code}") public JsonNode lesson(Authentication a,@PathVariable String code){owner(a);return service.lesson(code);}
 @PostMapping("/sessions") @ResponseStatus(org.springframework.http.HttpStatus.CREATED) public JsonNode start(Authentication a,@RequestBody JsonNode body){return service.start(owner(a),body);}
 @GetMapping("/sessions/{sessionId}") public JsonNode get(Authentication a,@PathVariable String sessionId){return service.get(owner(a),sessionId);}
 @PutMapping("/sessions/{sessionId}/submission") public JsonNode submit(Authentication a,@PathVariable String sessionId,@RequestBody JsonNode body){return service.submit(owner(a),sessionId,body);}
}
