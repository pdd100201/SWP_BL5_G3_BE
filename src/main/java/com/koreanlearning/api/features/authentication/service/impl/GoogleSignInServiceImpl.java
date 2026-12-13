package com.koreanlearning.api.features.authentication.service.impl;

import com.koreanlearning.api.features.authentication.dto.*;
import com.koreanlearning.api.features.authentication.service.GoogleSignInService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import java.io.Serializable;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.Locale;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.core.*;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.util.WebUtils;

@Service
public class GoogleSignInServiceImpl implements GoogleSignInService {
    private static final String CHALLENGE = GoogleSignInServiceImpl.class.getName() + ".challenge";
    private static final int LIFETIME_SECONDS = 300;
    private final SecureRandom random = new SecureRandom();
    private final String clientId;
    private final JwtDecoder decoder;

    public GoogleSignInServiceImpl(@Value("${dami.auth.google-client-id:}") String clientId) {
        this.clientId = clientId.strip();
        NimbusJwtDecoder google = NimbusJwtDecoder.withJwkSetUri("https://www.googleapis.com/oauth2/v3/certs").build();
        google.setJwtValidator(new DelegatingOAuth2TokenValidator<>(JwtValidators.createDefault(), token -> {
            Instant now = Instant.now();
            String issuer = token.getClaimAsString("iss");
            boolean valid = ("https://accounts.google.com".equals(issuer) || "accounts.google.com".equals(issuer))
                    && token.getAudience() != null && token.getAudience().contains(this.clientId)
                    && (token.getClaimAsString("azp") == null || this.clientId.equals(token.getClaimAsString("azp")))
                    && token.getIssuedAt() != null && !token.getIssuedAt().isAfter(now.plusSeconds(60))
                    && token.getExpiresAt() != null && token.getExpiresAt().isAfter(now)
                    && token.getExpiresAt().isAfter(token.getIssuedAt());
            return valid ? OAuth2TokenValidatorResult.success()
                    : OAuth2TokenValidatorResult.failure(new OAuth2Error("invalid_token"));
        }));
        this.decoder = google;
    }

    @Override
    public boolean enabled() { return !clientId.isBlank(); }

    @Override
    public GoogleChallengeResponse challenge(HttpServletRequest request) {
        requireEnabled();
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        String nonce = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        HttpSession session = request.getSession(true);
        synchronized (WebUtils.getSessionMutex(session)) {
            session.setAttribute(CHALLENGE, new Challenge(nonce, Instant.now().plusSeconds(LIFETIME_SECONDS)));
        }
        return new GoogleChallengeResponse(clientId, nonce, LIFETIME_SECONDS);
    }

    @Override
    public GoogleIdentity verify(String credential, HttpServletRequest request) {
        requireEnabled();
        HttpSession session = request.getSession(false);
        if (session == null || !(session.getAttribute(CHALLENGE) instanceof Challenge)) throw invalidToken();
        Jwt token;
        try {
            token = decoder.decode(credential);
        } catch (JwtException | IllegalArgumentException error) {
            throw invalidToken();
        }
        synchronized (WebUtils.getSessionMutex(session)) {
            Object value = session.getAttribute(CHALLENGE);
            session.removeAttribute(CHALLENGE);
            if (!(value instanceof Challenge challenge) || !challenge.expiresAt().isAfter(Instant.now())
                    || !challenge.nonce().equals(token.getClaimAsString("nonce"))) throw invalidToken();
        }
        String subject = token.getSubject();
        String email = token.getClaimAsString("email");
        if (!Boolean.TRUE.equals(token.getClaimAsBoolean("email_verified")) || subject == null
                || !subject.matches("[A-Za-z0-9_-]{1,255}") || email == null || email.length() > 254
                || !email.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+")) throw invalidToken();
        String name = token.getClaimAsString("name");
        if (name == null || name.isBlank()) name = "Learner";
        name = name.strip();
        if (name.codePointCount(0, name.length()) > 100) name = name.substring(0, name.offsetByCodePoints(0, 100));
        return new GoogleIdentity(subject, email.toLowerCase(Locale.ROOT), name);
    }

    private void requireEnabled() {
        if (!enabled()) throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Google sign-in is not configured");
    }

    private ResponseStatusException invalidToken() {
        return new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid Google credential or expired challenge");
    }

    private record Challenge(String nonce, Instant expiresAt) implements Serializable {}
}
