package org.users.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import org.users.dto.DummyUsersResponse;
import org.users.entity.User;
import org.users.repository.UserRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final WebClient webClient;

    @Override
    public void loadUsersFromExternalApi() {
        try {
            DummyUsersResponse response = webClient.get()
                    .uri("/users")
                    .retrieve()
                    .bodyToMono(DummyUsersResponse.class)
                    .block();

            if (response != null && response.getUsers() != null) {
                List<User> users = response.getUsers().stream()
                        .map(u -> User.builder()
                                .firstName(u.getFirstName())
                                .lastName(u.getLastName())
                                .email(u.getEmail())
                                .ssn(u.getSsn())
                                .age(u.getAge())
                                .role(u.getRole())
                                .build())
                        .toList();

                userRepository.saveAll(users);
            }
        } catch (WebClientResponseException e) {
            throw new RuntimeException("Error fetching users from external API: " + e.getStatusCode(), e);
        } catch (Exception e) {
            throw new RuntimeException("Unexpected error while fetching users", e);
        }
    }

    @Override
    public List<User> searchUsers(String keyword) {
        return userRepository.findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCaseOrSsnContainingIgnoreCase(
                keyword, keyword, keyword);
    }

    @Override
    public User getUserById(Long id) {
        return userRepository.findById(id).orElse(null);
    }

    @Override
    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email);
    }
}
