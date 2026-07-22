package com.example.app.user;

import com.example.app.map.MapObjectType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class UserVisitRepositoryJpaTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserVisitRepository userVisitRepository;

    @Test
    void saveAndLookupVisits() {
        userVisitRepository.deleteAll();
        User user = userRepository.save(new User(null, "alice", "alice@example.com", "Alice", "Tester", Instant.parse("2026-07-20T00:00:00Z"), 0, "hash"));
        User otherUser = userRepository.save(new User(null, "bob", "bob@example.com", "Bob", "Tester", Instant.parse("2026-07-20T00:00:00Z"), 0, "hash"));

        UserVisit visit = new UserVisit();
        visit.setUser(user);
        visit.setMapObjectId(42L);
        visit.setMapObjectType(MapObjectType.PARK);
        visit.setPointsEarned(10);
        userVisitRepository.saveAndFlush(visit);

        UserVisit otherType = new UserVisit();
        otherType.setUser(user);
        otherType.setMapObjectId(42L);
        otherType.setMapObjectType(MapObjectType.RESTAURANT);
        otherType.setPointsEarned(15);
        otherType.setVisitedAt(Instant.parse("2026-07-20T09:00:00Z"));
        userVisitRepository.saveAndFlush(otherType);

        UserVisit otherUserVisit = new UserVisit();
        otherUserVisit.setUser(otherUser);
        otherUserVisit.setMapObjectId(42L);
        otherUserVisit.setMapObjectType(MapObjectType.PARK);
        otherUserVisit.setPointsEarned(20);
        otherUserVisit.setVisitedAt(Instant.parse("2026-07-19T09:00:00Z"));
        userVisitRepository.saveAndFlush(otherUserVisit);

        assertThat(visit.getVisitedAt()).isNotNull();
        assertThat(visit.getId()).isNotNull();

        UserVisit composite = userVisitRepository.findByUserAndMapObjectIdAndMapObjectType(user, 42L, MapObjectType.PARK).orElseThrow();
        assertThat(composite.getId()).isEqualTo(visit.getId());
        assertThat(composite.getMapObjectId()).isEqualTo(42L);
        assertThat(composite.getMapObjectType()).isEqualTo(MapObjectType.PARK);
        assertThat(composite.getPointsEarned()).isEqualTo(10);
        assertThat(userVisitRepository.findByUserAndMapObjectIdAndMapObjectType(user, 42L, MapObjectType.RESTAURANT)).isPresent();
        assertThat(userVisitRepository.findByUserAndMapObjectIdAndMapObjectType(otherUser, 42L, MapObjectType.PARK)).isPresent();
        assertThat(userVisitRepository.findByVisitedAtAfter(Instant.parse("2026-07-20T08:30:00Z")))
                .extracting(UserVisit::getMapObjectId)
                .containsExactlyInAnyOrder(42L, 42L);
        assertThat(userVisitRepository.findByVisitedAtAfter(Instant.parse("2026-07-19T09:30:00Z")))
                .extracting(UserVisit::getMapObjectType)
                .containsExactlyInAnyOrder(MapObjectType.PARK, MapObjectType.RESTAURANT);
        assertThat(userVisitRepository.findByUser(user)).hasSize(2);
    }
}


