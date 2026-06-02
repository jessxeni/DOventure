package com.example.app.user;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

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
    private String mapObjectType;
    private Integer pointsEarned;
}