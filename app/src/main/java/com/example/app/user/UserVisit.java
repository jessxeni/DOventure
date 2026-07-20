package com.example.app.user;

import com.example.app.map.MapObjectType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class UserVisit {
    @Id
    @GeneratedValue
    private Long id;

    @ManyToOne
    private User user;

    private Long mapObjectId;
    private MapObjectType mapObjectType;
    private Integer pointsEarned;
    private Instant visitedAt;

    @PrePersist
    void prePersist() {
        if (visitedAt == null) {
            visitedAt = Instant.now();
        }
    }
}