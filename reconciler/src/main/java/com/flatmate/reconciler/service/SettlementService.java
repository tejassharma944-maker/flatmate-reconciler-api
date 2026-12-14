package com.flatmate.reconciler.service;

import com.flatmate.reconciler.dto.SettlementDTO;
import com.flatmate.reconciler.entity.Expense;
import com.flatmate.reconciler.entity.ExpenseSplit;
import com.flatmate.reconciler.entity.Member;
import com.flatmate.reconciler.repository.ExpenseRepository;
import com.flatmate.reconciler.repository.MemberRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.*;

@Service
public class SettlementService {

    private final MemberRepository memberRepository;
    private final ExpenseRepository expenseRepository;

    public SettlementService(MemberRepository memberRepository, ExpenseRepository expenseRepository) {
        this.memberRepository = memberRepository;
        this.expenseRepository = expenseRepository;
    }

    // Helper record to hold a member and their remaining net paise inside the PriorityQueue
    private static class BalanceNode {
        Member member;
        long amountPaise; // Always stored as positive magnitude inside the heaps

        BalanceNode(Member member, long amountPaise) {
            this.member = member;
            this.amountPaise = amountPaise;
        }
    }

    @Transactional(readOnly = true)
    public List<SettlementDTO> calculateMinimalSettlements(Long flatId) {
        List<Member> members = memberRepository.findByFlatId(flatId);
        List<Expense> expenses = expenseRepository.findByFlatIdOrderByExpenseDateDesc(flatId);

        // 1. Track net balance per member: +ve means owed money, -ve means owes money
        Map<Long, Long> netBalanceMap = new HashMap<>();
        for (Member m : members) {
            netBalanceMap.put(m.getId(), 0L);
        }

        for (Expense exp : expenses) {
            Long payerId = exp.getPaidBy().getId();
            netBalanceMap.put(payerId, netBalanceMap.get(payerId) + exp.getTotalAmountPaise());

            for (ExpenseSplit split : exp.getSplits()) {
                Long debtorId = split.getMember().getId();
                netBalanceMap.put(debtorId, netBalanceMap.get(debtorId) - split.getOwedAmountPaise());
            }
        }

        // 2. Max-Heaps for Creditors (+ve) and Debtors (-ve)
        PriorityQueue<BalanceNode> creditors = new PriorityQueue<>((a, b) -> Long.compare(b.amountPaise, a.amountPaise));
        PriorityQueue<BalanceNode> debtors = new PriorityQueue<>((a, b) -> Long.compare(b.amountPaise, a.amountPaise));

        for (Member m : members) {
            long net = netBalanceMap.getOrDefault(m.getId(), 0L);
            if (net > 0) {
                creditors.offer(new BalanceNode(m, net));
            } else if (net < 0) {
                debtors.offer(new BalanceNode(m, -net)); // Store positive debt magnitude
            }
        }

        // 3. Greedy Graph Matching to minimize total UPI transactions
        List<SettlementDTO> settlements = new ArrayList<>();

        while (!creditors.isEmpty() && !debtors.isEmpty()) {
            BalanceNode maxCreditor = creditors.poll();
            BalanceNode maxDebtor = debtors.poll();

            long settledPaise = Math.min(maxCreditor.amountPaise, maxDebtor.amountPaise);
            double settledRupees = settledPaise / 100.0;

            String encodedName = URLEncoder.encode(maxCreditor.member.getName(), StandardCharsets.UTF_8);
            String encodedNote = URLEncoder.encode("Flat Split Settlement", StandardCharsets.UTF_8);
            String upiLink = String.format(
                    "upi://pay?pa=%s&pn=%s&am=%.2f&cu=INR&tn=%s",
                    maxCreditor.member.getUpiId(),
                    encodedName,
                    settledRupees,
                    encodedNote
            );

            settlements.add(new SettlementDTO(
                    maxDebtor.member.getName(),
                    maxCreditor.member.getName(),
                    maxCreditor.member.getUpiId(),
                    settledRupees,
                    upiLink
            ));

            long remainingCredit = maxCreditor.amountPaise - settledPaise;
            long remainingDebt = maxDebtor.amountPaise - settledPaise;

            if (remainingCredit > 0) {
                creditors.offer(new BalanceNode(maxCreditor.member, remainingCredit));
            }
            if (remainingDebt > 0) {
                debtors.offer(new BalanceNode(maxDebtor.member, remainingDebt));
            }
        }

        return settlements;
    }
}