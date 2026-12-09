package com.koreanlearning.api.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;

@Configuration
@ConditionalOnProperty(name = "dami.catalog.staff-enabled", havingValue = "true")
public class CatalogStaffConfiguration {
    @Bean
    InMemoryUserDetailsManager catalogStaff(
            @Value("${dami.catalog.manager-email}") String manager,
            @Value("${dami.catalog.manager-password-hash}") String managerHash,
            @Value("${dami.catalog.admin-email}") String admin,
            @Value("${dami.catalog.admin-password-hash}") String adminHash) {
        if (manager.equalsIgnoreCase(admin) || !managerHash.startsWith("{bcrypt}") || !adminHash.startsWith("{bcrypt}")) {
            throw new IllegalArgumentException("Configure distinct catalog staff users with {bcrypt} password hashes");
        }
        UserDetails managerUser = User.withUsername(manager).password(managerHash)
                .roles("MANAGER").build();
        UserDetails adminUser = User.withUsername(admin).password(adminHash).roles("ADMIN").build();
        return new InMemoryUserDetailsManager(managerUser, adminUser);
    }
}
