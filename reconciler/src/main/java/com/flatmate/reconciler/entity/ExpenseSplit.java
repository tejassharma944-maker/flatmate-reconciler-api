package com.flatmate.reconciler.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "expense_splits")
public class ExpenseSplit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "expense_id", nullable = false)
    private Expense expense;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id", nullable = false)
    private Member member;

    @Column(name = "owed_amount_paise", nullable = false)
    private Long owedAmountPaise;

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Expense getExpense() { return expense; }
    public void setExpense(Expense expense) { this.expense = expense; }

    public Member getMember() { return member; }
    public void setMember(Member member) { this.member = member; }

    public Long getOwedAmountPaise() { return owedAmountPaise; }
    public void setOwedAmountPaise(Long owedAmountPaise) { this.owedAmountPaise = owedAmountPaise; }
}