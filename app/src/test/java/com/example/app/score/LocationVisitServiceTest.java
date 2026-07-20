package com.example.app.score;

import com.example.app.user.User;
import com.example.app.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LocationVisitServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private LocationVisitObserver observer1;

    @Mock
    private LocationVisitObserver observer2;

    @InjectMocks
    private LocationVisitService locationVisitService;

    // InjectMocks doesn't inject the List<Observer>, so we build it manually
    @org.junit.jupiter.api.BeforeEach
    void setUp() {
        locationVisitService = new LocationVisitService(userRepository, List.of(observer1, observer2));
    }

    @Test
    void visitLocationNotifiesAllObservers() {
        User user = new User(1L, "alice", "alice@example.com", "Alice", "T", Instant.now(), 0, "hash");
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        locationVisitService.visitLocation(1L, 5L, "PARK", 20);

        LocationVisitEvent expectedEvent = new LocationVisitEvent(user, 5L, "PARK", 20);
        verify(observer1).onLocationVisited(expectedEvent);
        verify(observer2).onLocationVisited(expectedEvent);
    }

    @Test
    void visitLocationThrowsWhenUserNotFound() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> locationVisitService.visitLocation(99L, 1L, "PARK", 10))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("99");
    }
}
