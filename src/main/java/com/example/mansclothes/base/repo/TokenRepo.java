package com.example.mansclothes.base.repo;

import com.example.mansclothes.base.entity.Token;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TokenRepo extends JpaRepository<Token, Long> {
    List<Token> findAllByUserId(Long userId);

    Optional<Token> findByToken(String token);

//    void deleteByAccounts_Id(Long accountId);

}
