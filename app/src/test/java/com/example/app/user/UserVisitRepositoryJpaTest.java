package com.example.app.user;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class UserVisitRepositoryJpaTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserVisitRepository userVisitRepository;

    @Test
    void persistsVisitedAtAndSupportsCompositeLookupAndDateRangeQueries() {
        User user = userRepository.save(new User(null, "alice", "alice@example.com", "Alice", "Tester", Instant.parse("2026-07-20T00:00:00Z"), 0, "hash"));
        User otherUser = userRepository.save(new User(null, "bob", "bob@example.com", "Bob", "Tester", Instant.parse("2026-07-20T00:00:00Z"), 0, "hash"));

        UserVisit visit = new UserVisit();
        visit.setUser(user);
        visit.setMapObjectId(42L);
        visit.setMapObjectType("PARK");
        visit.setPointsEarned(10);
        userVisitRepository.saveAndFlush(visit);

        UserVisit otherType = new UserVisit();
        otherType.setUser(user);
        otherType.setMapObjectId(42L);
        otherType.setMapObjectType("RESTAURANT");
        otherType.setPointsEarned(15);
        otherType.setVisitedAt(Instant.parse("2026-07-20T09:00:00Z"));
        userVisitRepository.saveAndFlush(otherType);

        UserVisit otherUserVisit = new UserVisit();
        otherUserVisit.setUser(otherUser);
        otherUserVisit.setMapObjectId(42L);
        otherUserVisit.setMapObjectType("PARK");
        otherUserVisit.setPointsEarned(20);
        otherUserVisit.setVisitedAt(Instant.parse("2026-07-19T09:00:00Z"));
        userVisitRepository.saveAndFlush(otherUserVisit);

        assertThat(visit.getVisitedAt()).isNotNull();
        assertThat(visit.getId()).isNotNull();

        UserVisit composite = userVisitRepository.findByUserAndMapObjectIdAndMapObjectType(user, 42L, "PARK").orElseThrow();
        assertThat(composite.getId()).isEqualTo(visit.getId());
        assertThat(composite.getMapObjectId()).isEqualTo(42L);
        assertThat(composite.getMapObjectType()).isEqualTo("PARK");
        assertThat(composite.getPointsEarned()).isEqualTo(10);
        assertThat(userVisitRepository.findByUserAndMapObjectIdAndMapObjectType(user, 42L, "RESTAURANT")).isPresent();
        assertThat(userVisitRepository.findByUserAndMapObjectIdAndMapObjectType(otherUser, 42L, "PARK")).isPresent();
        assertThat(userVisitRepository.findByVisitedAtAfter(Instant.parse("2026-07-20T08:30:00Z")))
                .extracting(UserVisit::getMapObjectId)
                .containsExactlyInAnyOrder(42L, 42L);
        assertThat(userVisitRepository.findByVisitedAtAfter(Instant.parse("2026-07-19T09:30:00Z")))
                .extracting(UserVisit::getMapObjectType)
                .containsExactlyInAnyOrder("PARK", "RESTAURANT");
        assertThat(userVisitRepository.findByUser(user)).hasSize(2);
    }
}


