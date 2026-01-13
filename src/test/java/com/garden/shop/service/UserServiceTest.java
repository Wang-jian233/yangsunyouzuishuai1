package com.garden.shop.service;

import com.garden.shop.model.User;
import com.garden.shop.repository.UserRepository;
import com.garden.shop.service.impl.UserServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserServiceImpl userService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testRegisterUser() {
        // Given
        User user = new User();
        user.setUsername("testuser");
        user.setPassword("plainPassword");
        
        User savedUser = new User();
        savedUser.setUserId(1L);
        savedUser.setUsername("testuser");
        savedUser.setPassword("encodedPassword");
        
        when(passwordEncoder.encode("plainPassword")).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenReturn(savedUser);
        
        // When
        User result = userService.registerUser(user);
        
        // Then
        assertThat(result).isNotNull();
        assertThat(result.getUserId()).isEqualTo(1L);
        assertThat(result.getPassword()).isEqualTo("encodedPassword");
        
        verify(passwordEncoder, times(1)).encode("plainPassword");
        verify(userRepository, times(1)).save(user);
    }
    
    @Test
    void testFindByUsername() {
        // Given
        User user = new User();
        user.setUserId(1L);
        user.setUsername("testuser");
        
        when(userRepository.findByUsername("testuser")).thenReturn(Optional.of(user));
        
        // When
        Optional<User> result = userService.findByUsername("testuser");
        
        // Then
        assertThat(result).isPresent();
        assertThat(result.get().getUsername()).isEqualTo("testuser");
        
        verify(userRepository, times(1)).findByUsername("testuser");
    }
}