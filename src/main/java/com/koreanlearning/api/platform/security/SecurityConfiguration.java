package com.koreanlearning.api.platform.security;

import org.springframework.context.annotation.Bean;
import jakarta.servlet.DispatcherType;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.context.SecurityContextHolderFilter;
import com.koreanlearning.api.features.account.api.AccountAccess;
import com.koreanlearning.api.shared.api.ApiError;
import jakarta.servlet.http.HttpServletResponse;
import tools.jackson.databind.ObjectMapper;

@Configuration
public class SecurityConfiguration {
    private final AccountSessionFilter accountSessions;
    private final ObjectMapper json;
    public SecurityConfiguration(AccountAccess accounts, ObjectMapper json) {
        this.accountSessions = new AccountSessionFilter(accounts);
        this.json = json;
    }

    private void securityError(HttpServletResponse response, HttpStatus status) throws java.io.IOException {
        response.setStatus(status.value());
        response.setContentType("application/json");
        response.setHeader("Cache-Control", "no-store");
        json.writeValue(response.getOutputStream(), new ApiError(status.name(),
                status == HttpStatus.UNAUTHORIZED ? "Authentication required" : "Access denied or invalid CSRF token"));
    }
    @Bean
    @Order(1)
    SecurityFilterChain learningCatalogSecurity(HttpSecurity http) throws Exception {
        String base = "/api/v1/learning-catalog";
        return http.addFilterAfter(accountSessions, SecurityContextHolderFilter.class)
                .securityMatcher(base + "/**", "/api/v1/hangul", "/api/v1/hangul/**", "/api/v1/video/lessons", "/api/v1/video/lessons/**", "/api/v1/topik/tests", "/api/v1/topik/tests/**")
                .authorizeHttpRequests(requests -> requests
                        .requestMatchers(HttpMethod.GET, base + "/session", base + "/published/*").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/v1/hangul", "/api/v1/video/lessons", "/api/v1/topik/tests").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/v1/topik/tests/*/result").permitAll()
                        .requestMatchers(HttpMethod.POST, base + "/published/topik/*/result").permitAll()
                        .anyRequest().authenticated())
                .exceptionHandling(errors -> errors.authenticationEntryPoint((request,response,error) -> securityError(response,HttpStatus.UNAUTHORIZED))
                        .accessDeniedHandler((request,response,error) -> securityError(response,HttpStatus.FORBIDDEN)))
                .formLogin(form -> form.loginProcessingUrl(base + "/login").permitAll()
                        .successHandler((request, response, user) -> response.setStatus(204))
                        .failureHandler((request, response, error) -> securityError(response,HttpStatus.UNAUTHORIZED)))
                .logout(logout -> logout.logoutUrl(base + "/logout")
                        .logoutSuccessHandler((request, response, user) -> response.setStatus(204)))
                .build();
    }

    @Bean
    @Order(2)
    SecurityFilterChain accountApiSecurity(HttpSecurity http) throws Exception {
        return http.addFilterAfter(accountSessions, SecurityContextHolderFilter.class)
                .securityMatcher("/api/v1/auth/**", "/api/v1/me", "/api/v1/me/**",
                "/api/v1/journal/me/entries", "/api/v1/journal/me/entries/**")
                .authorizeHttpRequests(requests -> requests
                        .requestMatchers(HttpMethod.POST, "/api/v1/auth/register", "/api/v1/auth/login", "/api/v1/auth/google").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/v1/auth/session", "/api/v1/auth/providers", "/api/v1/auth/google/challenge").permitAll()
                        .requestMatchers("/api/v1/journal/me/entries", "/api/v1/journal/me/entries/**").hasRole("LEARNER")
                        .anyRequest().authenticated())
                .exceptionHandling(errors -> errors.authenticationEntryPoint((request,response,error) -> securityError(response,HttpStatus.UNAUTHORIZED))
                        .accessDeniedHandler((request,response,error) -> securityError(response,HttpStatus.FORBIDDEN)))
                .build();
    }

    @Bean
    @Order(3)
    SecurityFilterChain learnerFeatures(HttpSecurity http) throws Exception {
        return http.addFilterAfter(accountSessions, SecurityContextHolderFilter.class)
                .securityMatcher("/api/v1/classroom/me/practice-tests", "/api/v1/classroom/me/practice-tests/**", "/api/v1/progress/me/**", "/api/v1/game-box/sessions", "/api/v1/game-box/sessions/**", "/api/v1/writing/recognition/**", "/api/v1/reading/passages", "/api/v1/reading/passages/**", "/api/v1/topik/sessions", "/api/v1/topik/sessions/**", "/api/v1/reading/grammar-topics", "/api/v1/reading/grammar-topics/**", "/api/v1/reading/me/grammar-summary", "/api/v1/reading/me/grammar-topics/**", "/api/v1/pronunciation/**", "/api/v1/study-room/**", "/api/v1/journal/**", "/api/v1/achievements/**")
                .authorizeHttpRequests(requests -> requests.anyRequest().hasRole("LEARNER"))
                .exceptionHandling(errors -> errors.authenticationEntryPoint((request,response,error) -> securityError(response,HttpStatus.UNAUTHORIZED))
                        .accessDeniedHandler((request,response,error) -> securityError(response,HttpStatus.FORBIDDEN)))
                .build();
    }

    @Bean
    @Order(4)
    SecurityFilterChain administratorAccounts(HttpSecurity http) throws Exception {
        return http.addFilterAfter(accountSessions, SecurityContextHolderFilter.class)
                .securityMatcher("/api/v1/admin/accounts", "/api/v1/admin/accounts/**")
                .authorizeHttpRequests(requests -> requests.anyRequest().hasRole("ADMIN"))
                .exceptionHandling(errors -> errors.authenticationEntryPoint((request,response,error) -> securityError(response,HttpStatus.UNAUTHORIZED))
                        .accessDeniedHandler((request,response,error) -> securityError(response,HttpStatus.FORBIDDEN)))
                .build();
    }

    @Bean
    @Order(5)
    SecurityFilterChain contentManagementSecurity(HttpSecurity http) throws Exception {
        return http.addFilterAfter(accountSessions, SecurityContextHolderFilter.class)
                .securityMatcher("/api/v1/management/catalogs", "/api/v1/management/catalogs/**", "/api/v1/management/rewards", "/api/v1/management/rewards/**")
                .authorizeHttpRequests(requests -> requests.anyRequest().hasAnyRole("MANAGER", "ADMIN"))
                .exceptionHandling(errors -> errors.authenticationEntryPoint((request,response,error) -> securityError(response,HttpStatus.UNAUTHORIZED))
                        .accessDeniedHandler((request,response,error) -> securityError(response,HttpStatus.FORBIDDEN)))
                .build();
    }

    @Bean
    @Order(6)
    SecurityFilterChain publicResourceSecurity(HttpSecurity http) throws Exception {
        return http.addFilterAfter(accountSessions, SecurityContextHolderFilter.class)
                .securityMatcher("/api/v1/resources/**", "/api/v1/blog/**", "/api/v1/tutors", "/api/v1/tutors/**")
                .authorizeHttpRequests(requests -> requests
                        .requestMatchers(HttpMethod.GET, "/api/v1/resources/library", "/api/v1/resources/books",
                                "/api/v1/resources/podcasts", "/api/v1/blog/articles", "/api/v1/blog/articles/*",
                                "/api/v1/blog/articles/*/comments",
                                "/api/v1/tutors", "/api/v1/tutors/filters", "/api/v1/tutors/*", "/api/v1/tutors/*/class").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/v1/blog/articles/*/comments").hasRole("LEARNER")
                        .requestMatchers(HttpMethod.POST, "/api/v1/blog/articles/*/comments/*/like").hasRole("LEARNER")
                        .requestMatchers(HttpMethod.DELETE, "/api/v1/blog/articles/*/comments/*/like").hasRole("LEARNER")
                        .requestMatchers(HttpMethod.DELETE, "/api/v1/blog/articles/*/comments/*").hasAnyRole("MANAGER", "ADMIN")
                        .anyRequest().denyAll())
                .exceptionHandling(errors -> errors.authenticationEntryPoint((request,response,error) -> securityError(response,HttpStatus.UNAUTHORIZED))
                        .accessDeniedHandler((request,response,error) -> securityError(response,HttpStatus.FORBIDDEN)))
                .build();
    }

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http.addFilterAfter(accountSessions, SecurityContextHolderFilter.class)
                .exceptionHandling(errors -> errors.authenticationEntryPoint((request,response,error) -> securityError(response,HttpStatus.UNAUTHORIZED))
                        .accessDeniedHandler((request,response,error) -> securityError(response,HttpStatus.FORBIDDEN)))
                .authorizeHttpRequests(requests -> requests
                        .requestMatchers(HttpMethod.GET, "/api/health").permitAll()
                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/v1/community/*").permitAll()
                        .requestMatchers(HttpMethod.GET, "/swagger-ui.html", "/swagger-ui/**",
                                "/v3/api-docs/swagger-config", "/docs/openapi.json").permitAll()
                        .anyRequest().authenticated())
                .formLogin(Customizer.withDefaults())
                .httpBasic(Customizer.withDefaults())
                .build();
    }
}
