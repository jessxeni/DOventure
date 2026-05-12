package com.example.app.usermanagment;

import org.springframework.stereotype.Service;

import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;


@Service
public class UserManagement {
	private final UserRepository userRepository;

	public UserManagement(UserRepository userRepository) {
		this.userRepository = userRepository;
	}

	// Sample data initialization moved to a CommandLineRunner bean in the main application class

	public User createUser(User user) {
		if (user.getId() == null) {
			user.setId(UUID.randomUUID());
		}
		if (user.getCreatedAt() == null) {
			user.setCreatedAt(Instant.now());
		}
		return userRepository.save(user);
	}

	public Optional<User> getUser(UUID id) {
		return userRepository.findById(id);
	}

	public List<User> getAllUsers() {
		return userRepository.findAll();
	}

	public Optional<User> updateUser(UUID id, User update) {
		return userRepository.findById(id).map(existing -> {
			update.setId(id);
			if (update.getCreatedAt() == null) {
				update.setCreatedAt(existing.getCreatedAt());
			}
			return userRepository.save(update);
		});
	}

	public boolean deleteUser(UUID id) {
		if (userRepository.existsById(id)) {
			userRepository.deleteById(id);
			return true;
		}
		return false;
	}
}
