package com.koreanlearning.api.features.tutor.service;

import com.koreanlearning.api.features.tutor.dto.*;
import com.koreanlearning.api.shared.api.CatalogPage;

public interface TutorService {
    CatalogPage<TutorResponse> tutors(String keyword, String location, String subject, int page, int size);
    TutorResponse tutor(String code);
    TutorClassResponse tutorClass(String code);
    TutorFiltersResponse filters();
}
