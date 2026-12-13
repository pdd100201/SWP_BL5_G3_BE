package com.koreanlearning.api.platform.security;

import com.koreanlearning.api.features.account.api.AccountAccess;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.web.filter.OncePerRequestFilter;

/** Re-check account status and role before every authenticated request. */
final class AccountSessionFilter extends OncePerRequestFilter {
    private final AccountAccess accounts;
    AccountSessionFilter(AccountAccess accounts) { this.accounts = accounts; }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        var context = SecurityContextHolder.getContext();
        var authentication = context.getAuthentication();
        if (authentication != null && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken)) {
            try {
                var current = accounts.credentials(authentication.getName());
                if (!current.isEnabled() || !current.isAccountNonLocked() || !current.isAccountNonExpired()) {
                    new SecurityContextLogoutHandler().logout(request, response, authentication);
                } else if (!java.util.Set.copyOf(current.getAuthorities()).equals(java.util.Set.copyOf(authentication.getAuthorities()))) {
                    var refreshed = UsernamePasswordAuthenticationToken.authenticated(current, null, current.getAuthorities());
                    refreshed.eraseCredentials();
                    context.setAuthentication(refreshed);
                }
            } catch (UsernameNotFoundException error) {
                new SecurityContextLogoutHandler().logout(request, response, authentication);
            }
        }
        chain.doFilter(request, response);
    }
}
