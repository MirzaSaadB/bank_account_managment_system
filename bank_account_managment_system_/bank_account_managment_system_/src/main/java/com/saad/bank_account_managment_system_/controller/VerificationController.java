package com.saad.bank_account_managment_system_.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.saad.bank_account_managment_system_.service.AccountService;

@RestController
@RequestMapping("/api/verify")
public class VerificationController {

    @Autowired
    private AccountService accountService;

    @GetMapping
    public ResponseEntity<String> verifyAccount(@RequestParam String token) {
        try {
            accountService.verifyAccount(token);
            return ResponseEntity.ok("Account verified successfully");
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                                 .body("Error verifying account: " + e.getMessage());
        }
    }
}
