package com.fitnestracker.service;

import com.fitnestracker.model.User;
import com.fitnestracker.repository.UserRepository;
import com.fitnestracker.service.impl.UserServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.mockito.Mockito;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class UserServiceImplTest {

    private UserRepository userRepository;
    private PasswordEncoder passwordEncoder;
    private UserService userService;

    @BeforeEach
    void setup() {
        userRepository = Mockito.mock(UserRepository.class);
        passwordEncoder = Mockito.mock(PasswordEncoder.class);
        userService = new UserServiceImpl(userRepository, passwordEncoder);
    }

    @Test
    void create_encodesPassword_andSaves() {
        User toCreate = new User();
        toCreate.setUsername("john");
        toCreate.setEmail("john@example.com");
        toCreate.setPassword("password123");
        toCreate.setRole("ROLE_USER");

        when(userRepository.existsByUsername("john")).thenReturn(false);
        when(userRepository.existsByEmail("john@example.com")).thenReturn(false);
        when(passwordEncoder.encode("password123")).thenReturn("ENCODED");
        when(userRepository.save(ArgumentMatchers.any(User.class))).thenAnswer(i -> i.getArgument(0));

        User created = userService.create(toCreate);
        assertEquals("ENCODED", created.getPassword());
        verify(userRepository).save(any(User.class));
    }

    @Test
    void getById_notFound_throws() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(IllegalArgumentException.class, () -> userService.getById(1L));
    }
}


