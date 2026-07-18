package com.example.app.achievement;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "achievements")
@Data
@NoArgsConstructor
@AllArgsConstructor
@SuppressWarnings("JpaUnresolvedTable")
public class Achievement {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "ach_key", nullable = false, unique = true)
    private String code;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String description;

    @Column
    private String icon; // z.B. "🎯", "⭐", "🏆"

    @Column(nullable = false, columnDefinition = "varchar(255) default 'Allgemein'")
    private String category = "Allgemein";

    @Column(nullable = false, columnDefinition = "integer default 0")
    private Integer requiredScore = 0; // Score notwendig für dieses Achievement

    @Column(nullable = false, columnDefinition = "boolean default false")
    private boolean global = false; // Wird automatisch beim Erreichen der Anforderung vergeben
}

