package com.expensetracker.repository;

import com.expensetracker.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    List<Transaction> findByUserUserId(Long userId);

    List<Transaction> findByAccountAccountId(Long accountId);

    List<Transaction> findByUserUserIdAndAccountAccountId(Long userId, Long accountId);

    @Query("SELECT SUM(t.amount) FROM Transaction t WHERE t.user.userId = :userId AND t.type = 'expense'")
    BigDecimal getTotalExpensesByUserId(@Param("userId") Long userId);

    @Query("SELECT SUM(t.amount) FROM Transaction t WHERE t.user.userId = :userId AND t.type = 'income'")
    BigDecimal getTotalIncomeByUserId(@Param("userId") Long userId);

    @Query("SELECT SUM(t.amount) FROM Transaction t WHERE t.account.accountId = :accountId AND t.type = 'expense'")
    BigDecimal getTotalExpensesByAccountId(@Param("accountId") Long accountId);

    @Query("SELECT SUM(t.amount) FROM Transaction t WHERE t.account.accountId = :accountId AND t.type = 'income'")
    BigDecimal getTotalIncomeByAccountId(@Param("accountId") Long accountId);
}

