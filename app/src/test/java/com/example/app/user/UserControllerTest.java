package com.example.app.user;

import com.example.app.security.JwtUtil;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserControllerTest {

    @Mock
    private UserService userService;

    @Mock
    private JwtUtil jwtUtil;

    @InjectMocks
    private UserController userController;

    @Test
    void loginReturnsTokenForValidCredentials() {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        User user = new User(7L, "alice", "alice@example.com", "Alice", "Tester", Instant.now(), 0, encoder.encode("secret"));
        when(userService.getByUsername("alice")).thenReturn(Optional.of(user));
        when(jwtUtil.generateToken("alice", 7L)).thenReturn("jwt-token");

        ResponseEntity<LoginResponse> response = userController.login(new LoginRequest("alice", "secret"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getToken()).isEqualTo("jwt-token");
        assertThat(response.getBody().getUserId()).isEqualTo(7L);
        assertThat(response.getBody().getUsername()).isEqualTo("alice");
        assertThat(response.getBody().getEmail()).isEqualTo("alice@example.com");
        verify(jwtUtil).generateToken("alice", 7L);
    }

    @Test
    void loginRejectsWrongPassword() {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        User user = new User(7L, "alice", "alice@example.com", "Alice", "Tester", Instant.now(), 0, encoder.encode("secret"));
        when(userService.getByUsername("alice")).thenReturn(Optional.of(user));

        ResponseEntity<LoginResponse> response = userController.login(new LoginRequest("alice", "wrong"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
        assertThat(response.getBody()).isNull();
        verify(jwtUtil, never()).generateToken("alice", 7L);
    }

    @Test
    void loginRejectsMissingPassword() {
        ResponseEntity<LoginResponse> response = userController.login(new LoginRequest("alice", null));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        verifyNoInteractions(userService);
        verifyNoInteractions(jwtUtil);
    }

    @Test
    void loginRejectsMissingUsername() {
        ResponseEntity<LoginResponse> response = userController.login(new LoginRequest(null, "secret"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        verifyNoInteractions(userService);
        verifyNoInteractions(jwtUtil);
    }
}
