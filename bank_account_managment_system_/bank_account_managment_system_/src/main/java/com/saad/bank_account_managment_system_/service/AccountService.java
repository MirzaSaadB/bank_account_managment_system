package com.saad.bank_account_managment_system_.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.saad.bank_account_managment_system_.model.Account;
import com.saad.bank_account_managment_system_.model.VerificationToken;
import com.saad.bank_account_managment_system_.repository.AccountRepository;
import com.saad.bank_account_managment_system_.repository.VerificationTokenRepository;

@Service
public class AccountService {

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private VerificationTokenRepository verificationTokenRepository;

    @Autowired
    private EmailService emailService;

    private static final AtomicInteger accountNumberCounter = new AtomicInteger(1);

    @Value("${app.base.url}")
    private String appBaseUrl;

    // Predefined IFSC codes for each branch
    private String getIfscCodeForBranch(String branch) {
        switch (branch) {
            case "Main Branch":
                return "MSB00001";
            case "Area1 Branch":
                return "MSB00002";
            case "Area2 Branch":
                return "MSB00003";
            case "Area3 Branch":
                return "MSB00004";
            default:
                throw new IllegalArgumentException("Invalid branch name: " + branch);
        }
    }

    // Method to generate unique bank account number
    private String generateUniqueAccountNumber() {
        return String.format("123786%04d", accountNumberCounter.getAndIncrement());
    }

    // Method to generate a unique 8-character alphanumeric verification token
    private String generateVerificationToken() {
        String characters = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
        StringBuilder token = new StringBuilder();
        for (int i = 0; i < 8; i++) {
            int randomIndex = (int) (Math.random() * characters.length());
            token.append(characters.charAt(randomIndex));
        }
        return token.toString();
    }

    @Transactional
    public void registerAccount(Account account) {
        account.setAccountNumber(generateUniqueAccountNumber());
        account.setIfscCode(getIfscCodeForBranch(account.getBranch())); // Assign predefined IFSC code based on branch

        // Save the account first
        Account savedAccount = accountRepository.save(account);

        // Generate a verification token
        VerificationToken token = new VerificationToken();
        token.setAccount(savedAccount);
        token.setToken(generateVerificationToken());
        token.setExpiryDate(LocalDateTime.now().plusHours(24)); // Set expiration time (24 hours)

        // Save the verification token
        verificationTokenRepository.save(token);

        // Send verification email with dynamic base URL
        String verificationUrl = appBaseUrl + "/api/accounts/verify?token=" + token.getToken();
        String emailContent = "To verify your account, please click the link below:\n" + verificationUrl;
        emailService.sendEmail(account.getEmail(), "Account Verification", emailContent);
    }

    @Transactional
    public Account createNewAccount(String name, String email, String branch) {
        Account account = new Account();
        account.setAccountHolderName(name);
        account.setEmail(email);
        account.setBranch(branch);
        account.setAccountNumber(generateUniqueAccountNumber());
        account.setIfscCode(getIfscCodeForBranch(branch)); // Assign IFSC code based on branch

        return accountRepository.save(account);
    }

    @Transactional
    public Account deposit(Long accountId, Double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Deposit amount must be positive.");
        }

        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new RuntimeException("Account not found"));

        account.setBalance(account.getBalance() + amount);
        Account updatedAccount = accountRepository.save(account);

        // Send deposit notification email
        String message = "Deposit of " + amount + " was successful. Your new balance is: " + updatedAccount.getBalance();
        emailService.sendEmail(account.getEmail(), "Deposit Notification", message);

        return updatedAccount;
    }

    @Transactional
    public Account withdraw(Long accountId, Double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Withdrawal amount must be positive.");
        }

        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new RuntimeException("Account not found"));

        if (account.getBalance() < amount) {
            throw new RuntimeException("Insufficient balance");
        }

        account.setBalance(account.getBalance() - amount);
        Account updatedAccount = accountRepository.save(account);

        // Send withdrawal notification email
        String message = "Withdrawal of " + amount + " was successful. Your new balance is: " + updatedAccount.getBalance();
        emailService.sendEmail(account.getEmail(), "Withdrawal Notification", message);

        return updatedAccount;
    }

    @Transactional
    public void closeAccount(Long accountId) {
        if (!accountRepository.existsById(accountId)) {
            throw new RuntimeException("Account not found");
        }
        accountRepository.deleteById(accountId);
    }

    public Optional<Account> findByEmail(String email) {
        return accountRepository.findByEmail(email);
    }

    @Transactional
    public Account updateAccount(Long accountId, Account updatedAccount) {
        Account existingAccount = accountRepository.findById(accountId)
                .orElseThrow(() -> new RuntimeException("Account not found"));

        existingAccount.setAccountHolderName(updatedAccount.getAccountHolderName());
        existingAccount.setAccountNumber(updatedAccount.getAccountNumber());
        existingAccount.setIfscCode(getIfscCodeForBranch(updatedAccount.getBranch())); // Update IFSC code based on branch
        existingAccount.setBranch(updatedAccount.getBranch());

        return accountRepository.save(existingAccount);
    }

    @Transactional
    public void verifyAccount(String token) {
        VerificationToken verificationToken = verificationTokenRepository.findByToken(token)
                .orElseThrow(() -> new RuntimeException("Invalid verification token"));

        if (verificationToken.getExpiryDate().isBefore(LocalDateTime.now())) {
            throw new RuntimeException("Verification token expired");
        }

        Account account = verificationToken.getAccount();
        account.setVerified(true);
        accountRepository.save(account);

        // Optionally, delete the token after verification
        verificationTokenRepository.delete(verificationToken);
    }

    @Transactional
    public List<Account> findAll() {
        return accountRepository.findAll();
    }

    @Transactional
    public Optional<Account> findById(Long accountId) {
        return accountRepository.findById(accountId);
    }

    @Transactional
    public List<Account> findAllByIds(List<Long> ids) {
        return accountRepository.findAllById(ids);
    }
}
