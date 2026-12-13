package com.koreanlearning.api.features.tutor.service.impl;

import com.koreanlearning.api.features.tutor.dto.*;
import com.koreanlearning.api.features.tutor.repository.TutorRepository;
import com.koreanlearning.api.features.tutor.service.TutorService;
import com.koreanlearning.api.shared.api.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class TutorServiceImpl implements TutorService {
    private final TutorRepository repository;
    public TutorServiceImpl(TutorRepository repository) { this.repository = repository; }

    @Override
    public CatalogPage<TutorResponse> tutors(String keyword, String location, String subject, int page, int size) {
        CatalogQuery query = new CatalogQuery(keyword, page, size);
        return CatalogPage.from(repository.tutors(query, CatalogQuery.text(location, 80),
                CatalogQuery.text(subject, 80)), query);
    }

    @Override
    public TutorResponse tutor(String code) {
        return repository.tutor(CatalogQuery.code(code))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Tutor not found"));
    }

    @Override
    public TutorClassResponse tutorClass(String code) {
        TutorResponse tutor = tutor(code);
        return new TutorClassResponse(tutor.id(), tutor.lesson(), tutor.description(), tutor.format());
    }

    @Override
    public TutorFiltersResponse filters() { return repository.filters(); }
}
