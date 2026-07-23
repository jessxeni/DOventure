package com.example.app.score;

import com.example.app.map.MapObjectType;
import com.example.app.user.User;
import com.example.app.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.never;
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

    private LocationVisitService service() {
        return new LocationVisitService(userRepository, List.of(observer1, observer2));
    }

    @Test
    void visitLocationNotifiesAllObserversWithCompleteEvent() {
        User user = new User(1L, "alice", "alice@example.com", "Alice", "Tester", null, 0, "hash");
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        service().visitLocation(1L, 5L, MapObjectType.PARK, 20);

        LocationVisitEvent expected = new LocationVisitEvent(user, 5L, MapObjectType.PARK, 20);
        verify(observer1).onLocationVisited(expected);
        verify(observer2).onLocationVisited(expected);
    }

    @Test
    void visitLocationUnknownUserThrowsAndDoesNotNotifyObservers() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service().visitLocation(99L, 1L, MapObjectType.PARK, 10))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("99");

        verify(observer1, never()).onLocationVisited(ArgumentMatchers.any());
        verify(observer2, never()).onLocationVisited(ArgumentMatchers.any());
    }
}
