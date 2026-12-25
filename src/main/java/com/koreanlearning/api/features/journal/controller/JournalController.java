package com.koreanlearning.api.features.journal.controller;
import com.koreanlearning.api.features.journal.service.JournalService;
import static com.koreanlearning.api.shared.api.ApiData.owner;
import java.util.UUID;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import tools.jackson.databind.JsonNode;
@RestController
@RequestMapping("/api/v1/journal/me")
public class JournalController {
 private final JournalService service;
 public JournalController(JournalService service){this.service=service;}
 // Nhat ky ngay > Hoat dong trong ngay: Lay chu tai khoan tu phien dang nhap. Tham so date chon ngay can thong ke.
 @GetMapping("/daily") public JsonNode daily(Authentication a,@RequestParam String date){return service.daily(owner(a),date);}
 // Dung cung chu tai khoan de thong ke bay ngay tu moc start.
 @GetMapping("/week") public JsonNode week(Authentication a,@RequestParam String start){return service.week(owner(a),start);}
 // Ghi chu tay > Tim kiem nhat ky / Loc theo thang / Loc theo cam xuc: Danh sach, tim kiem va loc deu dung chung API nay.
 @GetMapping("/entries") public JsonNode entries(Authentication a,@RequestParam(defaultValue="")String q,@RequestParam(defaultValue="")String month,@RequestParam(defaultValue="")String mood,@RequestParam(defaultValue="0")int page,@RequestParam(defaultValue="20")int size){return service.entries(owner(a),q,month,mood,page,size);}
 // Tao nhat ky moi > Luu nhat ky: Tao ma UUID o may chu. Co true chon nhanh them moi trong ham save.
 @PostMapping("/entries") @ResponseStatus(org.springframework.http.HttpStatus.CREATED) public JsonNode create(Authentication a,@RequestBody JsonNode body){return service.save(owner(a),UUID.randomUUID().toString(),body,true);}
 // API doc mot ghi chu theo ma. Form sua co the dung du lieu danh sach da tai.
 @GetMapping("/entries/{entryId}") public JsonNode get(Authentication a,@PathVariable String entryId){return service.get(owner(a),entryId);}
 // Chinh sua nhat ky > Luu thay doi: Giu ma tren duong dan va truyen false de cap nhat ghi chu da co.
 @PutMapping("/entries/{entryId}") public JsonNode update(Authentication a,@PathVariable String entryId,@RequestBody JsonNode body){return service.save(owner(a),entryId,body,false);}
 // Xoa bai nhat ky nay?: Tra 204 khi xoa thanh cong, khong gui lai noi dung ghi chu.
 @DeleteMapping("/entries/{entryId}") @ResponseStatus(org.springframework.http.HttpStatus.NO_CONTENT) public void delete(Authentication a,@PathVariable String entryId){service.delete(owner(a),entryId);}

}
