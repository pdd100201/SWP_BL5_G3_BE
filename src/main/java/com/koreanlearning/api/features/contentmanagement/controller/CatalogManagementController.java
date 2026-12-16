package com.koreanlearning.api.features.contentmanagement.controller;

import com.koreanlearning.api.features.contentmanagement.dto.CatalogManagementDto.*;
import com.koreanlearning.api.features.contentmanagement.service.CatalogManagementService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/management/catalogs")
public class CatalogManagementController {
    private final CatalogManagementService service;
    public CatalogManagementController(CatalogManagementService service) { this.service = service; }

    @GetMapping
    public List<Summary> overview() { return service.overview(); }

    @GetMapping("/{kind}")
    public Page list(@PathVariable String kind, @RequestParam(defaultValue = "ALL") String status,
                     @RequestParam(defaultValue = "") String q, @RequestParam(defaultValue = "0") int page,
                     @RequestParam(defaultValue = "20") int size) { return service.list(kind, status, q, page, size); }

    @GetMapping("/{kind}/{id}")
    public Detail detail(@PathVariable String kind, @PathVariable String id) { return service.detail(kind, id); }

    @PostMapping("/{kind}") @ResponseStatus(HttpStatus.CREATED)
    public Detail create(@PathVariable String kind, @Valid @RequestBody CreateDraft request) { return service.create(kind, request); }

    @PutMapping("/{kind}/{id}/draft")
    public Detail revise(@PathVariable String kind, @PathVariable String id, @Valid @RequestBody SaveDraft request) { return service.revise(kind, id, request); }

    @PostMapping("/{kind}/{id}/publication")
    public Detail publish(@PathVariable String kind, @PathVariable String id, @Valid @RequestBody Version request) { return service.publish(kind, id, request); }

    @PostMapping("/{kind}/{id}/unpublication")
    public Detail unpublish(@PathVariable String kind, @PathVariable String id, @Valid @RequestBody Version request) { return service.unpublish(kind, id, request); }

    @DeleteMapping("/{kind}/{id}")
    public Detail delete(@PathVariable String kind, @PathVariable String id, @Valid @RequestBody Version request) { return service.delete(kind, id, request); }
}
