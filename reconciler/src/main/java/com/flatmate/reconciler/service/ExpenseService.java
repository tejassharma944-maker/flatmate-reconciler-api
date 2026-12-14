package com.flatmate.reconciler.service;

import com.flatmate.reconciler.dto.CreateExpenseRequest;
import com.flatmate.reconciler.entity.*;
import com.flatmate.reconciler.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final FlatRepository flatRepository;
    private final MemberRepository memberRepository;

    public ExpenseService(ExpenseRepository expenseRepository,
                          FlatRepository flatRepository,
                          MemberRepository memberRepository) {
        this.expenseRepository = expenseRepository;
        this.flatRepository = flatRepository;
        this.memberRepository = memberRepository;
    }

    @Transactional
    public Expense createExpense(CreateExpenseRequest req) {
        // 1. Prevent duplicate UPI screenshot uploads
        if (req.getUtrReference() != null && !req.getUtrReference().isBlank()) {
            if (expenseRepository.existsByFlatIdAndUtrReference(req.getFlatId(), req.getUtrReference().trim())) {
                throw new IllegalArgumentException("Duplicate bill: This UPI UTR Reference has already been logged.");
            }
        }

        Flat flat = flatRepository.findById(req.getFlatId())
                .orElseThrow(() -> new IllegalArgumentException("Flat not found"));

        Member payer = memberRepository.findById(req.getPaidByMemberId())
                .orElseThrow(() -> new IllegalArgumentException("Payer member not found"));

        // 2. Determine who participates in this bill
        List<Member> participants = memberRepository.findByFlatId(flat.getId());

        if (req.getCustomMemberIds() != null && !req.getCustomMemberIds().isEmpty()) {
            participants = participants.stream()
                    .filter(m -> req.getCustomMemberIds().contains(m.getId()))
                    .collect(Collectors.toList());
        } else if (req.isExcludeVegetarians()) {
            participants = participants.stream()
                    .filter(m -> m.getDietType() != DietType.VEG)
                    .collect(Collectors.toList());
        }

        if (participants.isEmpty()) {
            throw new IllegalArgumentException("At least one roommate must be included in the split.");
        }

        // 3. Convert ₹ to Paise safely (₹100.50 -> 10050 paise)
        long totalPaise = Math.round(req.getAmountRupees() * 100);
        if (totalPaise <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero.");
        }

        Expense expense = new Expense();
        expense.setFlat(flat);
        expense.setPaidBy(payer);
        expense.setTitle(req.getTitle());
        expense.setTotalAmountPaise(totalPaise);
        expense.setUtrReference(req.getUtrReference() != null && !req.getUtrReference().isBlank()
                ? req.getUtrReference().trim() : null);
        expense.setExpenseDate(req.getExpenseDate() != null ? req.getExpenseDate() : LocalDate.now());

        // 4. Deterministic Paise Split (Zero floating-point loss)
        int n = participants.size();
        long baseShare = totalPaise / n;
        long remainder = totalPaise % n;

        for (int i = 0; i < n; i++) {
            long share = baseShare + (i < remainder ? 1 : 0);
            ExpenseSplit split = new ExpenseSplit();
            split.setMember(participants.get(i));
            split.setOwedAmountPaise(share);
            expense.addSplit(split);
        }

        return expenseRepository.save(expense);
    }
}