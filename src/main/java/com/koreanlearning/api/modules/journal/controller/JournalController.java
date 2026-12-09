package com.koreanlearning.api.modules.journal.controller;
import com.koreanlearning.api.modules.journal.service.JournalService;
import static com.koreanlearning.api.common.persistence.ApiData.owner;
import java.util.UUID;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import tools.jackson.databind.JsonNode;
@RestController
@RequestMapping("/api/v1/journal/me")
public class JournalController {
 private final JournalService service;
 public JournalController(JournalService service){this.service=service;}
 @GetMapping("/entries") public JsonNode entries(Authentication a,@RequestParam(defaultValue="")String q,@RequestParam(defaultValue="0")int page,@RequestParam(defaultValue="20")int size){return service.entries(owner(a),q,page,size);}
 @PostMapping("/entries") @ResponseStatus(org.springframework.http.HttpStatus.CREATED) public JsonNode create(Authentication a,@RequestBody JsonNode body){return service.save(owner(a),UUID.randomUUID().toString(),body,true);}
 @GetMapping("/entries/{entryId}") public JsonNode get(Authentication a,@PathVariable String entryId){return service.get(owner(a),entryId);}
 @PutMapping("/entries/{entryId}") public JsonNode update(Authentication a,@PathVariable String entryId,@RequestBody JsonNode body){return service.save(owner(a),entryId,body,false);}
 @DeleteMapping("/entries/{entryId}") @ResponseStatus(org.springframework.http.HttpStatus.NO_CONTENT) public void delete(Authentication a,@PathVariable String entryId){service.delete(owner(a),entryId);}
 @GetMapping("/postcards") public JsonNode postcards(Authentication a,@RequestParam(defaultValue="0")int page,@RequestParam(defaultValue="20")int size){return service.collectibles(owner(a),"postcard",page,size);}
 @GetMapping("/stickers") public JsonNode stickers(Authentication a,@RequestParam(defaultValue="0")int page,@RequestParam(defaultValue="20")int size){return service.collectibles(owner(a),"sticker",page,size);}
}
