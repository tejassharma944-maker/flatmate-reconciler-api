package com.flatmate.reconciler.dto;

import java.time.LocalDate;
import java.util.List;

public class CreateExpenseRequest {
    private Long flatId;
    private Long paidByMemberId;
    private String title;
    private Double amountRupees;          // Frontend sends ₹ (e.g., 100.00), we convert to paise
    private String utrReference;          // Optional UPI Ref ID
    private LocalDate expenseDate;
    private boolean excludeVegetarians;   // True if bill is chicken/eggs!
    private List<Long> customMemberIds;   // Optional: specific roommates if not everyone

    // Getters and Setters
    public Long getFlatId() { return flatId; }
    public void setFlatId(Long flatId) { this.flatId = flatId; }

    public Long getPaidByMemberId() { return paidByMemberId; }
    public void setPaidByMemberId(Long paidByMemberId) { this.paidByMemberId = paidByMemberId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public Double getAmountRupees() { return amountRupees; }
    public void setAmountRupees(Double amountRupees) { this.amountRupees = amountRupees; }

    public String getUtrReference() { return utrReference; }
    public void setUtrReference(String utrReference) { this.utrReference = utrReference; }

    public LocalDate getExpenseDate() { return expenseDate; }
    public void setExpenseDate(LocalDate expenseDate) { this.expenseDate = expenseDate; }

    public boolean isExcludeVegetarians() { return excludeVegetarians; }
    public void setExcludeVegetarians(boolean excludeVegetarians) { this.excludeVegetarians = excludeVegetarians; }

    public List<Long> getCustomMemberIds() { return customMemberIds; }
    public void setCustomMemberIds(List<Long> customMemberIds) { this.customMemberIds = customMemberIds; }
}