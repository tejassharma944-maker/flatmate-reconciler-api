package com.flatmate.reconciler.repository;

import com.flatmate.reconciler.entity.Member;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface MemberRepository extends JpaRepository<Member, Long> {
    List<Member> findByFlatId(Long flatId);
}