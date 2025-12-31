package com.expensetracker.repository;

import com.expensetracker.entity.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AccountRepository extends JpaRepository<Account, Long> {

    List<Account> findByUserUserId(Long userId);

    List<Account> findByUserUserIdAndIsActiveTrue(Long userId);

    Optional<Account> findByUserUserIdAndIsDefaultTrue(Long userId);

    @Modifying
    @Query("UPDATE Account a SET a.isDefault = false WHERE a.user.userId = :userId")
    void unsetAllDefaultsForUser(@Param("userId") Long userId);
}

