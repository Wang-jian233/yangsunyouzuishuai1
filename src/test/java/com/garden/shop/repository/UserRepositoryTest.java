package com.garden.shop.repository;

import com.garden.shop.model.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.test.annotation.Rollback;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
public class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @Test
    @Rollback(false)
    public void testCreateUser() {
        User user = new User();
        user.setUsername("testuser");
        user.setPassword("password123");
        user.setPhoneNumber("1234567890");
        user.setMemberLevel("Bronze");
        user.setExperienceTags("Beginner");

        User savedUser = userRepository.save(user);

        assertThat(savedUser).isNotNull();
        assertThat(savedUser.getUserId()).isGreaterThan(0);
    }

    @Test
    public void testFindUserByUsername() {
        User user = new User();
        user.setUsername("testuser2");
        user.setPassword("password123");
        user.setPhoneNumber("1234567891");
        user.setMemberLevel("Silver");
        user.setExperienceTags("Intermediate");

        userRepository.save(user);

        Optional<User> foundUser = userRepository.findByUsername("testuser2");

        assertThat(foundUser).isPresent();
        assertThat(foundUser.get().getPhoneNumber()).isEqualTo("1234567891");
    }
}