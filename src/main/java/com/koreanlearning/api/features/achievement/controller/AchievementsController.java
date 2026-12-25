package com.koreanlearning.api.features.achievement.controller;
import com.koreanlearning.api.features.achievement.service.AchievementsService;
import static com.koreanlearning.api.shared.api.ApiData.owner;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import tools.jackson.databind.JsonNode;
@RestController @RequestMapping("/api/v1/achievements/me")
public class AchievementsController{
 private final AchievementsService service;
 public AchievementsController(AchievementsService service){this.service=service;}
 // Hanh trinh > Chuoi ngay hoc: Tra thong ke chuoi ngay, XP va cap do cua chu phien dang nhap.
 @GetMapping("/summary") public JsonNode summary(Authentication a){return service.summary(owner(a));}
 // Lo trinh hoc: Loc cac chang theo cap do neu co va tra ve trang duoc yeu cau.
 @GetMapping("/journey") public JsonNode journey(Authentication a,@RequestParam(required=false)Integer level,@RequestParam(defaultValue="0")int page,@RequestParam(defaultValue="20")int size){return service.journey(owner(a),level,page,size);}
 // Huy hieu thu thap: Lay huy hieu rieng voi hai loai the trong Nhat ky.
 @GetMapping("/badges") public JsonNode badges(Authentication a,@RequestParam(defaultValue="0")int page,@RequestParam(defaultValue="20")int size){return service.badges(owner(a),page,size);}
 // Nhiem vu hom nay / Nhan XP hom nay: GET chi xem nhiem vu. POST claim moi thuc hien nhan thuong.
 @GetMapping("/daily-quest") public JsonNode dailyQuest(Authentication a){return service.dailyQuest(owner(a));}
 @PostMapping("/daily-quest/claim") public JsonNode claimDailyQuest(Authentication a){return service.claimDailyQuest(owner(a));}
}
