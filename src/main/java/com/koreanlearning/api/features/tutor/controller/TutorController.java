package com.koreanlearning.api.features.tutor.controller;

import com.koreanlearning.api.features.tutor.dto.*;
import com.koreanlearning.api.features.tutor.service.TutorService;
import com.koreanlearning.api.shared.api.CatalogPage;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/tutors")
public class TutorController {
    private final TutorService service;
    public TutorController(TutorService service) { this.service = service; }

    @GetMapping
    public CatalogPage<TutorResponse> tutors(@RequestParam(defaultValue = "") String q,
            @RequestParam(defaultValue = "") String location, @RequestParam(defaultValue = "") String subject,
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return service.tutors(q, location, subject, page, size);
    }

    @GetMapping("/filters")
    public TutorFiltersResponse filters() { return service.filters(); }

    @GetMapping("/{code}")
    public TutorResponse tutor(@PathVariable String code) { return service.tutor(code); }

    @GetMapping("/{code}/class")
    public TutorClassResponse tutorClass(@PathVariable String code) { return service.tutorClass(code); }
}
