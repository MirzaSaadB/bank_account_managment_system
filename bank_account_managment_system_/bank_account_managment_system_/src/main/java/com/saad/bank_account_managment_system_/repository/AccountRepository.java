package com.saad.bank_account_managment_system_.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.saad.bank_account_managment_system_.model.Account;

@Repository
public interface AccountRepository extends JpaRepository<Account, Long> {
    
    // Method to find an account by its email
    Optional<Account> findByEmail(String email);
}
