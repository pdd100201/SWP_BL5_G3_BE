package com.koreanlearning.api.features.studycollection.controller;
import com.koreanlearning.api.features.studycollection.service.StudyRoomService;
import static com.koreanlearning.api.shared.api.ApiData.owner;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import tools.jackson.databind.JsonNode;
@RestController @RequestMapping("/api/v1/study-room")
public class StudyRoomController {
 private final StudyRoomService service;
 public StudyRoomController(StudyRoomService service){this.service=service;}
 // Goc hoc > Ban hoc: Nhan nhom bai va tham so phan trang, chuyen cho dich vu Goc hoc.
 @GetMapping("/collections") public JsonNode collections(Authentication a,@RequestParam(defaultValue="")String section,@RequestParam(defaultValue="0")int page,@RequestParam(defaultValue="20")int size){return service.collections(owner(a),section,page,size);}
 // Goc hoc > Mo bai: Lay mot trang bai hoc thuoc bo da chon trong Goc hoc.
 @GetMapping("/collections/{code}/lessons") public JsonNode lessons(Authentication a,@PathVariable String code,@RequestParam(defaultValue="0")int page,@RequestParam(defaultValue="20")int size){return service.lessons(owner(a),code,page,size);}
 // Tra thong tin mot bo bai theo ma va tien do cua hoc vien.
 @GetMapping("/collections/{code}") public JsonNode collection(Authentication a,@PathVariable String code){return service.collection(owner(a),code);}
}
