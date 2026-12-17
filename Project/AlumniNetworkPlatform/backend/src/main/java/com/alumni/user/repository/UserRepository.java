package com.alumni.user.repository;

import com.alumni.user.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    @EntityGraph(attributePaths = "roles")
    Optional<User> findByIdAndIsDeletedFalse(Long id);

    Page<User> findAllByIsDeletedFalse(Pageable pageable);

    @EntityGraph(attributePaths = "roles")
    @Query("SELECT DISTINCT u FROM User u WHERE u.id IN :ids")
    List<User> findAllWithRolesByIdIn(@Param("ids") Collection<Long> ids);

    @EntityGraph(attributePaths = "roles")
    Optional<User> findByEmailAndIsDeletedFalse(String email);

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);
}
