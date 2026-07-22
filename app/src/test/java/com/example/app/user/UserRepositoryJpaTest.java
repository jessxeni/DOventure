package com.example.app.user;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.Instant;

import static org.assertj.core.groups.Tuple.tuple;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class UserRepositoryJpaTest {

    @Autowired
    private UserRepository userRepository;

    @Test
    void findAllByOrderByTotalScoreDescReturnsUsersInDescendingScoreOrder() {
        userRepository.save(new User(null, "alice-top", "alice-top@example.com", "Alice", "Tester", Instant.parse("2026-07-20T00:00:00Z"), 1000, "hash"));
        userRepository.save(new User(null, "bob-top", "bob-top@example.com", "Bob", "Tester", Instant.parse("2026-07-20T00:00:00Z"), 999, "hash"));
        userRepository.save(new User(null, "carol-top", "carol-top@example.com", "Carol", "Tester", Instant.parse("2026-07-20T00:00:00Z"), 998, "hash"));

        assertThat(userRepository.findAllByOrderByTotalScoreDesc().stream().limit(3).toList())
            .extracting(User::getUsername, User::getTotalScore)
            .containsSubsequence(
                tuple("alice-top", 1000),
                tuple("bob-top", 999),
                tuple("carol-top", 998)
            );
    }
}


