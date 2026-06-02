package com.example.app.user;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

import java.time.Instant;


@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	private String username;
	private String email;
	private String firstName;
	private String lastName;
	private Instant createdAt;
	private Integer totalScore = 0;  // Neu hinzugefügt
	@JsonProperty(access = JsonProperty.Access.WRITE_ONLY)// Damit nur POST / PUT akzeptiert wird und kein GET
	private String password;
}