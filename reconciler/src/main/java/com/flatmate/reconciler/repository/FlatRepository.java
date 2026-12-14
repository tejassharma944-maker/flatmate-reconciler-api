package com.flatmate.reconciler.repository;

import com.flatmate.reconciler.entity.Flat;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface FlatRepository extends JpaRepository<Flat, Long> {
    Optional<Flat> findByInviteCode(String inviteCode);
}