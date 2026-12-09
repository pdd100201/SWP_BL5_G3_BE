package com.koreanlearning.api.modules.grammar.controller;
import com.koreanlearning.api.modules.grammar.service.GrammarService;
import static com.koreanlearning.api.common.persistence.ApiData.owner;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import tools.jackson.databind.JsonNode;
@RestController
@RequestMapping("/api/v1/reading")
public class GrammarController{
 private final GrammarService service;
 public GrammarController(GrammarService service){this.service=service;}
 @GetMapping("/grammar-topics") public JsonNode list(Authentication a,@RequestParam(required=false)Integer level,@RequestParam(defaultValue="")String category,@RequestParam(defaultValue="")String q,@RequestParam(defaultValue="")String status,@RequestParam(defaultValue="0")int page,@RequestParam(defaultValue="20")int size){return service.list(owner(a),level,category,q,status,page,size);}
 @GetMapping("/grammar-topics/{code}") public JsonNode get(Authentication a,@PathVariable String code){owner(a);return service.get(code);}
 @GetMapping("/me/grammar-summary") public JsonNode summary(Authentication a,@RequestParam(required=false)Integer level){return service.summary(owner(a),level);}
 @PutMapping("/me/grammar-topics/{code}/state") public JsonNode state(Authentication a,@PathVariable String code,@RequestBody JsonNode body){return service.state(owner(a),code,body);}
}
