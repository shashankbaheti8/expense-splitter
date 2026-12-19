package com.shashank.expense_splitter.service;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;

import com.shashank.expense_splitter.dto.LoginRequest;
import com.shashank.expense_splitter.entity.User;
import com.shashank.expense_splitter.exception.InvalidCredentialsException;
import com.shashank.expense_splitter.repository.UserRepository;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock UserRepository userRepository;
    @Mock PasswordEncoder passwordEncoder;
    @Mock JwtEncoder jwtEncoder;
    @InjectMocks AuthService authService;

    @Test
    void loginRejectsAWrongPassword() {
        User user = new User("Asha", "asha@example.com", "hashed");
        when(userRepository.findByEmail("asha@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong", "hashed")).thenReturn(false);

        assertThrows(InvalidCredentialsException.class,
                () -> authService.login(new LoginRequest("asha@example.com", "wrong")));
        verifyNoInteractions(jwtEncoder);
    }

    @Test
    void loginRejectsAnUnknownEmail() {
        when(userRepository.findByEmail("no@example.com")).thenReturn(Optional.empty());

        assertThrows(InvalidCredentialsException.class,
                () -> authService.login(new LoginRequest("no@example.com", "secret123")));
        verifyNoInteractions(jwtEncoder);
    }
}
