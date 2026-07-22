package com.example.app.user;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.time.Instant;

import static org.assertj.core.groups.Tuple.tuple;
import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class UserRepositoryJpaTest {

    @Autowired
    private UserRepository userRepository;

    @Test
    void findAllByOrderByTotalScoreDescReturnsUsersInDescendingScoreOrder() {
        userRepository.deleteAll();
        userRepository.save(new User(null, "alice", "alice@example.com", "Alice", "Tester", Instant.parse("2026-07-20T00:00:00Z"), 10, "hash"));
        userRepository.save(new User(null, "bob", "bob@example.com", "Bob", "Tester", Instant.parse("2026-07-20T00:00:00Z"), 30, "hash"));
        userRepository.save(new User(null, "carol", "carol@example.com", "Carol", "Tester", Instant.parse("2026-07-20T00:00:00Z"), 20, "hash"));

        assertThat(userRepository.findAllByOrderByTotalScoreDesc())
            .extracting(User::getUsername, User::getTotalScore)
            .containsSubsequence(
                tuple("bob", 30),
                tuple("carol", 20),
                tuple("alice", 10)
            );
    }
}


