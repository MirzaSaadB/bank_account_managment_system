package com.saad.bank_account_managment_system_.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.saad.bank_account_managment_system_.model.VerificationToken;

@Repository
public interface VerificationTokenRepository extends JpaRepository<VerificationToken, Long> {
    
    // Method to find a verification token by its string value
    Optional<VerificationToken> findByToken(String token);
}
