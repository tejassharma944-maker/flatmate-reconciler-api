package com.flatmate.reconciler.dto;

public class SettlementDTO {
    private String fromMemberName;
    private String toMemberName;
    private String toMemberUpiId;
    private Double amountRupees;
    private String upiDeepLink;

    public SettlementDTO(String fromMemberName, String toMemberName, String toMemberUpiId, Double amountRupees, String upiDeepLink) {
        this.fromMemberName = fromMemberName;
        this.toMemberName = toMemberName;
        this.toMemberUpiId = toMemberUpiId;
        this.amountRupees = amountRupees;
        this.upiDeepLink = upiDeepLink;
    }

    // Getters
    public String getFromMemberName() { return fromMemberName; }
    public String getToMemberName() { return toMemberName; }
    public String getToMemberUpiId() { return toMemberUpiId; }
    public Double getAmountRupees() { return amountRupees; }
    public String getUpiDeepLink() { return upiDeepLink; }
}