package com.example.app.user;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserVisitRepository userVisitRepository;

    @InjectMocks
    private UserService userService;

    @Test
    void createUserSetsCreatedAtAndHashesPassword() {
        User input = new User(null, "alice", "alice@example.com", "Alice", "Tester", null, 0, "secret");
        when(userRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        User created = userService.createUser(input);

        assertThat(created.getCreatedAt()).isNotNull();
        assertThat(created.getPassword()).isNotEqualTo("secret");
        assertThat(created.getPassword()).startsWith("$2");
    }

    @Test
    void updateUserKeepsCreatedAtAndPasswordWhenNotProvided() {
        Instant originalCreatedAt = Instant.parse("2026-01-01T12:00:00Z");
        User existing = new User(1L, "old", "old@example.com", "Old", "User", originalCreatedAt, 10, "hashed-password");
        User update = new User(1L, "new", "new@example.com", "New", "User", null, 25, "");

        when(userRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(userRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        Optional<User> updated = userService.updateUser(update);

        assertThat(updated).isPresent();
        assertThat(updated.get().getCreatedAt()).isEqualTo(originalCreatedAt);
        assertThat(updated.get().getPassword()).isEqualTo("hashed-password");
    }

    @Test
    void updateUserHashesNewPassword() {
        User existing = new User(1L, "alice", "old@example.com", "Alice", "Tester", Instant.now(), 10, "old-hash");
        User update = new User(1L, "alice", "new@example.com", "Alice", "Tester", existing.getCreatedAt(), 20, "new-secret");

        when(userRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(userRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        Optional<User> updated = userService.updateUser(update);

        assertThat(updated).isPresent();
        assertThat(updated.get().getPassword()).isNotEqualTo("new-secret");
        assertThat(updated.get().getPassword()).startsWith("$2");
    }

    @Test
    void updateUserWithoutIdReturnsEmpty() {
        Optional<User> updated = userService.updateUser(new User());

        assertThat(updated).isEmpty();
        verify(userRepository, never()).findById(any());
    }

    @Test
    void unknownUserReturnsEmpty() {
        User update = new User(1L, "alice", "alice@example.com", "Alice", "Tester", null, 0, "secret");
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        assertThat(userService.updateUser(update)).isEmpty();
    }

    @Test
    void deleteUserDeletesExistingUser() {
        when(userRepository.existsById(1L)).thenReturn(true);

        boolean deleted = userService.deleteUser(1L);

        assertThat(deleted).isTrue();
        verify(userRepository).deleteById(1L);
    }

    @Test
    void missingUserReturnsFalseAndDoesNotDelete() {
        when(userRepository.existsById(1L)).thenReturn(false);

        boolean deleted = userService.deleteUser(1L);

        assertThat(deleted).isFalse();
        verify(userRepository, never()).deleteById(1L);
    }
}
