package com.example.mansclothes.base.repo;

import com.example.mansclothes.base.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepo extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);

    Optional<User> findByEmail(String email);

    boolean existsByUsername(String username);

    Page<User> findAllByRoleId(Long id, Pageable pageable);

    Optional<User> findByPhone(String phone);

    boolean existsByEmail(String code);

    boolean existsByPhone(String phone);

    @Query("SELECT COUNT(u) FROM User u WHERE u.role.id = 2")
    long countAlUsers();

}