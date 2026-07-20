package com.example.app.user;

import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class UserVisitTest {

    @Test
    void prePersistSetsVisitedAtWhenNull() {
        UserVisit visit = new UserVisit();
        assertThat(visit.getVisitedAt()).isNull();

        visit.prePersist();

        assertThat(visit.getVisitedAt()).isNotNull();
        assertThat(visit.getVisitedAt()).isBeforeOrEqualTo(Instant.now());
    }

    @Test
    void prePersistDoesNotOverwriteExistingVisitedAt() {
        Instant existing = Instant.parse("2025-01-01T10:00:00Z");
        UserVisit visit = new UserVisit();
        visit.setVisitedAt(existing);

        visit.prePersist();

        assertThat(visit.getVisitedAt()).isEqualTo(existing);
    }
}
