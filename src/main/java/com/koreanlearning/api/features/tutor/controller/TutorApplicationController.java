package com.koreanlearning.api.features.tutor.controller;

import com.koreanlearning.api.features.tutor.repository.TutorApplicationRepository;
import java.util.List;
import java.nio.charset.StandardCharsets;
import java.io.IOException;
import jakarta.transaction.Transactional;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.ContentDisposition;
import org.springframework.web.multipart.MultipartFile;
import tools.jackson.databind.ObjectMapper;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.JsonNode;

@RestController
@RequestMapping("/api/v1/tutor-applications")
public class TutorApplicationController {
    private final TutorApplicationRepository repository;
    private final ObjectMapper json;
    public TutorApplicationController(TutorApplicationRepository repository, ObjectMapper json) { this.repository = repository; this.json = json; }

    @PostMapping(value = "/with-certificate", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public JsonNode createWithCertificate(Authentication user, @RequestPart("application") String application,
            @RequestPart("file") MultipartFile file) {
        requireLearner(user);
        var certificate = certificateFile(file);
        JsonNode input;
        try { input = json.readTree(application); }
        catch (Exception error) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Hồ sơ không hợp lệ"); }
        JsonNode result = create(user, input);
        repository.saveCertificate(result.path("id").asLong(), certificate);
        return repository.mine(user.getName()).get(0);
    }

    @GetMapping("/management/{id}/certificate")
    public ResponseEntity<byte[]> certificate(Authentication user, @PathVariable long id) {
        requireStaff(user);
        var file = repository.certificate(id);
        return ResponseEntity.ok().contentType(MediaType.parseMediaType(file.type()))
            .header("Content-Disposition", ContentDisposition.attachment().filename(file.name(), StandardCharsets.UTF_8).build().toString())
            .header("Cache-Control", "no-store").header("X-Content-Type-Options", "nosniff").body(file.data());
    }

    static TutorApplicationRepository.Certificate certificateFile(MultipartFile file) {
        if (file.isEmpty() || file.getSize() > 5 * 1024 * 1024)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Chứng chỉ phải có dung lượng tối đa 5MB");
        byte[] bytes;
        try { bytes = file.getBytes(); }
        catch (IOException error) { throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Không đọc được file"); }
        String type = bytes.length >= 8 && bytes[0] == (byte) 0x89 && bytes[1] == 'P' && bytes[2] == 'N' && bytes[3] == 'G' && bytes[4] == 13 && bytes[5] == 10 && bytes[6] == 26 && bytes[7] == 10 ? "image/png"
            : bytes.length >= 3 && bytes[0] == (byte) 0xff && bytes[1] == (byte) 0xd8 && bytes[2] == (byte) 0xff ? "image/jpeg" : "";
        if (type.isEmpty()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Chỉ hỗ trợ ảnh PNG hoặc JPEG");
        String name = file.getOriginalFilename() == null ? "certificate" : file.getOriginalFilename().replaceAll("[\\p{Cntrl}/\\\\]", "_");
        return new TutorApplicationRepository.Certificate(name.substring(0, Math.min(name.length(), 255)), type, bytes);
    }

    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public JsonNode create(Authentication user, @RequestBody JsonNode input) {
        requireLearner(user);
        validatePhone(input);
        if (repository.existsFor(user.getName())) throw new ResponseStatusException(HttpStatus.CONFLICT, "Tài khoản đang có đơn chờ duyệt hoặc đã được duyệt");
        return repository.create(user.getName(), input);
    }

    @GetMapping("/mine")
    public List<JsonNode> mine(Authentication user) { requireLearner(user); return repository.mine(user.getName()); }

    @GetMapping("/management")
    public List<JsonNode> all(Authentication user) { requireStaff(user); return repository.all(); }

    @PutMapping("/management/{id}/approve")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void approve(Authentication user, @PathVariable long id) { requireStaff(user); repository.review(id, user.getName(), "APPROVED", ""); }

    @PutMapping("/management/{id}/reject")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void reject(Authentication user, @PathVariable long id, @RequestBody(required = false) JsonNode input) { requireStaff(user); repository.review(id, user.getName(), "REJECTED", input == null ? "" : input.path("note").asString("")); }

    @DeleteMapping("/management/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(Authentication user, @PathVariable long id) { requireStaff(user); repository.delete(id); }

    @PutMapping("/management/{id}")
    public JsonNode update(Authentication user, @PathVariable long id, @RequestBody JsonNode input) { requireStaff(user); validatePhone(input); repository.update(id, input); return repository.all().stream().filter(item -> item.path("id").asLong() == id).findFirst().orElseThrow(); }

    private void validatePhone(JsonNode input) {
        String phone = input.path("phone").asText("").trim();
        if (!phone.isEmpty() && !phone.matches("0[0-9 ]{8,19}")) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Số điện thoại không hợp lệ");
    }

    private void requireLearner(Authentication user) { if (user == null || user.getAuthorities().stream().noneMatch(a -> a.getAuthority().equals("ROLE_LEARNER"))) throw new ResponseStatusException(HttpStatus.FORBIDDEN); }
    private void requireStaff(Authentication user) { if (user == null || user.getAuthorities().stream().noneMatch(a -> a.getAuthority().equals("ROLE_MANAGER") || a.getAuthority().equals("ROLE_ADMIN"))) throw new ResponseStatusException(HttpStatus.FORBIDDEN); }
}
