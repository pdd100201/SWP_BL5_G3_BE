package com.koreanlearning.api.features.authentication.service;
import org.springframework.context.annotation.Primary;
import com.koreanlearning.api.features.account.api.AccountAccess;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;
@Service @Primary
public class DatabaseUserDetails implements UserDetailsService {
 private final AccountAccess accounts;
 public DatabaseUserDetails(AccountAccess accounts) { this.accounts=accounts; }
 @Override public UserDetails loadUserByUsername(String email) { return accounts.credentials(email); }
}
