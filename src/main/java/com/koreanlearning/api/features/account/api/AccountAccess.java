package com.koreanlearning.api.features.account.api;

import org.springframework.security.core.userdetails.UserDetails;

public interface AccountAccess {
    long userId(String email);
    String timeZone(String email);
    UserDetails credentials(String email);
    java.util.List<tools.jackson.databind.JsonNode> listAccounts(String query,int limit,long offset);
    java.util.Map<String,String> lockAccount(long id);
    void updateAccess(long id,String role,String status);
    tools.jackson.databind.JsonNode createAccount(String email,String password,String displayName,String role);
}
