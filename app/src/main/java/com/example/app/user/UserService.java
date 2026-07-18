package com.example.app.user;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Optional;


@Service
public class UserService {
	private final UserRepository userRepository;
	private final BCryptPasswordEncoder passwordEncoder;
	private final UserVisitRepository userVisitRepository;

	public UserService(UserRepository userRepository, UserVisitRepository userVisitRepository) {
		this.userRepository = userRepository;
    this.userVisitRepository = userVisitRepository;
    this.passwordEncoder = new BCryptPasswordEncoder();
	}

	public User createUser(User user) {
		if (user.getCreatedAt() == null) {
			user.setCreatedAt(Instant.now());
		}
		if (user.getPassword() != null && !user.getPassword().isBlank()) {
			user.setPassword(passwordEncoder.encode(user.getPassword()));
		}
		return userRepository.save(user);
	}

	public Optional<User> getUser(Long id) {
		return userRepository.findById(id);
	}

	public Optional<User> getByUsername(String username) {
		return userRepository.findByUsername(username);
	}

	public List<User> getAllUsers() {
		return userRepository.findAll();
	}

	public Optional<User> updateUser(User update) {
		Long id = update.getId();
		if (id == null) {
			// No id provided by frontend -> cannot update
			return Optional.empty();
		}
		return userRepository.findById(id).map(existing -> {
			// Respect the id coming from the frontend; keep original createdAt if not provided
			if (update.getCreatedAt() == null) {
				update.setCreatedAt(existing.getCreatedAt());
			}
			// Handle password: only re-hash if a new password is provided
			if (update.getPassword() == null || update.getPassword().isBlank()) {
				update.setPassword(existing.getPassword());
			} else {
				update.setPassword(passwordEncoder.encode(update.getPassword()));
			}
			return userRepository.save(update);
		});
	}

	public boolean deleteUser(Long id) {
		if (userRepository.existsById(id)) {
			userRepository.deleteById(id);
			return true;
		}
		return false;
	}

	public List<User> getTopScores() {
		return userRepository.findTop10ByOrderByTotalScoreDesc();
	}

	public boolean hasVisited(User user, Long mapObjectId, String mapObjectType) {
		return userVisitRepository.findByUserAndMapObjectIdAndMapObjectType(user, mapObjectId, mapObjectType).isPresent();
	}
}
