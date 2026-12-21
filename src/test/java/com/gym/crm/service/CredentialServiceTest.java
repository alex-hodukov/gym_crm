package com.gym.crm.service;

import com.gym.crm.dto.request.Credentials;
import com.gym.crm.repository.UsernameRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CredentialServiceTest {

    @Mock
    private UsernameRepository usernameRepository;

    private CredentialService service;

    @BeforeEach
    void setUp() {
        service = new CredentialService();
        service.setUsernameRepository(usernameRepository);
    }

    @Test
    void generatingUsernameTest_shouldReturnReservedUsername_whenNamesContainWhitespace() {
        when(usernameRepository.reserveUsername("John.Smith")).thenReturn("John.Smith1");

        Credentials credentials = service.generate(" John ", " Smith ");

        assertEquals("John.Smith1", credentials.username());
        verify(usernameRepository).reserveUsername("John.Smith");
    }

    @Test
    void generatingUsernameTest_shouldCreateTenCharacterPassword_whenUsernameIsReserved() {
        when(usernameRepository.reserveUsername("John.Smith")).thenReturn("John.Smith");

        Credentials credentials = service.generate("John", "Smith");

        assertEquals(10, credentials.password().length());
    }

    @Test
    void generatingUsernameTest_shouldUseOnlyAllowedCharactersInPassword_whenUsernameIsAvailable() {
        when(usernameRepository.reserveUsername("John.Smith")).thenReturn("John.Smith");

        Credentials credentials = service.generate("John", "Smith");

        assertTrue(credentials.password().chars()
                .allMatch(character -> "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789"
                        .indexOf(character) >= 0));
    }

}
