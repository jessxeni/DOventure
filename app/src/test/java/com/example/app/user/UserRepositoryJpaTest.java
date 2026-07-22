package com.example.app.user;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import java.time.Instant;

import static org.assertj.core.groups.Tuple.tuple;
import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class UserRepositoryJpaTest {

    @Autowired
    private UserRepository userRepository;

    @Test
    void findAllByOrderByTotalScoreDescReturnsUsersInDescendingScoreOrder() {
        userRepository.save(new User(null, "alice", "alice@example.com", "Alice", "Tester", Instant.parse("2026-07-20T00:00:00Z"), 10, "hash"));
        userRepository.save(new User(null, "bob", "bob@example.com", "Bob", "Tester", Instant.parse("2026-07-20T00:00:00Z"), 30, "hash"));
        userRepository.save(new User(null, "carol", "carol@example.com", "Carol", "Tester", Instant.parse("2026-07-20T00:00:00Z"), 20, "hash"));

        // App.java initializes test1 and test2 as application seed data.
        assertThat(userRepository.findAllByOrderByTotalScoreDesc())
            .extracting(User::getUsername, User::getTotalScore)
            .containsExactly(
                tuple("test2", 300),
                tuple("test1", 250),
                tuple("bob", 30),
                tuple("carol", 20),
                tuple("alice", 10)
            );
    }
}


