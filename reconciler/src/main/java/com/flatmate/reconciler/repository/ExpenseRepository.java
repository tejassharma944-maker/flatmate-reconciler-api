package com.flatmate.reconciler.repository;

import com.flatmate.reconciler.entity.Expense;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ExpenseRepository extends JpaRepository<Expense, Long> {
    List<Expense> findByFlatIdOrderByExpenseDateDesc(Long flatId);
    boolean existsByFlatIdAndUtrReference(Long flatId, String utrReference);
}