package com.expensetracker.controller;

import com.expensetracker.dto.TransactionDTO;
import com.expensetracker.entity.Transaction;
import com.expensetracker.entity.User;
import com.expensetracker.repository.TransactionRepository;
import com.expensetracker.repository.UserRepository;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@CrossOrigin(origins = "http://localhost:3000")
@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;

    public TransactionController(TransactionRepository transactionRepository, UserRepository userRepository) {
        this.transactionRepository = transactionRepository;
        this.userRepository = userRepository;
    }

    // POST - Add transaction for specific user
    @PostMapping("/user/{userId}")
    public TransactionDTO addTransaction(@PathVariable Long userId, @RequestBody Transaction transaction) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));

        transaction.setUser(user);
        if (transaction.getCreatedAt() == null) {
            transaction.setCreatedAt(LocalDateTime.now());
        }

        Transaction savedTransaction = transactionRepository.save(transaction);
        return convertToDTO(savedTransaction);
    }

    // GET - Fetch all transactions for specific user
    @GetMapping("/user/{userId}")
    public List<TransactionDTO> getAllTransactionsByUserId(@PathVariable Long userId) {
        // Verify user exists
        userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));

        return transactionRepository.findByUserUserId(userId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    // DELETE - Delete transaction for specific user
    @DeleteMapping("/{transactionId}/user/{userId}")
    public String deleteTransaction(@PathVariable Long transactionId, @PathVariable Long userId) {
        Transaction transaction = transactionRepository.findById(transactionId)
                .orElseThrow(() -> new RuntimeException("Transaction not found with id: " + transactionId));

        // Verify the transaction belongs to the user
        if (!transaction.getUser().getUserId().equals(userId)) {
            throw new RuntimeException("Transaction does not belong to user with id: " + userId);
        }

        transactionRepository.delete(transaction);
        return "Transaction with id " + transactionId + " deleted successfully";
    }

    // PUT - Update transaction for specific user
    @PutMapping("/{transactionId}/user/{userId}")
    public TransactionDTO updateTransaction(@PathVariable Long transactionId, 
                                           @PathVariable Long userId, 
                                           @RequestBody Transaction transactionDetails) {
        Transaction transaction = transactionRepository.findById(transactionId)
                .orElseThrow(() -> new RuntimeException("Transaction not found with id: " + transactionId));

        // Verify the transaction belongs to the user
        if (!transaction.getUser().getUserId().equals(userId)) {
            throw new RuntimeException("Transaction does not belong to user with id: " + userId);
        }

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

        Transaction updatedTransaction = transactionRepository.save(transaction);
        return convertToDTO(updatedTransaction);
    }

    // GET - Get total expenses for specific user
    @GetMapping("/user/{userId}/total-expenses")
    public Map<String, Object> getTotalExpenses(@PathVariable Long userId) {
        // Verify user exists
        userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + userId));

        BigDecimal totalExpenses = transactionRepository.getTotalExpensesByUserId(userId);
        BigDecimal totalIncome = transactionRepository.getTotalIncomeByUserId(userId);
        List<Transaction> allTransactions = transactionRepository.findByUserUserId(userId);

        // If no transactions, return 0
        if (totalExpenses == null) {
            totalExpenses = BigDecimal.ZERO;
        }
        if (totalIncome == null) {
            totalIncome = BigDecimal.ZERO;
        }

        // Calculate total amount as income - expenses
        BigDecimal totalAmount = totalIncome.subtract(totalExpenses);

        Map<String, Object> response = new HashMap<>();
        response.put("userId", userId);
        response.put("totalIncome", totalIncome);
        response.put("totalExpenses", totalExpenses);
        response.put("totalAmount", totalAmount);
        response.put("transactionCount", allTransactions.size());
        response.put("transactions", allTransactions.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList()));

        return response;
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
                transaction.getUser().getUserId()
        );
    }
}

