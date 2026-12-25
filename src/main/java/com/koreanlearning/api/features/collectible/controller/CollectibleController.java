package com.koreanlearning.api.features.collectible.controller;
import com.koreanlearning.api.features.collectible.api.CollectibleAccess;
import static com.koreanlearning.api.shared.api.ApiData.owner;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import tools.jackson.databind.JsonNode;
@RestController
@RequestMapping("/api/v1/journal/me")
public class CollectibleController {
 private final CollectibleAccess service;
 public CollectibleController(CollectibleAccess service) { this.service=service; }
 // Hai tab dung chung dich vu, chi khac loai phan thuong truyen vao.
 // Nhat ky > Buu thiep: lay danh sach theo tai khoan dang nhap va trang.
 @GetMapping("/postcards") public JsonNode postcards(Authentication a,@RequestParam(defaultValue="0")int page,@RequestParam(defaultValue="20")int size){return service.collectibles(owner(a),"postcard",page,size);}
 // Tab sticker dung chung phan trang voi buu thiep nhung chi truy van loai sticker.
 // Nhat ky > Sticker: chuyen loai sticker cho dich vu kiem tra mo khoa.
 @GetMapping("/stickers") public JsonNode stickers(Authentication a,@RequestParam(defaultValue="0")int page,@RequestParam(defaultValue="20")int size){return service.collectibles(owner(a),"sticker",page,size);}
}
