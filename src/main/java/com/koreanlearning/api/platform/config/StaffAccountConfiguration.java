package com.koreanlearning.api.platform.config;

import com.koreanlearning.api.features.authentication.service.StaffCredentials;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

@Configuration
@ConditionalOnProperty(name = "dami.catalog.staff-enabled", havingValue = "true")
public class StaffAccountConfiguration {
    @Bean
    StaffCredentials catalogStaff(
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
        return new StaffCredentials(List.of(managerUser, adminUser));
    }
}
