package com.koreanlearning.api.features.authentication.service;

import com.koreanlearning.api.features.authentication.dto.*;
import jakarta.servlet.http.HttpServletRequest;

public interface GoogleSignInService {
    boolean enabled();
    GoogleChallengeResponse challenge(HttpServletRequest request);
    GoogleIdentity verify(String credential, HttpServletRequest request);
}
