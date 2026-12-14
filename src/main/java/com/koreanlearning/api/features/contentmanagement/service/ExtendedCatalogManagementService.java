package com.koreanlearning.api.features.contentmanagement.service;

import com.koreanlearning.api.features.contentmanagement.dto.CatalogManagementDto.Summary;
import java.util.List;

/** Management of normalized catalogs with independent staged drafts. */
public interface ExtendedCatalogManagementService extends CatalogManagementService {
    boolean supports(String kind);
    List<Summary> overview();
}
