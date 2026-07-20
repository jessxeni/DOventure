package com.example.app.user;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Column;
import lombok.*;

import java.time.Instant;


@Entity
@Table(name = "users")
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class User {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	private String username;
	private String email;
	private String firstName;
	private String lastName;
	private Instant createdAt;
	@Column(name = "total_score", columnDefinition = "integer default 0")
	private int totalScore = 0;
	@JsonProperty(access = JsonProperty.Access.WRITE_ONLY)// get-request is forbidden
	private String password;
}