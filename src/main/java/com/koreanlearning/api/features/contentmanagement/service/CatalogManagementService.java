package com.koreanlearning.api.features.contentmanagement.service;

import com.koreanlearning.api.features.contentmanagement.dto.CatalogManagementDto.*;
import java.util.List;

public interface CatalogManagementService {
    List<Summary> overview();
    Page list(String kind, String status, String query, int page, int size);
    Detail detail(String kind, String id);
    Detail create(String kind, CreateDraft request);
    Detail revise(String kind, String id, SaveDraft request);
    Detail publish(String kind, String id, Version request);
    Detail unpublish(String kind, String id, Version request);
    Detail delete(String kind, String id, Version request);
}
