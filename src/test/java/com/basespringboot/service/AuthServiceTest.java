package com.basespringboot.service;

import com.basespringboot.dto.CreateUserRequest;
import com.basespringboot.entity.AppRole;
import com.basespringboot.entity.AppUser;
import com.basespringboot.repository.AppUserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AuthServiceTest {

    @Test
    void createUserNormalizesUsernameAndStoresOnlyHashedPassword() {
        AppUserRepository repository = mock(AppUserRepository.class);
        BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
        AuthService service = new AuthService(
                mock(AuthenticationManager.class),
                mock(JwtService.class),
                repository,
                passwordEncoder);
        when(repository.existsByUsername("racer")).thenReturn(false);
        when(repository.save(any(AppUser.class))).thenAnswer(invocation -> invocation.getArgument(0));

        service.createUser(new CreateUserRequest("Racer", "a-very-long-password"));

        var savedUserCaptor = org.mockito.ArgumentCaptor.forClass(AppUser.class);
        verify(repository).save(savedUserCaptor.capture());
        AppUser savedUser = savedUserCaptor.getValue();
        assertEquals("racer", savedUser.getUsername());
        assertEquals(AppRole.USER, savedUser.getRole());
        assertNotEquals("a-very-long-password", savedUser.getPasswordHash());
        assertTrue(passwordEncoder.matches("a-very-long-password", savedUser.getPasswordHash()));
    }

    @Test
    void createUserRejectsDuplicateUsername() {
        AppUserRepository repository = mock(AppUserRepository.class);
        AuthService service = new AuthService(
                mock(AuthenticationManager.class),
                mock(JwtService.class),
                repository,
                new BCryptPasswordEncoder());
        when(repository.existsByUsername("racer")).thenReturn(true);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.createUser(new CreateUserRequest("Racer", "a-very-long-password")));

        assertEquals(409, exception.getStatusCode().value());
    }
}
