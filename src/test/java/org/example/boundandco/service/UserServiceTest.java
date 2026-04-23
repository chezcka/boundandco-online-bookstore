package org.example.boundandco.service;

import org.example.boundandco.dto.RegisterRequest;
import org.example.boundandco.model.Role;
import org.example.boundandco.model.User;
import org.example.boundandco.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@DisplayName("UserService")
class UserServiceTest {

    private UserRepository userRepository;
    private UserService    userService;

    @BeforeEach
    void setUp() {
        userRepository = mock(UserRepository.class);
        userService    = new UserService(userRepository, new BCryptPasswordEncoder());
    }

    @Nested
    @DisplayName("register()")
    class Register {

        @Test
        @DisplayName("saves user with hashed password and ROLE_USER")
        void register_valid_savesWithHashedPassword() {
            RegisterRequest req = new RegisterRequest();
            req.setFullName("Chez Tester");
            req.setEmail("chez@test.com");
            req.setPassword("password123");
            req.setConfirmPassword("password123");
            when(userRepository.existsByEmail("chez@test.com")).thenReturn(false);
            when(userRepository.save(any(User.class))).thenAnswer(i -> i.getArgument(0));

            User saved = userService.register(req);

            assertEquals("Chez Tester", saved.getFullName());
            assertTrue(saved.getPassword().startsWith("$2a$"), "Password should be BCrypt hashed");
            assertEquals(Role.ROLE_USER, saved.getRole());
        }

        @Test
        @DisplayName("throws on duplicate email")
        void register_duplicateEmail_throws() {
            RegisterRequest req = new RegisterRequest();
            req.setEmail("existing@test.com");
            req.setPassword("pass123");
            req.setConfirmPassword("pass123");
            when(userRepository.existsByEmail("existing@test.com")).thenReturn(true);

            assertThrows(IllegalArgumentException.class, () -> userService.register(req));
        }

        @Test
        @DisplayName("throws on password mismatch")
        void register_passwordMismatch_throws() {
            RegisterRequest req = new RegisterRequest();
            req.setEmail("new@test.com");
            req.setPassword("password123");
            req.setConfirmPassword("different");
            when(userRepository.existsByEmail(anyString())).thenReturn(false);

            assertThrows(IllegalArgumentException.class, () -> userService.register(req));
        }
    }

    @Nested
    @DisplayName("findByEmail()")
    class FindByEmail {

        @Test
        @DisplayName("returns user when found")
        void findByEmail_found_returnsUser() {
            User user = new User();
            user.setEmail("chez@test.com");
            when(userRepository.findByEmail("chez@test.com")).thenReturn(Optional.of(user));

            assertEquals("chez@test.com", userService.findByEmail("chez@test.com").getEmail());
        }

        @Test
        @DisplayName("throws when not found")
        void findByEmail_notFound_throws() {
            when(userRepository.findByEmail("ghost@test.com")).thenReturn(Optional.empty());
            assertThrows(IllegalArgumentException.class,
                    () -> userService.findByEmail("ghost@test.com"));
        }
    }

    @Nested
    @DisplayName("deleteUser()")
    class DeleteUser {

        @Test
        @DisplayName("delegates to repository")
        void deleteUser_callsRepositoryDelete() {
            userService.deleteUser(1L);
            verify(userRepository).deleteById(1L);
        }
    }
}