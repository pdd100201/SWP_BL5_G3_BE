package com.koreanlearning.api.features.account.service.impl;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.koreanlearning.api.features.account.repository.AccountRepository;
import com.koreanlearning.api.features.account.dto.ChangePasswordRequest;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.ObjectMapper;

class AccountServiceImplTest {
    private final ObjectMapper json = new ObjectMapper();
    private final AccountRepository repository = mock(AccountRepository.class);
    private final AccountServiceImpl service = new AccountServiceImpl(repository);

    @Test
    void registrationNormalizesTheIdentityAndPersistsOnlyAHash() {
        service.register(json.readTree("{\"email\":\" Learner@Example.test \",\"displayName\":\" Learner \",\"password\":\"sample-password-123\"}"));
        verify(repository).insert(eq("learner@example.test"), argThat(hash ->
                !hash.equals("sample-password-123") && PasswordEncoderFactories.createDelegatingPasswordEncoder()
                        .matches("sample-password-123", hash)), eq("Learner"));
    }

    @Test
    void invalidPreferencesDoNotWriteToTheAccountRepository() {
        var body = json.readTree("{\"timeZone\":\"Invalid/Zone\",\"language\":\"VI\",\"dailyGoal\":10}");
        assertEquals(HttpStatus.BAD_REQUEST,
                assertThrows(ResponseStatusException.class, () -> service.preferences("learner", body)).getStatusCode());
        verifyNoInteractions(repository);
    }

    @Test
    void changingPasswordChecksTheCurrentHashAndStoresOnlyTheNewHash() {
        var encoder = PasswordEncoderFactories.createDelegatingPasswordEncoder();
        when(repository.passwordHashForUpdate("learner")).thenReturn(encoder.encode("current-password-123"));
        service.changePassword("learner", new ChangePasswordRequest("current-password-123", "next-password-456", "next-password-456"));
        verify(repository).updatePassword(eq("learner"), argThat(hash -> encoder.matches("next-password-456", hash)));
    }

    @Test
    void incorrectCurrentPasswordCannotOverwriteTheSavedPassword() {
        when(repository.passwordHashForUpdate("learner"))
                .thenReturn(PasswordEncoderFactories.createDelegatingPasswordEncoder().encode("current-password-123"));
        assertEquals(HttpStatus.BAD_REQUEST, assertThrows(ResponseStatusException.class,
                () -> service.changePassword("learner", new ChangePasswordRequest("incorrect-password", "next-password-456", "next-password-456"))).getStatusCode());
        verify(repository, never()).updatePassword(anyString(), anyString());
    }
}
