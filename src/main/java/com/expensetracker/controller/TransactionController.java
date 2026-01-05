package com.expensetracker.controller;

import com.expensetracker.dto.TransactionDTO;
import com.expensetracker.entity.Account;
import com.expensetracker.entity.Transaction;
import com.expensetracker.entity.User;
import com.expensetracker.exception.ResourceNotFoundException;
import com.expensetracker.repository.AccountRepository;
import com.expensetracker.repository.TransactionRepository;
import com.expensetracker.repository.UserRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;
    private final AccountRepository accountRepository;

    public TransactionController(TransactionRepository transactionRepository, UserRepository userRepository, AccountRepository accountRepository) {
        this.transactionRepository = transactionRepository;
        this.userRepository = userRepository;
        this.accountRepository = accountRepository;
    }

    // POST - Add transaction for specific user
    @PostMapping
    @Transactional
    public TransactionDTO addTransaction(@RequestBody Transaction transaction) {
        // Validate account exists and is active
        if (transaction.getAccount() == null || transaction.getAccount().getAccountId() == null) {
            throw new IllegalArgumentException("Account ID is required");
        }
        
        Account account = accountRepository.findById(transaction.getAccount().getAccountId())
                .orElseThrow(() -> new ResourceNotFoundException("Account not found with id: " + transaction.getAccount().getAccountId()));

        if (!account.getIsActive()) {
            throw new IllegalArgumentException("Cannot add transaction to inactive account");
        }

        User user = account.getUser();
        transaction.setUser(user);
        transaction.setAccount(account);

        if (transaction.getCreatedAt() == null) {
            transaction.setCreatedAt(LocalDateTime.now());
        }
        if (transaction.getTransactionDate() == null) {
            transaction.setTransactionDate(LocalDate.now());
        }

        Transaction savedTransaction = transactionRepository.save(transaction);
        
        // Update account balance
        updateAccountBalance(account, savedTransaction.getAmount(), savedTransaction.getType(), true);

        return convertToDTO(savedTransaction);
    }

    // GET - Fetch all transactions for specific user
    @GetMapping
    public List<TransactionDTO> getAllTransactions(@RequestParam(required = false) Long userId, 
                                                    @RequestParam(required = false) Long accountId) {
        List<Transaction> transactions;
        
        if (accountId != null) {
            // Get transactions for specific account
            accountRepository.findById(accountId)
                    .orElseThrow(() -> new ResourceNotFoundException("Account not found with id: " + accountId));
            transactions = transactionRepository.findByAccountAccountId(accountId);
        } else if (userId != null) {
            // Get transactions for specific user
            userRepository.findById(userId)
                    .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
            transactions = transactionRepository.findByUserUserId(userId);
        } else {
            throw new IllegalArgumentException("Either userId or accountId must be provided");
        }

        return transactions.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    // DELETE - Delete transaction
    @DeleteMapping("/{transactionId}")
    @Transactional
    public String deleteTransaction(@PathVariable Long transactionId) {
        Transaction transaction = transactionRepository.findById(transactionId)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found with id: " + transactionId));

        Account account = transaction.getAccount();
        BigDecimal amount = transaction.getAmount();
        String type = transaction.getType();

        // Reverse the balance update
        updateAccountBalance(account, amount, type, false);

        transactionRepository.delete(transaction);
        return "Transaction with id " + transactionId + " deleted successfully";
    }

    // PUT - Update transaction
    @PutMapping("/{transactionId}")
    @Transactional
    public TransactionDTO updateTransaction(@PathVariable Long transactionId, 
                                           @RequestBody Transaction transactionDetails) {
        Transaction transaction = transactionRepository.findById(transactionId)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found with id: " + transactionId));

        Account oldAccount = transaction.getAccount();
        BigDecimal oldAmount = transaction.getAmount();
        String oldType = transaction.getType();

        // Reverse old balance update
        updateAccountBalance(oldAccount, oldAmount, oldType, false);

        // Update transaction fields
        if (transactionDetails.getTransactionName() != null) {
            transaction.setTransactionName(transactionDetails.getTransactionName());
        }
        if (transactionDetails.getAmount() != null) {
            transaction.setAmount(transactionDetails.getAmount());
        }
        if (transactionDetails.getType() != null) {
            transaction.setType(transactionDetails.getType());
        }
        if (transactionDetails.getCategory() != null) {
            transaction.setCategory(transactionDetails.getCategory());
        }
        if (transactionDetails.getTransactionDate() != null) {
            transaction.setTransactionDate(transactionDetails.getTransactionDate());
        }
        if (transactionDetails.getAccount() != null && transactionDetails.getAccount().getAccountId() != null) {
            Account newAccount = accountRepository.findById(transactionDetails.getAccount().getAccountId())
                    .orElseThrow(() -> new ResourceNotFoundException("Account not found with id: " + transactionDetails.getAccount().getAccountId()));
            if (!newAccount.getIsActive()) {
                throw new IllegalArgumentException("Cannot move transaction to inactive account");
            }
            transaction.setAccount(newAccount);
        }

        Transaction updatedTransaction = transactionRepository.save(transaction);
        
        // Apply new balance update
        Account newAccount = transaction.getAccount();
        BigDecimal newAmount = transaction.getAmount();
        String newType = transaction.getType();
        updateAccountBalance(newAccount, newAmount, newType, true);

        return convertToDTO(updatedTransaction);
    }

    // GET - Get total expenses for specific user (per account)
    @GetMapping("/user/{userId}/total-expenses")
    public Map<String, Object> getTotalExpenses(@PathVariable Long userId) {
        // Verify user exists
        userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        // Get all active accounts for the user
        List<Account> accounts = accountRepository.findByUserUserIdAndIsActiveTrue(userId);
        
        List<Map<String, Object>> accountTotals = new ArrayList<>();
        BigDecimal grandTotalIncome = BigDecimal.ZERO;
        BigDecimal grandTotalExpenses = BigDecimal.ZERO;
        int totalTransactionCount = 0;

        // Calculate totals for each account
        for (Account account : accounts) {
            BigDecimal accountExpenses = transactionRepository.getTotalExpensesByAccountId(account.getAccountId());
            BigDecimal accountIncome = transactionRepository.getTotalIncomeByAccountId(account.getAccountId());
            
            // If no transactions, return 0
            if (accountExpenses == null) {
                accountExpenses = BigDecimal.ZERO;
            }
            if (accountIncome == null) {
                accountIncome = BigDecimal.ZERO;
            }

            // Calculate total amount as income - expenses for this account
            BigDecimal accountTotalAmount = accountIncome.subtract(accountExpenses);
            
            // Get transactions for this account
            List<Transaction> accountTransactions = transactionRepository.findByAccountAccountId(account.getAccountId());
            
            Map<String, Object> accountSummary = new HashMap<>();
            accountSummary.put("accountId", account.getAccountId());
            accountSummary.put("accountName", account.getAccountName());
            accountSummary.put("accountType", account.getAccountType());
            accountSummary.put("currentBalance", account.getCurrentBalance());
            accountSummary.put("currency", account.getCurrency());
            accountSummary.put("totalIncome", accountIncome);
            accountSummary.put("totalExpenses", accountExpenses);
            accountSummary.put("totalAmount", accountTotalAmount);
            accountSummary.put("transactionCount", accountTransactions.size());
            accountSummary.put("transactions", accountTransactions.stream()
                    .map(this::convertToDTO)
                    .collect(Collectors.toList()));
            
            accountTotals.add(accountSummary);
            
            // Add to grand totals
            grandTotalIncome = grandTotalIncome.add(accountIncome);
            grandTotalExpenses = grandTotalExpenses.add(accountExpenses);
            totalTransactionCount += accountTransactions.size();
        }

        // Calculate grand total amount
        BigDecimal grandTotalAmount = grandTotalIncome.subtract(grandTotalExpenses);

        Map<String, Object> response = new HashMap<>();
        response.put("userId", userId);
        response.put("accounts", accountTotals);
        response.put("grandTotalIncome", grandTotalIncome);
        response.put("grandTotalExpenses", grandTotalExpenses);
        response.put("grandTotalAmount", grandTotalAmount);
        response.put("totalTransactionCount", totalTransactionCount);

        return response;
    }

    // Helper method to update account balance
    private void updateAccountBalance(Account account, BigDecimal amount, String type, boolean isAdd) {
        BigDecimal balanceChange;
        if ("income".equalsIgnoreCase(type)) {
            balanceChange = isAdd ? amount : amount.negate();
        } else if ("expense".equalsIgnoreCase(type)) {
            balanceChange = isAdd ? amount.negate() : amount;
        } else {
            throw new IllegalArgumentException("Invalid transaction type: " + type + ". Must be 'income' or 'expense'");
        }

        BigDecimal newBalance = account.getCurrentBalance().add(balanceChange);
        account.setCurrentBalance(newBalance);
        accountRepository.save(account);
    }

    // Helper method to convert Entity to DTO
    private TransactionDTO convertToDTO(Transaction transaction) {
        return new TransactionDTO(
                transaction.getTransactionId(),
                transaction.getTransactionName(),
                transaction.getAmount(),
                transaction.getType(),
                transaction.getCategory(),
                transaction.getCreatedAt(),
                transaction.getUser().getUserId(),
                transaction.getTransactionDate(),
                transaction.getAccount().getAccountId()
        );
    }
}

