package com.koreanlearning.api.features.authentication.service.impl;

import com.koreanlearning.api.features.account.service.AccountService;
import com.koreanlearning.api.features.authentication.dto.LoginRequest;
import com.koreanlearning.api.features.authentication.dto.AuthSessionResponse;
import com.koreanlearning.api.features.authentication.dto.GoogleLoginRequest;
import com.koreanlearning.api.features.authentication.service.GoogleSignInService;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.web.csrf.CsrfToken;
import com.koreanlearning.api.features.authentication.service.AuthService;
import com.koreanlearning.api.features.authentication.service.DatabaseUserDetails;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.web.authentication.logout.CookieClearingLogoutHandler;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.security.web.authentication.session.ChangeSessionIdAuthenticationStrategy;
import org.springframework.security.web.authentication.session.CompositeSessionAuthenticationStrategy;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.csrf.CsrfAuthenticationStrategy;
import org.springframework.security.web.csrf.CsrfLogoutHandler;
import org.springframework.security.web.csrf.HttpSessionCsrfTokenRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.JsonNode;

@Service
public class AuthServiceImpl implements AuthService {
    private final AccountService accounts;
    private final GoogleSignInService google;
    private final AuthenticationManager authentication;
    private final HttpSessionSecurityContextRepository contexts = new HttpSessionSecurityContextRepository();
    private final HttpSessionCsrfTokenRepository csrf = new HttpSessionCsrfTokenRepository();

    public AuthServiceImpl(AccountService accounts, DatabaseUserDetails users, GoogleSignInService google) {
        this.accounts = accounts;
        this.google = google;
        var provider = new DaoAuthenticationProvider(users);
        provider.setPasswordEncoder(PasswordEncoderFactories.createDelegatingPasswordEncoder());
        this.authentication = new ProviderManager(provider);
    }

    @Override
    public AuthSessionResponse session(Authentication user, CsrfToken token) {
        boolean authenticated = user != null && user.isAuthenticated()
                && !(user instanceof AnonymousAuthenticationToken);
        String role = "learner";
        if (authenticated) {
            for (String candidate : List.of("ADMIN", "MANAGER", "LEARNER")) {
                if (user.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_" + candidate))) {
                    role = candidate.toLowerCase(java.util.Locale.ROOT);
                    break;
                }
            }
        }
        return new AuthSessionResponse(role, authenticated,
                role.equals("manager") || role.equals("admin")
                        ? List.of("hangul", "shadowing", "topik") : List.of(),
                token.getHeaderName(), token.getToken());
    }

    @Override
    public JsonNode login(LoginRequest input, HttpServletRequest request, HttpServletResponse response) {
        if (input.password().getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Password is too long");
        }

        Authentication user;
        try {
            user = authentication.authenticate(
                    UsernamePasswordAuthenticationToken.unauthenticated(input.email(), input.password()));
        } catch (AuthenticationException error) {
            // Missing, locked and invalid credentials return the same response.
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials");
        }

        return establishSession(user, request, response);
    }

    @Override
    public JsonNode googleLogin(GoogleLoginRequest input, HttpServletRequest request, HttpServletResponse response) {
        var identity = google.verify(input.credential(), request);
        var details = accounts.googleUser(identity.subject(), identity.email(), identity.displayName(), input.currentPassword());
        var user = UsernamePasswordAuthenticationToken.authenticated(details, null, details.getAuthorities());
        user.eraseCredentials();
        return establishSession(user, request, response);
    }

    private JsonNode establishSession(Authentication user, HttpServletRequest request, HttpServletResponse response) {
        JsonNode profile = accounts.profile(user.getName());
        new CompositeSessionAuthenticationStrategy(List.of(
                new ChangeSessionIdAuthenticationStrategy(),
                new CsrfAuthenticationStrategy(csrf))).onAuthentication(user, request, response);

        var context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(user);
        SecurityContextHolder.setContext(context);
        contexts.saveContext(context, request, response);
        response.setHeader("Cache-Control", "no-store");
        return profile;
    }

    @Override
    public void logout(HttpServletRequest request, HttpServletResponse response) {
        Authentication user = SecurityContextHolder.getContext().getAuthentication();
        new CsrfLogoutHandler(csrf).logout(request, response, user);
        var handler = new SecurityContextLogoutHandler();
        handler.setSecurityContextRepository(contexts);
        handler.logout(request, response, user);
        new CookieClearingLogoutHandler("JSESSIONID").logout(request, response, user);
        response.setHeader("Cache-Control", "no-store");
    }
}
