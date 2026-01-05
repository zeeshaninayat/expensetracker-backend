package com.expensetracker.controller;

import com.expensetracker.dto.AccountDTO;
import com.expensetracker.entity.Account;
import com.expensetracker.entity.User;
import com.expensetracker.exception.ResourceNotFoundException;
import com.expensetracker.repository.AccountRepository;
import com.expensetracker.repository.UserRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    private final AccountRepository accountRepository;
    private final UserRepository userRepository;

    public AccountController(AccountRepository accountRepository, UserRepository userRepository) {
        this.accountRepository = accountRepository;
        this.userRepository = userRepository;
    }

    // POST - Create a new account
    @PostMapping("/user/{userId}")
    @Transactional
    public AccountDTO createAccount(@PathVariable Long userId, @RequestBody Account account) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        // Set default currency if not provided
        if (account.getCurrency() == null || account.getCurrency().isEmpty()) {
            account.setCurrency("KWD");
        }

        // If this is set as default, unset all other defaults for this user
        if (account.getIsDefault() != null && account.getIsDefault()) {
            accountRepository.unsetAllDefaultsForUser(userId);
        } else {
            account.setIsDefault(false);
        }

        // Set current balance to opening balance initially
        if (account.getCurrentBalance() == null) {
            account.setCurrentBalance(account.getOpeningBalance());
        }

        account.setUser(user);
        account.setIsActive(true);
        if (account.getCreatedAt() == null) {
            account.setCreatedAt(LocalDateTime.now());
        }

        Account savedAccount = accountRepository.save(account);
        return convertToDTO(savedAccount);
    }

    // GET - Get all accounts for a user
    @GetMapping("/user/{userId}")
    public List<AccountDTO> getAllAccountsByUserId(@PathVariable Long userId) {
        userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        return accountRepository.findByUserUserId(userId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    // GET - Get all active accounts for a user
    @GetMapping("/user/{userId}/active")
    public List<AccountDTO> getActiveAccountsByUserId(@PathVariable Long userId) {
        userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        return accountRepository.findByUserUserIdAndIsActiveTrue(userId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    // GET - Get account by ID
    @GetMapping("/{accountId}")
    public AccountDTO getAccountById(@PathVariable Long accountId) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found with id: " + accountId));
        return convertToDTO(account);
    }

    // PUT - Update account
    @PutMapping("/{accountId}")
    @Transactional
    public AccountDTO updateAccount(@PathVariable Long accountId, @RequestBody Account accountDetails) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found with id: " + accountId));

        // Update fields
        if (accountDetails.getAccountName() != null) {
            account.setAccountName(accountDetails.getAccountName());
        }
        if (accountDetails.getAccountType() != null) {
            account.setAccountType(accountDetails.getAccountType());
        }
        if (accountDetails.getBankName() != null) {
            account.setBankName(accountDetails.getBankName());
        }
        if (accountDetails.getCurrency() != null) {
            account.setCurrency(accountDetails.getCurrency());
        }
        if (accountDetails.getOpeningBalance() != null) {
            // If opening balance changes, adjust current balance accordingly
            BigDecimal difference = accountDetails.getOpeningBalance().subtract(account.getOpeningBalance());
            account.setOpeningBalance(accountDetails.getOpeningBalance());
            account.setCurrentBalance(account.getCurrentBalance().add(difference));
        }

        // Handle default account setting
        if (accountDetails.getIsDefault() != null) {
            if (accountDetails.getIsDefault()) {
                // Unset all other defaults for this user
                accountRepository.unsetAllDefaultsForUser(account.getUser().getUserId());
                account.setIsDefault(true);
            } else {
                account.setIsDefault(false);
            }
        }

        Account updatedAccount = accountRepository.save(account);
        return convertToDTO(updatedAccount);
    }

    // PATCH - Deactivate account
    @PatchMapping("/{accountId}/deactivate")
    @Transactional
    public AccountDTO deactivateAccount(@PathVariable Long accountId) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found with id: " + accountId));

        account.setIsActive(false);
        account.setIsDefault(false); // Can't be default if inactive

        Account updatedAccount = accountRepository.save(account);
        return convertToDTO(updatedAccount);
    }

    // Helper method to convert Entity to DTO
    private AccountDTO convertToDTO(Account account) {
        return new AccountDTO(
                account.getAccountId(),
                account.getAccountName(),
                account.getAccountType(),
                account.getBankName(),
                account.getCurrency(),
                account.getOpeningBalance(),
                account.getCurrentBalance(),
                account.getIsDefault(),
                account.getIsActive(),
                account.getCreatedAt(),
                account.getUser().getUserId()
        );
    }
}

