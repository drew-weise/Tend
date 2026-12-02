package com.drewweise.tend.user.service;

import com.drewweise.tend.user.model.User;
import com.drewweise.tend.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.*;

class UserServiceTest {

    private UserRepository userRepository;
    private UserService userService;

    @BeforeEach
    void setUp() {
        userRepository = mock(UserRepository.class);
        userService = new UserService(userRepository);
    }

    @Test
    void returnsExistingUser() {
        User existingUser = new User("abc123");

        when(userRepository.findByCognitoUserId("abc123"))
                .thenReturn(Optional.of(existingUser));

        User result = userService.getOrCreateUser("abc123");

        assertSame(existingUser, result);

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void createsNewUser() {
        User newUser = new User("abc123");

        when(userRepository.findByCognitoUserId("abc123"))
                .thenReturn(Optional.empty());

        when(userRepository.save(any(User.class)))
                .thenReturn(newUser);

        User result = userService.getOrCreateUser("abc123");

        assertSame(newUser, result);

        verify(userRepository).save(any(User.class));
    }
}