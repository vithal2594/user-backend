package org.users.service;

import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheConfig;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import org.users.dto.DummyUsersResponse;
import org.users.entity.User;
import org.users.exception.ExternalServiceException;
import org.users.exception.UserNotFoundException;
import org.users.repository.UserRepository;
import reactor.core.publisher.Mono;

import java.util.List;

@Service
@RequiredArgsConstructor
@CacheConfig(cacheNames = "users")
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final WebClient webClient;

    @Override
    @CacheEvict(allEntries = true)
    public void loadUsersFromExternalApi() {
        try {
            DummyUsersResponse response = webClient.get()
                    .uri("/users")
                    .retrieve()
                    .onStatus(status -> status.is4xxClientError() || status.is5xxServerError(),
                            clientResponse -> Mono.error(new ExternalServiceException(
                                    "Failed to load users from external service",
                                    clientResponse.statusCode().value()
                            )))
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
            throw new ExternalServiceException(
                "Failed to load users from external service: " + e.getStatusText(),
                e.getStatusCode().value(),
                e
            );
        } catch (Exception e) {
            throw new ExternalServiceException(
                "Unexpected error while loading users: " + e.getMessage(),
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                e
            );
        }
    }

    @Override
    @Cacheable(unless = "#result == null || #result.isEmpty()")
    public List<User> searchUsers(String keyword) {
        try {
            List<User> users = userRepository.findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCaseOrSsnContainingIgnoreCase(
                    keyword, keyword, keyword);
            
            if (users.isEmpty()) {
                throw new UserNotFoundException("No users found with keyword: " + keyword);
            }
            return users;
        } catch (Exception e) {
            throw new ExternalServiceException(
                "Error searching users: " + e.getMessage(),
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                e
            );
        }
    }

    @Override
    @Cacheable(key = "#id")
    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));
    }

    @Override
    @Cacheable(key = "'email:' + #email")
    public User getUserByEmail(String email) {
        User user = userRepository.findByEmail(email);
        if (user == null) {
            throw new UserNotFoundException(email);
        }
        return user;
    }
}
