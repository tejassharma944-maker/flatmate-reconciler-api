package com.flatmate.reconciler.dto;

import com.flatmate.reconciler.entity.Expense;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

public class ExpenseResponseDTO {
    private Long id;
    private String title;
    private Double totalAmountRupees;
    private String paidByName;
    private String utrReference;
    private LocalDate expenseDate;
    private List<String> splitSummary;

    public ExpenseResponseDTO(Expense exp) {
        this.id = exp.getId();
        this.title = exp.getTitle();
        this.totalAmountRupees = exp.getTotalAmountPaise() / 100.0;
        this.paidByName = exp.getPaidBy().getName();
        this.utrReference = exp.getUtrReference();
        this.expenseDate = exp.getExpenseDate();
        this.splitSummary = exp.getSplits().stream()
                .map(s -> s.getMember().getName() + ": ₹" + String.format("%.2f", s.getOwedAmountPaise() / 100.0))
                .collect(Collectors.toList());
    }

    public Long getId() { return id; }
    public String getTitle() { return title; }
    public Double getTotalAmountRupees() { return totalAmountRupees; }
    public String getPaidByName() { return paidByName; }
    public String getUtrReference() { return utrReference; }
    public LocalDate getExpenseDate() { return expenseDate; }
    public List<String> getSplitSummary() { return splitSummary; }
}