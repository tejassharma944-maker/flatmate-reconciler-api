package com.flatmate.reconciler.repository;

import com.flatmate.reconciler.entity.Chore;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ChoreRepository extends JpaRepository<Chore, Long> {
    List<Chore> findByFlatId(Long flatId);
}