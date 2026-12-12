package com.koreanlearning.api.features.administration.service.impl;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.koreanlearning.api.features.account.api.AccountAccess;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.ObjectMapper;

class AccountManagementServiceImplTest {
    private final AccountAccess accounts = mock(AccountAccess.class);
    private final ObjectMapper json = new ObjectMapper();
    private final AccountManagementServiceImpl service = new AccountManagementServiceImpl(accounts, json);

    @Test
    void administratorCannotLockOrDemoteTheirOwnAccount() {
        when(accounts.lockAccount(1)).thenReturn(Map.of("email", "admin@example.test", "role", "ADMIN"));
        for (String change : new String[]{"{\"role\":\"ADMIN\",\"status\":\"LOCKED\"}", "{\"role\":\"LEARNER\",\"status\":\"ACTIVE\"}"}) {
            assertEquals(HttpStatus.CONFLICT, assertThrows(ResponseStatusException.class,
                    () -> service.update("admin@example.test", 1, json.readTree(change))).getStatusCode());
        }
        verify(accounts, never()).updateAccess(anyLong(), anyString(), anyString());
    }

    @Test
    void updatingAnotherAccountUsesTheAccountFeatureContract() {
        when(accounts.lockAccount(2)).thenReturn(Map.of("email", "learner@example.test", "role", "LEARNER"));
        service.update("admin@example.test", 2, json.readTree("{\"role\":\"MANAGER\",\"status\":\"ACTIVE\"}"));
        verify(accounts).updateAccess(2, "MANAGER", "ACTIVE");
    }
}
