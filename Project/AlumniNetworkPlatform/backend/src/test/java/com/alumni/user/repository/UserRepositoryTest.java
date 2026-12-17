package com.alumni.user.repository;

import com.alumni.user.entity.AccountStatus;
import com.alumni.user.entity.Role;
import com.alumni.user.entity.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Test
    void flywaySeededRolesExist() {
        assertTrue(roleRepository.findByName("ADMIN").isPresent());
        assertTrue(roleRepository.findByName("ALUMNI").isPresent());
        assertTrue(roleRepository.findByName("STUDENT").isPresent());
        assertTrue(roleRepository.findByName("EVENT_REVIEWER").isPresent());
    }

    @Test
    void saveAndRetrieveUserWithRole() {
        Role studentRole = roleRepository.findByName("STUDENT").orElseThrow();
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

        User user = new User();
        user.setFullName("Arun Kumar");
        user.setEmail("arun.test@alumni.edu");
        user.setPasswordHash(encoder.encode("StrongPass@123"));
        user.setAccountStatus(AccountStatus.ACTIVE);
        user.setEnabled(true);
        user.setRoles(new HashSet<>(Set.of(studentRole)));

        User saved = userRepository.saveAndFlush(user);
        assertNotNull(saved.getId());
        assertNotNull(saved.getCreatedAt());
        assertFalse(saved.isDeleted());

        Optional<User> loaded = userRepository.findByEmailAndIsDeletedFalse("arun.test@alumni.edu");
        assertTrue(loaded.isPresent());
        assertEquals("Arun Kumar", loaded.get().getFullName());
        assertTrue(encoder.matches("StrongPass@123", loaded.get().getPasswordHash()));
    }

    @Test
    void softDeleteMarksDeletedWithoutRemovingRow() {
        Role studentRole = roleRepository.findByName("STUDENT").orElseThrow();

        User user = new User();
        user.setFullName("Soft Delete User");
        user.setEmail("softdelete@alumni.edu");
        user.setPasswordHash("hashed");
        user.setRoles(new HashSet<>(Set.of(studentRole)));

        User saved = userRepository.saveAndFlush(user);
        saved.softDelete();
        userRepository.saveAndFlush(saved);

        assertTrue(userRepository.findByIdAndIsDeletedFalse(saved.getId()).isEmpty());
        assertTrue(userRepository.findAllByIsDeletedFalse(PageRequest.of(0, 10)).isEmpty());

        User rawRecord = userRepository.findById(saved.getId()).orElseThrow();
        assertTrue(rawRecord.isDeleted());
        assertNotNull(rawRecord.getDeletedAt());
    }

    @Test
    void duplicateEmailThrowsDataIntegrityViolationException() {
        Role alumniRole = roleRepository.findByName("ALUMNI").orElseThrow();

        User first = new User();
        first.setFullName("First User");
        first.setEmail("duplicate@alumni.edu");
        first.setPasswordHash("hashed1");
        first.setRoles(new HashSet<>(Set.of(alumniRole)));
        userRepository.saveAndFlush(first);

        User duplicate = new User();
        duplicate.setFullName("Second User");
        duplicate.setEmail("duplicate@alumni.edu");
        duplicate.setPasswordHash("hashed2");
        duplicate.setRoles(new HashSet<>(Set.of(alumniRole)));

        assertThrows(DataIntegrityViolationException.class, () -> userRepository.saveAndFlush(duplicate));
    }
}
